package com.fairoptima.dto;

import com.fairoptima.validation.NotBlankIfPresent;
import com.fairoptima.validation.RejectExplicitNulls;
import jakarta.validation.constraints.*;

@RejectExplicitNulls
public record CompanyPatchRequest(
        @NotBlankIfPresent(message = "Şirket adı boş olamaz")
        @Size(max = 150, message = "Şirket adı en fazla 150 karakter olabilir") String name,

        @NotBlankIfPresent(message = "Sektör boş olamaz")
        @Size(max = 100, message = "Sektör en fazla 100 karakter olabilir") String sector,

        @NotBlankIfPresent(message = "E-posta boş olamaz")
        @Email(message = "Geçerli bir e-posta adresi girin")
        @Size(max = 150, message = "E-posta en fazla 150 karakter olabilir") String contactEmail,

        @Pattern(regexp = CompanyRequest.WEBSITE_REGEX, message = CompanyRequest.WEBSITE_MESSAGE)
        @Size(max = 255, message = "Web adresi en fazla 255 karakter olabilir") String website,

        @Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir") String description
) {}
