package com.fairoptima.controller;

import com.fairoptima.dto.request.BoothSuggestionRequest;
import com.fairoptima.dto.request.DocumentQuestionRequest;
import com.fairoptima.dto.response.BoothSuggestionResponse;
import com.fairoptima.dto.response.DocumentAnswerResponse;
import com.fairoptima.dto.response.IndexReportResponse;
import com.fairoptima.service.BoothSuggestionService;
import com.fairoptima.service.DocumentQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI", description = "Yerel dil modeliyle calisan islevler (ai:use)")
public class AiController {

    private final BoothSuggestionService boothSuggestionService;
    private final DocumentQuestionService documentQuestionService;

    public AiController(BoothSuggestionService boothSuggestionService,
                        DocumentQuestionService documentQuestionService) {
        this.boothSuggestionService = boothSuggestionService;
        this.documentQuestionService = documentQuestionService;
    }

    @PostMapping("/booth-suggestions")
    @Operation(summary = "Ihtiyac metninden stant tipi oner",
            description = "Sirket kullaniciya ait olmali. Hicbir kaydi degistirmez. "
                    + "429: kota doldu, 502: model gecersiz yanit verdi, 503: modele erisilemiyor, 504: zaman asimi")
    public BoothSuggestionResponse suggestBoothType(@Valid @RequestBody BoothSuggestionRequest request) {
        return boothSuggestionService.suggest(request);
    }

    @PostMapping("/questions")
    @Operation(summary = "Fuar belgelerine gore soru yanitla",
            description = "Yanit yalnizca belgelere dayanir ve kaynaklariyla doner. "
                    + "STAFF belgeleri yalnizca docs:staff kapsami olan kullanicilar icin aranir")
    public DocumentAnswerResponse ask(@Valid @RequestBody DocumentQuestionRequest request) {
        return documentQuestionService.answer(request);
    }

    @PostMapping("/documents/index")
    @Operation(summary = "Belge dizinini guncelle (ADMIN)", description = "Degismeyen belgeler atlanir")
    public IndexReportResponse refreshIndex() {
        return documentQuestionService.refreshIndex();
    }
}
