package com.fairoptima.dto.request;

import com.fairoptima.validation.NotBlankIfPresent;
import com.fairoptima.validation.RejectExplicitNulls;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@RejectExplicitNulls
public record BoothTypePatchRequest(
        @NotBlankIfPresent(message = "Stant tipi adı boş olamaz")
        @Size(max = 100, message = "Stant tipi adı en fazla 100 karakter olabilir")
        String name,

        @DecimalMin(value = "0.10", message = "Fiyat çarpanı en az 0.10 olmalıdır")
        @DecimalMax(value = "10.00", message = "Fiyat çarpanı en fazla 10.00 olabilir")
        @Digits(integer = 3, fraction = 2, message = "Fiyat çarpanı en fazla 2 ondalık basamak içerebilir")
        BigDecimal priceMultiplier,

        @Positive(message = "Varsayılan güç pozitif olmalıdır")
        @DecimalMax(value = "1000", message = "Varsayılan güç en fazla 1000 olabilir")
        Double defaultPowerKw,

        @Positive(message = "Varsayılan ağ portu pozitif olmalıdır")
        @Max(value = 500, message = "Varsayılan ağ portu en fazla 500 olabilir")
        Integer defaultNetworkPorts
) {}
