package com.fairoptima.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record BoothTypeRequest(
        @NotBlank(message = "Stant tipi adı boş olamaz")
        @Size(max = 100, message = "Stant tipi adı en fazla 100 karakter olabilir")
        String name,

        @NotNull(message = "Fiyat çarpanı boş olamaz")
        @DecimalMin(value = "0.10", message = "Fiyat çarpanı en az 0.10 olmalıdır")
        @DecimalMax(value = "10.00", message = "Fiyat çarpanı en fazla 10.00 olabilir")
        @Digits(integer = 3, fraction = 2, message = "Fiyat çarpanı en fazla 2 ondalık basamak içerebilir")
        BigDecimal priceMultiplier,

        @NotNull(message = "Varsayılan güç boş olamaz")
        @Positive(message = "Varsayılan güç pozitif olmalıdır")
        @DecimalMax(value = "1000", message = "Varsayılan güç en fazla 1000 olabilir")
        Double defaultPowerKw,

        @NotNull(message = "Varsayılan ağ portu boş olamaz")
        @Positive(message = "Varsayılan ağ portu pozitif olmalıdır")
        @Max(value = 500, message = "Varsayılan ağ portu en fazla 500 olabilir")
        Integer defaultNetworkPorts
) {}
