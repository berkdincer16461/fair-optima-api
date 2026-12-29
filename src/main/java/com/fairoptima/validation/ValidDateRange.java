package com.fairoptima.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Sınıf düzeyinde kural: bitiş tarihi başlangıç tarihinden önce olamaz (aynı gün olabilir). */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateRangeValidator.class)
public @interface ValidDateRange {
    String message() default "Bitiş tarihi başlangıç tarihinden önce olamaz";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
