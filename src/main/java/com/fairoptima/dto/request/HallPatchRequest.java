package com.fairoptima.dto.request;

import com.fairoptima.validation.NotBlankIfPresent;
import com.fairoptima.validation.RejectExplicitNulls;
import jakarta.validation.constraints.*;

@RejectExplicitNulls
public record HallPatchRequest(
        @NotBlankIfPresent(message = "Salon adı boş olamaz")
        @Size(max = 100, message = "Salon adı en fazla 100 karakter olabilir")
        String name,

        @Positive(message = "Alan büyüklüğü pozitif olmalıdır")
        @DecimalMax(value = "100000", message = "Alan büyüklüğü en fazla 100000 olabilir")
        Double areaSquareMeters,

        @Positive(message = "Azami güç pozitif olmalıdır")
        @DecimalMax(value = "10000", message = "Azami güç en fazla 10000 olabilir")
        Double maxPowerKw,

        @Positive(message = "Azami ağ portu pozitif olmalıdır")
        @Max(value = 10000, message = "Azami ağ portu en fazla 10000 olabilir")
        Integer maxNetworkPorts,

        @Positive(message = "Fuar ID pozitif olmalıdır")
        Long fairId
) {}
