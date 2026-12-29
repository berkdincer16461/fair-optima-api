package com.fairoptima.service;

import com.fairoptima.ai.AiGateway;
import com.fairoptima.ai.AiQuota;
import com.fairoptima.dto.request.DocumentQuestionRequest;
import com.fairoptima.dto.response.DocumentAnswerResponse;
import com.fairoptima.exception.AiException;
import com.fairoptima.rag.*;
import com.fairoptima.security.AdminLoginExtension;
import com.fairoptima.service.impl.DocumentQuestionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(AdminLoginExtension.class)
class DocumentQuestionServiceTest {

    private final KnowledgeIndex index = mock(KnowledgeIndex.class);
    private final AiGateway gateway = mock(AiGateway.class);
    private final DocumentQuestionService service =
            new DocumentQuestionServiceImpl(index, gateway, mock(AiQuota.class), null, null, 100);

    @BeforeEach
    void setUp() {
        when(gateway.guard(any(), any())).thenAnswer(call -> call.<Supplier<?>>getArgument(1).get());
        when(index.search(any(), any())).thenReturn(List.of(
                new RetrievedChunk("kurulum", "kurulum-02", "Kurulum", "Kurulum Kuralları > Stant yüksekliği\nYükseklik en fazla 3,5 metredir.", 0.8)));
    }

    private String quote = "yükseklik en fazla 3,5 metredir";

    private DocumentAnswerResponse ask() {
        return service.answer(new DocumentQuestionRequest("Yukseklik kac metre?"));
    }

    private void modelReturns(boolean answerable, String answer, String... sources) {
        when(gateway.askWithThinking(any(), any(), any(), any(), any(), any(), anyInt()))
                .thenReturn(new ModelAnswer(List.of(quote), List.of(sources), answerable, answer));
    }

    @Test
    void validAnswer_getsSourceFromServerRecords() {
        modelReturns(true, "En fazla 3,5 metre.", "kurulum-02");
        assertEquals(new DocumentAnswerResponse(true,
                "En fazla 3,5 metre.\n\nBelgedeki ifade: \"Yükseklik en fazla 3,5 metredir.\"",
                List.of(new DocumentAnswerResponse.Source("kurulum", "kurulum-02", "Kurulum"))), ask());
    }

    @Test
    void evidence_isFoundByServer_evenIfModelPicksNone() {
        quote = "";
        modelReturns(true, "Yükseklik en fazla 3,5 metre olabilir.");
        DocumentAnswerResponse response = ask();
        assertTrue(response.answer().endsWith("Belgedeki ifade: \"Yükseklik en fazla 3,5 metredir.\""));
        assertEquals("kurulum-02", response.sources().getFirst().chunkId());
    }

    @Test
    void unknownSource_orNoSupportInDocuments_is502() {
        modelReturns(true, "En fazla 3,5 metre.", "gizli-01");
        assertThrows(AiException.class, this::ask);
        quote = "";
        modelReturns(true, "Stantlar mavi renge boyanmalıdır.", "kurulum-02");
        assertThrows(AiException.class, this::ask);
        quote = "Kurulum Kuralları Stant yüksekliği"; // başlık kanıt sayılmaz
        modelReturns(true, "Stantlar mavi renge boyanmalıdır.", "kurulum-02");
        assertThrows(AiException.class, this::ask);
    }

    @Test
    void sentencesContradictingEvidence_areDropped() {
        modelReturns(true, "En fazla 9 metre. Yükseklik 3,5 metredir.", "kurulum-02");
        assertTrue(ask().answer().startsWith("Yükseklik 3,5 metredir."));

        when(index.search(any(), any())).thenReturn(List.of(
                new RetrievedChunk("sss", "sss-01", "SSS", "Stantta yemek pişirmek yasaktır.", 0.8)));
        quote = "Stantta yemek pişirmek yasaktır.";
        modelReturns(true, "Stantta yemek pişirebilirsiniz.", "sss-01");
        assertEquals("Belgedeki ifade: \"Stantta yemek pişirmek yasaktır.\"", ask().answer());
    }

    @Test
    void unanswerable_dropsModelText_andNoEvidenceSkipsModel() {
        modelReturns(false, "Bu bilgi gizli belgede.", "kurulum-02");
        DocumentAnswerResponse unanswerable = ask();
        assertFalse(unanswerable.answerable());
        assertFalse(unanswerable.answer().contains("gizli"));
        assertTrue(unanswerable.sources().isEmpty());

        clearInvocations(gateway);
        when(index.search(any(), any())).thenReturn(List.of());
        assertEquals(unanswerable, ask());
        verify(gateway, never()).askWithThinking(any(), any(), any(), any(), any(), any(), anyInt());
    }

    @Test
    void accessLevels_comeFromToken() {
        when(index.search(any(), any())).thenReturn(List.of());
        AdminLoginExtension.login("c", "SCOPE_ai:use");
        ask();
        verify(index).search(any(), eq(Set.of(AccessLevel.PUBLIC)));
        AdminLoginExtension.login("s", "SCOPE_ai:use", "SCOPE_docs:staff");
        ask();
        verify(index).search(any(), eq(Set.of(AccessLevel.PUBLIC, AccessLevel.STAFF)));
    }
}
