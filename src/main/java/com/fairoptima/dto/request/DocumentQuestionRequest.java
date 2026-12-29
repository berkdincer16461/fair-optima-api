package com.fairoptima.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentQuestionRequest(
        @NotBlank(message = "Soru boş olamaz")
        @Size(min = 5, max = 500, message = "Soru 5 ile 500 karakter arasında olmalıdır")
        String question
) {}
