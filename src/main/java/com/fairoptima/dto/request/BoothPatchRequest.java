package com.fairoptima.dto.request;

import com.fairoptima.entity.enums.BoothStatus;
import com.fairoptima.validation.RejectExplicitNulls;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@RejectExplicitNulls
public record BoothPatchRequest(
        @Pattern(regexp = BoothRequest.CODE_REGEX, message = BoothRequest.CODE_MESSAGE)
        String boothCode,

        @DecimalMin(value = "1", message = "Alan en az 1 m² olmalıdır")
        @DecimalMax(value = "1000", message = "Alan en fazla 1000 m² olabilir")
        Double areaSquareMeters,

        @Positive(message = "Baz fiyat pozitif olmalıdır")
        @Digits(integer = 8, fraction = 2, message = "Baz fiyat en fazla 8 tam ve 2 ondalık basamak içerebilir")
        BigDecimal basePrice,

        @Positive(message = "Gerekli güç pozitif olmalıdır")
        @DecimalMax(value = "1000", message = "Gerekli güç en fazla 1000 kW olabilir")
        Double requiredPowerKw,

        @Min(value = 1, message = "Ağ portu sayısı en az 1 olmalıdır")
        @Max(value = 500, message = "Ağ portu sayısı en fazla 500 olabilir")
        Integer networkPorts,

        BoothStatus status,

        @Positive(message = "Salon ID pozitif olmalıdır") Long hallId,

        @Positive(message = "Stant tipi ID pozitif olmalıdır") Long boothTypeId
) {}
