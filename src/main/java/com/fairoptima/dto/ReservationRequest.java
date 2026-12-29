package com.fairoptima.dto;

import com.fairoptima.validation.DateRange;
import com.fairoptima.validation.ValidDateRange;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@ValidDateRange
public record ReservationRequest(
        @NotNull(message = "Stant ID boş olamaz") @Positive(message = "Stant ID pozitif olmalıdır") Long boothId,
        @NotNull(message = "Şirket ID boş olamaz") @Positive(message = "Şirket ID pozitif olmalıdır") Long companyId,
        @NotNull(message = "Başlangıç tarihi boş olamaz") LocalDate startDate,
        @NotNull(message = "Bitiş tarihi boş olamaz") LocalDate endDate,

        @NotNull(message = "İstenen güç boş olamaz")
        @Positive(message = "İstenen güç pozitif olmalıdır")
        @DecimalMax(value = "1000", message = "İstenen güç en fazla 1000 kW olabilir") Double requestedPowerKw,

        @NotNull(message = "İstenen ağ portu boş olamaz")
        @Min(value = 0, message = "İstenen ağ portu negatif olamaz")
        @Max(value = 500, message = "İstenen ağ portu en fazla 500 olabilir") Integer requestedNetworkPorts
) implements DateRange {}
