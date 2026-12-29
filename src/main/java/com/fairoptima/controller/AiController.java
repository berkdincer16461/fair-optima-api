package com.fairoptima.controller;

import com.fairoptima.dto.request.BoothSuggestionRequest;
import com.fairoptima.dto.response.BoothSuggestionResponse;
import com.fairoptima.service.BoothSuggestionService;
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

    public AiController(BoothSuggestionService boothSuggestionService) {
        this.boothSuggestionService = boothSuggestionService;
    }

    @PostMapping("/booth-suggestions")
    @Operation(summary = "Ihtiyac metninden stant tipi oner",
            description = "Sirket kullaniciya ait olmali. Hicbir kaydi degistirmez. "
                    + "429: kota doldu, 502: model gecersiz yanit verdi, 503: modele erisilemiyor, 504: zaman asimi")
    public BoothSuggestionResponse suggestBoothType(@Valid @RequestBody BoothSuggestionRequest request) {
        return boothSuggestionService.suggest(request);
    }
}
