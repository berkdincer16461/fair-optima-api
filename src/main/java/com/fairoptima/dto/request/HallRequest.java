package com.fairoptima.dto.request;

import jakarta.validation.constraints.*;

public record HallRequest(
        @NotBlank(message = "Salon adı boş olamaz")
        @Size(max = 100, message = "Salon adı en fazla 100 karakter olabilir")
        String name,

        @NotNull(message = "Alan büyüklüğü boş olamaz")
        @Positive(message = "Alan büyüklüğü pozitif olmalıdır")
        @DecimalMax(value = "100000", message = "Alan büyüklüğü en fazla 100000 olabilir")
        Double areaSquareMeters,

        @NotNull(message = "Azami güç boş olamaz")
        @Positive(message = "Azami güç pozitif olmalıdır")
        @DecimalMax(value = "10000", message = "Azami güç en fazla 10000 olabilir")
        Double maxPowerKw,

        @NotNull(message = "Azami ağ portu boş olamaz")
        @Positive(message = "Azami ağ portu pozitif olmalıdır")
        @Max(value = 10000, message = "Azami ağ portu en fazla 10000 olabilir")
        Integer maxNetworkPorts,

        @NotNull(message = "Fuar ID boş olamaz")
        @Positive(message = "Fuar ID pozitif olmalıdır")
        Long fairId
) {}
