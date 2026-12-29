package com.fairoptima.dto.request;

import com.fairoptima.validation.NotBlankIfPresent;
import com.fairoptima.validation.RejectExplicitNulls;
import jakarta.validation.constraints.*;

@RejectExplicitNulls
public record CompanyProfilePatchRequest(
        @Pattern(regexp = CompanyProfileRequest.TAX_REGEX, message = CompanyProfileRequest.TAX_MESSAGE)
        String taxNumber,

        @Pattern(regexp = CompanyProfileRequest.PHONE_REGEX, message = CompanyProfileRequest.PHONE_MESSAGE)
        String phone,

        @NotBlankIfPresent(message = "Adres boş olamaz")
        @Size(max = 300, message = "Adres en fazla 300 karakter olabilir")
        String address,

        @Min(value = 1, message = "Çalışan sayısı en az 1 olmalıdır")
        @Max(value = 1000000, message = "Çalışan sayısı en fazla 1000000 olabilir")
        Integer employeeCount
) {}
