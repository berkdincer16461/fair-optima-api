package com.fairoptima.dto.request;

import com.fairoptima.validation.NotBlankIfPresent;
import com.fairoptima.validation.RejectExplicitNulls;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@RejectExplicitNulls
public record ExtraServicePatchRequest(
        @NotBlankIfPresent(message = "Hizmet adı boş olamaz")
        @Size(max = 100, message = "Hizmet adı en fazla 100 karakter olabilir")
        String name,

        @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir")
        String description,

        @Positive(message = "Günlük ücret pozitif olmalıdır")
        @Digits(integer = 8, fraction = 2, message = "Günlük ücret en fazla 8 tam ve 2 ondalık basamak içerebilir")
        BigDecimal dailyPrice,

        Boolean active
) {}
