package com.fairoptima.dto;

import com.fairoptima.validation.DateRange;
import com.fairoptima.validation.RejectExplicitNulls;
import com.fairoptima.validation.ValidDateRange;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@ValidDateRange
@RejectExplicitNulls
public record ReservationPatchRequest(
        LocalDate startDate,
        LocalDate endDate,

        @Positive(message = "İstenen güç pozitif olmalıdır")
        @DecimalMax(value = "1000", message = "İstenen güç en fazla 1000 kW olabilir") Double requestedPowerKw,

        @Min(value = 0, message = "İstenen ağ portu negatif olamaz")
        @Max(value = 500, message = "İstenen ağ portu en fazla 500 olabilir") Integer requestedNetworkPorts
) implements DateRange {}
