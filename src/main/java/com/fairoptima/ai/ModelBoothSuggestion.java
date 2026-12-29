package com.fairoptima.ai;

import jakarta.validation.constraints.*;

/** Modelin doldurduğu ham öneri. Doğrulanmadan kullanıcıya gösterilmez. Alan sırası üretim sırasıdır. */
public record ModelBoothSuggestion(
        @NotNull @DecimalMin("0") @DecimalMax("1000") Double requiredPowerKw,
        @NotNull @Min(0) @Max(500) Integer requiredNetworkPorts,
        @NotBlank @Size(max = 100) String boothTypeName,
        @NotBlank @Size(min = 10, max = 500) String reason
) {}
