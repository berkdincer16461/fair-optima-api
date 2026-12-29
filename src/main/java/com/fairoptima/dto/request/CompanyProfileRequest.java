package com.fairoptima.dto.request;

import jakarta.validation.constraints.*;

public record CompanyProfileRequest(
        @NotBlank(message = "Vergi numarası boş olamaz")
        @Pattern(regexp = TAX_REGEX, message = TAX_MESSAGE)
        String taxNumber,

        @NotBlank(message = "Telefon boş olamaz")
        @Pattern(regexp = PHONE_REGEX, message = PHONE_MESSAGE)
        String phone,

        @NotBlank(message = "Adres boş olamaz")
        @Size(max = 300, message = "Adres en fazla 300 karakter olabilir")
        String address,

        @NotNull(message = "Çalışan sayısı boş olamaz")
        @Min(value = 1, message = "Çalışan sayısı en az 1 olmalıdır")
        @Max(value = 1000000, message = "Çalışan sayısı en fazla 1000000 olabilir")
        Integer employeeCount
) {
    public static final String TAX_REGEX = "[0-9]{10}";
    public static final String TAX_MESSAGE = "Vergi numarası 10 rakamdan oluşmalıdır";
    public static final String PHONE_REGEX = "\\+90[0-9]{10}";
    public static final String PHONE_MESSAGE = "Telefon +905321234567 biçiminde olmalıdır";
}
