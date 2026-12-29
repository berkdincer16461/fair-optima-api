package com.fairoptima.dto;

import com.fairoptima.dto.response.ExtraServiceResponse;
import com.fairoptima.entity.enums.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Tek kayıt yanıtı. Listedeki alanlara ek olarak seçilen ek hizmetleri içerir. */
public record ReservationDetailResponse(
        Long id,
        Long boothId,
        String boothCode,
        Long companyId,
        String companyName,
        LocalDate startDate,
        LocalDate endDate,
        ReservationStatus status,
        Double requestedPowerKw,
        Integer requestedNetworkPorts,
        LocalDateTime createdAt,
        List<ExtraServiceResponse> extraServices,
        BigDecimal extraServicesDailyTotal
) {}
