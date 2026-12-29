package com.fairoptima.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BoothSuggestionRequest(
        @NotNull(message = "Şirket ID boş olamaz")
        @Positive(message = "Şirket ID pozitif olmalıdır")
        Long companyId,

        @NotBlank(message = "İhtiyaç metni boş olamaz")
        @Size(min = 10, max = 1000, message = "İhtiyaç metni 10 ile 1000 karakter arasında olmalıdır")
        String requirements
) {}
