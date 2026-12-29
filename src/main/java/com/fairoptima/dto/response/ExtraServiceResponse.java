package com.fairoptima.dto.response;

import java.math.BigDecimal;

public record ExtraServiceResponse(
        Long id,
        String name,
        String description,
        BigDecimal dailyPrice,
        boolean active
) {}
