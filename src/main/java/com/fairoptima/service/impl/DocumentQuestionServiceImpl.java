package com.fairoptima.service.impl;

import com.fairoptima.ai.AiGateway;
import com.fairoptima.ai.AiQuota;
import com.fairoptima.dto.request.DocumentQuestionRequest;
import com.fairoptima.dto.response.DocumentAnswerResponse;
import com.fairoptima.dto.response.IndexReportResponse;
import com.fairoptima.exception.AiException;
import com.fairoptima.rag.AccessLevel;
import com.fairoptima.rag.KnowledgeIndex;
import com.fairoptima.rag.ModelAnswer;
import com.fairoptima.rag.RetrievedChunk;
import com.fairoptima.security.CurrentUser;
import com.fairoptima.service.DocumentQuestionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Fuar belgelerine dayanarak soru yanıtlar (RAG): ara, bağlamı modele ver, yanıtı ve kaynakları doğrula. */
@Service
public class DocumentQuestionServiceImpl implements DocumentQuestionService {

    /** Yetkisiz belge ile hiç olmayan bilgi aynı yanıtı alır: kısıtlı belgenin varlığı sezdirilmez. */
    static final String NOT_FOUND = "Bu sorunun yanıtını erişebildiğiniz belgelerde bulamadım.";
    private static final int MIN_WORDS = 3;
    private static final double MIN_QUOTE_OVERLAP = 0.75;
    private static final double MIN_ANSWER_OVERLAP = 0.5;
    private static final int STEM_LENGTH = 5;
    private static final Pattern PROHIBITION = Pattern.compile("yasak|\\p{L}{2,}m[ae]z(?!\\p{L})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern PERMISSION = Pattern.compile("\\p{L}+[ae]bilir", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern NUMBER = Pattern.compile("\\d+");

    private final KnowledgeIndex index;
    private final AiGateway aiGateway;
    private final AiQuota quota;
    private final Resource systemPrompt;
    private final Resource userPrompt;
    private final int maxOutputTokens;

    public DocumentQuestionServiceImpl(KnowledgeIndex index, AiGateway aiGateway, AiQuota quota,
                                       @Value("classpath:prompts/document-question-system.txt") Resource systemPrompt,
                                       @Value("classpath:prompts/document-question-user.txt") Resource userPrompt,
                                       @Value("${app.rag.max-output-tokens}") int maxOutputTokens) {
        this.index = index;
        this.aiGateway = aiGateway;
        this.quota = quota;
        this.systemPrompt = systemPrompt;
        this.userPrompt = userPrompt;
        this.maxOutputTokens = maxOutputTokens;
    }

    @Override
    @PreAuthorize("hasAuthority('SCOPE_ai:use')")
    public DocumentAnswerResponse answer(DocumentQuestionRequest request) {
        quota.consume(CurrentUser.subject());
        List<RetrievedChunk> chunks = aiGateway.guard("belge-arama",
                () -> index.search(request.question(), allowedLevels()));
        if (chunks.isEmpty()) {
            return notFound(); // kanıt yok: dil modeline hiç sorulmaz
        }
        Map<String, Object> params = Map.of(
                "context", chunks.stream().map(DocumentQuestionServiceImpl::asContext).collect(Collectors.joining("\n")),
                "question", withoutTags(request.question()));
        ModelAnswer output = aiGateway.askWithThinking("belge-sorusu", systemPrompt, userPrompt, params, ModelAnswer.class,
                schema -> allowOnly(schema, chunks), maxOutputTokens);
        return toValidatedResponse(output, chunks, request.question());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public IndexReportResponse refreshIndex() {
        return aiGateway.guard("belge-dizinleme", index::refresh);
    }

    /** Düzey yalnızca doğrulanmış token'dan gelir; istek gövdesinde böyle bir alan yoktur. */
    private static Set<AccessLevel> allowedLevels() {
        return CurrentUser.canReadStaffDocuments()
                ? EnumSet.of(AccessLevel.PUBLIC, AccessLevel.STAFF)
                : EnumSet.of(AccessLevel.PUBLIC);
    }

    private static DocumentAnswerResponse toValidatedResponse(ModelAnswer output, List<RetrievedChunk> chunks, String question) {
        if (!output.coveredByDocuments()) {
            return notFound();
        }
        Set<String> retrievedIds = chunks.stream().map(RetrievedChunk::chunkId).collect(Collectors.toSet());
        if (!retrievedIds.containsAll(output.sourceChunkIds())) {
            throw AiException.invalidOutput("yanıt, bulunan belgelere dayanmıyor");
        }
        // Önce yanıtın kendisi belgeyle eşleştirilir; eşleşmezse modelin seçtiği alıntıya bakılır
        List<Evidence> evidence = findEvidence(output.answer(), chunks, MIN_ANSWER_OVERLAP);
        if (evidence.isEmpty()) {
            evidence = findEvidence(String.join("\n", output.quotes()), chunks, MIN_QUOTE_OVERLAP);
        }
        if (evidence.isEmpty()) {
            throw AiException.invalidOutput("yanıtın belgelerde dayanağı yok");
        }
        List<RetrievedChunk> sources = evidence.stream().map(Evidence::chunk).distinct().toList();
        return new DocumentAnswerResponse(true, withQuote(consistentSentences(output.answer(), evidence, question), evidence), sources.stream()
                .map(c -> new DocumentAnswerResponse.Source(c.documentId(), c.chunkId(), c.title())).toList());
    }

    private static DocumentAnswerResponse notFound() {
        return new DocumentAnswerResponse(false, NOT_FOUND, List.of());
    }

    /** Belgenin kendi cümlesi ve geçtiği parça. */
    private record Evidence(RetrievedChunk chunk, String sentence) {}

    /**
     * Metnin her cümlesi için bulunan parçalardaki en benzer belge cümlesi (yeterince benziyorsa).
     * Kaynak ve gösterilen cümle modelin yazdığı değil, belgedeki asıl metindir: model kanıt uyduramaz.
     */
    private static List<Evidence> findEvidence(String text, List<RetrievedChunk> chunks, double minOverlap) {
        List<Evidence> evidence = new ArrayList<>();
        for (String sentence : sentences(text)) {
            Set<String> words = words(sentence);
            if (words.size() < MIN_WORDS || sentence.endsWith("?")) continue;
            chunks.stream()
                    .flatMap(c -> sentences(c.text()).stream().map(s -> new Evidence(c, s)))
                    .filter(e -> overlap(words, e.sentence()) >= minOverlap)
                    .max(Comparator.comparingDouble(e -> overlap(words, e.sentence())))
                    .ifPresent(evidence::add);
        }
        return evidence.stream().distinct().toList();
    }

    private static double overlap(Set<String> quoteWords, String sentence) {
        Set<String> known = words(sentence);
        return (double) quoteWords.stream().filter(known::contains).count() / quoteWords.size();
    }

    /**
     * Modelin cümlelerinden kanıtla çelişenleri atar: kaynakta veya soruda geçmeyen sayı içerenler ve
     * belge yasaklarken "yapabilirsiniz" diyenler. Soruyu tekrarlayan cümleler de atılır.
     */
    private static String consistentSentences(String answer, List<Evidence> evidence, String question) {
        String quoted = evidence.stream().map(Evidence::sentence).collect(Collectors.joining(" "));
        Set<String> knownNumbers = numbers(quoted + " " + question);
        boolean forbidden = PROHIBITION.matcher(quoted).find();
        return sentences(answer).stream()
                .filter(s -> !s.endsWith("?"))
                .filter(s -> knownNumbers.containsAll(numbers(s)))
                .filter(s -> !forbidden || !PERMISSION.matcher(s).find())
                .collect(Collectors.joining(" "));
    }

    /** Belgenin asıl cümlesi hep gösterilir. Modelden geçerli cümle kalmadıysa yanıt yalnızca odur. */
    private static String withQuote(String answer, List<Evidence> evidence) {
        String quote = "Belgedeki ifade: \"" + evidence.stream().map(Evidence::sentence).distinct()
                .collect(Collectors.joining(" ")) + "\"";
        return answer.isBlank() ? quote : answer + "\n\n" + quote;
    }

    private static List<String> sentences(String text) {
        return Arrays.stream(text.split("(?<=[.!?])\\s+|\\n|…")).map(String::strip)
                .filter(s -> !s.isEmpty() && !s.contains(" > ")) // parça başındaki "belge > bölüm" satırı kanıt değildir
                .toList();
    }

    /** Kelimelerin ilk beş harfi: "iptal" ile "iptallerde", "tutar" ile "tutarın" gibi çekimler eşleşsin. */
    private static Set<String> words(String text) {
        return Arrays.stream(text.toLowerCase(Locale.forLanguageTag("tr")).split("[^\\p{L}\\p{N}]+"))
                .filter(w -> !w.isEmpty())
                .map(w -> w.length() > STEM_LENGTH ? w.substring(0, STEM_LENGTH) : w).collect(Collectors.toSet());
    }

    private static Set<String> numbers(String text) {
        return NUMBER.matcher(text.replaceAll("(?<=\\d)\\.(?=\\d{3}(?!\\d))", "")).results().map(MatchResult::group)
                .map(n -> n.replaceFirst("^0+(?=\\d)", "")).collect(Collectors.toSet());
    }

    private static String asContext(RetrievedChunk chunk) {
        return "<belge id=\"" + chunk.chunkId() + "\">\n" + withoutTags(chunk.text()) + "\n</belge>";
    }

    /** Metin kendi etiketini kapatıp talimat bölümüne geçemesin. */
    private static String withoutTags(String text) {
        return text.replace('<', ' ').replace('>', ' ');
    }

    @SuppressWarnings("unchecked")
    private static void allowOnly(Map<String, Object> schema, List<RetrievedChunk> chunks) {
        List<String> chunkIds = chunks.stream().map(RetrievedChunk::chunkId).toList();
        // Alıntı serbest yazılmaz, belge cümleleri arasından seçilir: küçük model cümleyi değiştiremez
        List<String> sentences = chunks.stream().flatMap(c -> sentences(c.text()).stream()).distinct().toList();
        var properties = (Map<String, Map<String, Object>>) schema.get("properties");
        properties.get("quotes").put("items", Map.of("type", "string", "enum", sentences));
        properties.get("quotes").put("maxItems", 3);
        properties.get("sourceChunkIds").put("items", Map.of("type", "string", "enum", chunkIds));
    }
}
