package com.fairoptima.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record BoothRequest(
        @NotBlank(message = "Stant kodu boş olamaz")
        @Pattern(regexp = CODE_REGEX, message = CODE_MESSAGE)
        String boothCode,

        @NotNull(message = "Alan büyüklüğü boş olamaz")
        @DecimalMin(value = "1", message = "Alan en az 1 m² olmalıdır")
        @DecimalMax(value = "1000", message = "Alan en fazla 1000 m² olabilir")
        Double areaSquareMeters,

        @NotNull(message = "Baz fiyat boş olamaz")
        @Positive(message = "Baz fiyat pozitif olmalıdır")
        @Digits(integer = 8, fraction = 2, message = "Baz fiyat en fazla 8 tam ve 2 ondalık basamak içerebilir")
        BigDecimal basePrice,

        @NotNull(message = "Gerekli güç boş olamaz")
        @Positive(message = "Gerekli güç pozitif olmalıdır")
        @DecimalMax(value = "1000", message = "Gerekli güç en fazla 1000 kW olabilir")
        Double requiredPowerKw,

        @NotNull(message = "Ağ portu boş olamaz")
        @Min(value = 1, message = "Ağ portu sayısı en az 1 olmalıdır")
        @Max(value = 500, message = "Ağ portu sayısı en fazla 500 olabilir")
        Integer networkPorts,

        @NotNull(message = "Salon ID boş olamaz")
        @Positive(message = "Salon ID pozitif olmalıdır")
        Long hallId,

        @NotNull(message = "Stant tipi ID boş olamaz")
        @Positive(message = "Stant tipi ID pozitif olmalıdır")
        Long boothTypeId
) {
    public static final String CODE_REGEX = "[A-Z]{1,3}-[0-9]{1,4}";
    public static final String CODE_MESSAGE = "Stant kodu A-101 biçiminde olmalıdır (1-3 büyük harf, tire, 1-4 rakam)";
}
