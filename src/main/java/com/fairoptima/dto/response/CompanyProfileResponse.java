package com.fairoptima.dto.response;

public record CompanyProfileResponse(
        Long companyId,
        String taxNumber,
        String phone,
        String address,
        Integer employeeCount
) {}
