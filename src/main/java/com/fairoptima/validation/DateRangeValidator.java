package com.fairoptima.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, DateRange> {

    @Override
    public boolean isValid(DateRange value, ConstraintValidatorContext context) {
        if (value == null || isOrdered(value.startDate(), value.endDate())) {
            return true;
        }
        // Hata, sınıfın geneline değil endDate alanına yazılır; istemci hangi alanı düzelteceğini görür.
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("endDate")
                .addConstraintViolation();
        return false;
    }

    /**
     * Eksik tarih burada hata sayılmaz: zorunluluk @NotNull'un işidir, PATCH'te ise
     * eksik tarih servis katmanında mevcut kayıtla birleştirildikten sonra denetlenir.
     */
    public static boolean isOrdered(LocalDate start, LocalDate end) {
        return start == null || end == null || !end.isBefore(start);
    }
}
