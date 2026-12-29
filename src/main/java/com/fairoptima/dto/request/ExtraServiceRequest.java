package com.fairoptima.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ExtraServiceRequest(
        @NotBlank(message = "Hizmet adı boş olamaz")
        @Size(max = 100, message = "Hizmet adı en fazla 100 karakter olabilir")
        String name,

        @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir")
        String description,

        @NotNull(message = "Günlük ücret boş olamaz")
        @Positive(message = "Günlük ücret pozitif olmalıdır")
        @Digits(integer = 8, fraction = 2, message = "Günlük ücret en fazla 8 tam ve 2 ondalık basamak içerebilir")
        BigDecimal dailyPrice,

        @NotNull(message = "Aktiflik bilgisi boş olamaz")
        Boolean active
) {}
