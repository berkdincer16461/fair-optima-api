package com.fairoptima.dto;

import jakarta.validation.constraints.*;

public record CompanyRequest(
        @NotBlank(message = "Şirket adı boş olamaz")
        @Size(max = 150, message = "Şirket adı en fazla 150 karakter olabilir") String name,

        @NotBlank(message = "Sektör boş olamaz")
        @Size(max = 100, message = "Sektör en fazla 100 karakter olabilir") String sector,

        @NotBlank(message = "E-posta boş olamaz")
        @Email(message = "Geçerli bir e-posta adresi girin")
        @Size(max = 150, message = "E-posta en fazla 150 karakter olabilir") String contactEmail,

        @Pattern(regexp = WEBSITE_REGEX, message = WEBSITE_MESSAGE)
        @Size(max = 255, message = "Web adresi en fazla 255 karakter olabilir") String website,

        @Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir") String description
) {
    // Web adresi isteğe bağlıdır; boş metin "adres yok" anlamına gelir.
    public static final String WEBSITE_REGEX = "^$|^https?://\\S+$";
    public static final String WEBSITE_MESSAGE = "Web adresi http:// veya https:// ile başlamalıdır";
}
