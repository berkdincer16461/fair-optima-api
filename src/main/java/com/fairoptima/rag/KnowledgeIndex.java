package com.fairoptima.rag;

import com.fairoptima.dto.response.IndexReportResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * Belge parçalarının vektör dizini. Diske iki dosya yazar: vektörler (vectors.json) ve hangi belgenin
 * hangi içerikle dizinlendiği (manifest.json). İçeriği değişmeyen belge için model yeniden çağrılmaz.
 */
@Component
public class KnowledgeIndex {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeIndex.class);
    /** qwen3-embedding, soruda görev açıklaması bekler; belge parçaları açıklamasız dizinlenir. */
    private static final String QUERY_PREFIX =
            "Instruct: Given a question about trade fair rules, retrieve passages that answer the question\nQuery: ";

    /** Bir belgenin dizindeki kaydı. */
    record Entry(String fingerprint, List<String> chunkIds) {}

    private final SimpleVectorStore store;
    private final DocumentChunker chunker;
    private final JsonMapper jsonMapper;
    private final List<KnowledgeDocument> documents;
    private final Path vectorsFile;
    private final Path manifestFile;
    private final String embeddingModelName;
    private final int topK;
    private final double similarityThreshold;
    private final Map<String, Entry> manifest = new TreeMap<>();
    private volatile boolean ready;

    public KnowledgeIndex(EmbeddingModel embeddingModel, DocumentChunker chunker, JsonMapper jsonMapper,
                          @Value("classpath:knowledge/*.md") Resource[] files,
                          @Value("${app.rag.index-dir}") Path indexDir,
                          @Value("${spring.ai.ollama.embedding.model}") String embeddingModelName,
                          @Value("${app.rag.top-k}") int topK,
                          @Value("${app.rag.similarity-threshold}") double similarityThreshold) {
        this.store = SimpleVectorStore.builder(embeddingModel).build();
        this.chunker = chunker;
        this.jsonMapper = jsonMapper;
        this.documents = Arrays.stream(files).map(KnowledgeIndex::read).toList();
        if (documents.stream().map(KnowledgeDocument::id).distinct().count() != documents.size()) {
            throw new IllegalStateException("Belge id değerleri benzersiz olmalı");
        }
        this.vectorsFile = indexDir.resolve("vectors.json");
        this.manifestFile = indexDir.resolve("manifest.json");
        this.embeddingModelName = embeddingModelName;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
        load();
    }

    /** Yeni ve değişen belgeleri dizinler, kaldırılanları siler, değişmeyenleri atlar. */
    public synchronized IndexReportResponse refresh() {
        int indexed = 0, skipped = 0, removed = 0;
        Set<String> currentIds = new HashSet<>();
        for (KnowledgeDocument document : documents) {
            currentIds.add(document.id());
            String fingerprint = fingerprint(document);
            Entry existing = manifest.get(document.id());
            if (existing != null && existing.fingerprint().equals(fingerprint)) {
                skipped++;
                continue;
            }
            List<Document> chunks = toChunks(document);
            // Eski parçalar önce silinir: erişim düzeyi daraltılan belge eski düzeyiyle bulunamasın
            if (existing != null) {
                store.delete(existing.chunkIds());
                manifest.remove(document.id());
            }
            store.add(chunks); // vektörler burada hesaplanır
            manifest.put(document.id(), new Entry(fingerprint, chunks.stream().map(Document::getId).toList()));
            save(); // her belgeden sonra: model yarıda kapanırsa biten iş kaybolmaz
            indexed++;
        }
        for (String id : List.copyOf(manifest.keySet())) {
            if (!currentIds.contains(id)) {
                store.delete(manifest.remove(id).chunkIds());
                removed++;
            }
        }
        if (removed > 0) save();
        ready = true;
        int chunks = manifest.values().stream().mapToInt(e -> e.chunkIds().size()).sum();
        log.info("Belge dizini hazir: dizinlenen={}, atlanan={}, kaldirilan={}, parca={}", indexed, skipped, removed, chunks);
        return new IndexReportResponse(indexed, skipped, removed, chunks);
    }

    /**
     * Soruya en yakın parçalar. Erişim filtresi aramanın içindedir: izin verilmeyen parça
     * puanlanmaz, sıralamaya girmez ve modele ulaşmaz.
     */
    public List<RetrievedChunk> search(String question, Set<AccessLevel> allowed) {
        if (allowed.isEmpty()) {
            return List.of();
        }
        if (!ready) {
            refresh(); // açılışta model kapalıydıysa ilk soruda tamamlanır
        }
        List<Object> levels = allowed.stream().<Object>map(Enum::name).toList();
        List<RetrievedChunk> found = store.similaritySearch(SearchRequest.builder()
                        .query(QUERY_PREFIX + question)
                        .topK(topK)
                        .similarityThreshold(similarityThreshold)
                        .filterExpression(new FilterExpressionBuilder().in("access", levels).build())
                        .build()).stream()
                .map(d -> new RetrievedChunk((String) d.getMetadata().get("documentId"), d.getId(),
                        (String) d.getMetadata().get("title"), d.getText(), Objects.requireNonNullElse(d.getScore(), 0.0)))
                .toList();
        log.info("Belge aramasi: duzey={}, bulunan={}", allowed, found.stream()
                .map(c -> c.chunkId() + "=" + String.format(Locale.ROOT, "%.2f", c.score())).toList());
        return found;
    }

    private List<Document> toChunks(KnowledgeDocument document) {
        List<String> texts = chunker.split(document);
        List<Document> chunks = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            String chunkId = "%s-%02d".formatted(document.id(), i + 1);
            chunks.add(new Document(chunkId, texts.get(i), Map.of("documentId", document.id(), "chunkId", chunkId,
                    "title", document.title(), "access", document.access().name())));
        }
        return chunks;
    }

    /** İçerik, erişim düzeyi, embedding modeli veya parça ayarı değişirse parmak izi de değişir. */
    private String fingerprint(KnowledgeDocument d) {
        String source = String.join("\n", embeddingModelName, chunker.settings(), d.id(), d.title(), d.access().name(), d.body());
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void load() {
        if (!Files.exists(vectorsFile) || !Files.exists(manifestFile)) {
            return;
        }
        try {
            Map<String, Entry> saved = jsonMapper.readValue(manifestFile.toFile(), new TypeReference<TreeMap<String, Entry>>() {});
            store.load(vectorsFile.toFile());
            manifest.putAll(saved);
        } catch (RuntimeException ex) {
            log.warn("Belge dizini okunamadi, yeniden olusturulacak: {}", ex.getClass().getSimpleName());
        }
    }

    /** Önce geçici dosyaya yazılır, sonra adı değiştirilir: yarım kalan yazma eski dizini bozmaz. */
    private void save() {
        try {
            Files.createDirectories(vectorsFile.toAbsolutePath().getParent());
            Path vectorsTmp = vectorsFile.resolveSibling("vectors.tmp");
            Path manifestTmp = manifestFile.resolveSibling("manifest.tmp");
            store.save(vectorsTmp.toFile());
            jsonMapper.writeValue(manifestTmp.toFile(), manifest);
            Files.move(vectorsTmp, vectorsFile, StandardCopyOption.REPLACE_EXISTING);
            Files.move(manifestTmp, manifestFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static KnowledgeDocument read(Resource file) {
        try {
            return KnowledgeDocument.parse(file.getFilename(), file.getContentAsString(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
