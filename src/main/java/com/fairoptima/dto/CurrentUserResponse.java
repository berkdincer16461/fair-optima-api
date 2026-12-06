package com.fairoptima.dto;

import java.util.List;

public record CurrentUserResponse(
        String username,
        List<String> roles,
        Long companyId
) {}