package com.fairoptima.rag;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class KnowledgeIndexTest {

    @TempDir Path dir;
    private int embedded;

    /** Her metne aynı vektörü verir: bütün parçalar eşit benzerliktedir, farkı yalnızca filtre yaratır. */
    private final EmbeddingModel model = new EmbeddingModel() {
        @Override public EmbeddingResponse call(EmbeddingRequest request) {
            List<Embedding> result = new ArrayList<>();
            for (int i = 0; i < request.getInstructions().size(); i++) {
                embedded++;
                result.add(new Embedding(new float[]{1, 0}, i));
            }
            return new EmbeddingResponse(result);
        }
        @Override public float[] embed(Document document) { return embed(document.getText()); }
        @Override public int dimensions() { return 2; }
    };

    private KnowledgeIndex index(String modelName, Resource... files) {
        return new KnowledgeIndex(model, new DocumentChunker(500, 100), JsonMapper.builder().build(),
                files, dir, modelName, 10, 0.5);
    }

    private static Resource file(String id, String access, String text) {
        String content = "---\nid: " + id + "\ntitle: T-" + id + "\naccess: " + access + "\n---\n## B\n" + text;
        return new ByteArrayResource(content.getBytes(StandardCharsets.UTF_8));
    }

    private static List<String> ids(KnowledgeIndex index, AccessLevel... levels) {
        return index.search("soru", Set.of(levels)).stream().map(RetrievedChunk::documentId).sorted().toList();
    }

    @Test
    void accessFilter_isAppliedInSearch() {
        KnowledgeIndex index = index("m", file("acik", "PUBLIC", "a"), file("gizli", "STAFF", "b"));
        index.refresh();
        assertEquals(List.of("acik"), ids(index, AccessLevel.PUBLIC));
        assertEquals(List.of("acik", "gizli"), ids(index, AccessLevel.PUBLIC, AccessLevel.STAFF));
        assertEquals(List.of(), ids(index));
    }

    @Test
    void unchangedDocuments_areSkipped_afterRestart() {
        index("m", file("a", "PUBLIC", "1"), file("b", "PUBLIC", "2")).refresh();
        embedded = 0;
        KnowledgeIndex restarted = index("m", file("a", "PUBLIC", "1"), file("b", "PUBLIC", "degisti"));
        var report = restarted.refresh();
        assertEquals(1, report.indexedDocuments());
        assertEquals(1, report.skippedDocuments());
        assertEquals(1, embedded);
        assertEquals(List.of("a", "b"), ids(restarted, AccessLevel.PUBLIC));
    }

    @Test
    void restrictedOrRemovedDocument_disappearsFromPublicSearch() {
        index("m", file("a", "PUBLIC", "1"), file("b", "PUBLIC", "2")).refresh();
        KnowledgeIndex restarted = index("m", file("a", "STAFF", "1"));
        assertEquals(1, restarted.refresh().removedDocuments());
        assertEquals(List.of(), ids(restarted, AccessLevel.PUBLIC));
    }

    @Test
    void changedModel_orCorruptIndex_rebuilds() throws Exception {
        index("m", file("a", "PUBLIC", "1")).refresh();
        assertEquals(1, index("baska-model", file("a", "PUBLIC", "1")).refresh().indexedDocuments());
        Files.writeString(dir.resolve("vectors.json"), "bozuk");
        assertEquals(1, index("baska-model", file("a", "PUBLIC", "1")).refresh().indexedDocuments());
    }
}
