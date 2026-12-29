package com.fairoptima.dto.request;

import com.fairoptima.entity.enums.FairStatus;
import com.fairoptima.validation.DateRange;
import com.fairoptima.validation.NotBlankIfPresent;
import com.fairoptima.validation.RejectExplicitNulls;
import com.fairoptima.validation.ValidDateRange;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidDateRange
@RejectExplicitNulls
public record FairPatchRequest(
        @NotBlankIfPresent(message = "Fuar adı boş olamaz")
        @Size(max = 150, message = "Fuar adı en fazla 150 karakter olabilir") String name,

        @Size(max = 200, message = "Tema en fazla 200 karakter olabilir") String theme,

        LocalDate startDate,
        LocalDate endDate,

        @NotBlankIfPresent(message = "Konum boş olamaz")
        @Size(max = 200, message = "Konum en fazla 200 karakter olabilir") String location,

        FairStatus status
) implements DateRange {}
