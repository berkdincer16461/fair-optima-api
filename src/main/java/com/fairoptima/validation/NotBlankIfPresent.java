package com.fairoptima.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** PATCH için: alan gönderilmemişse geçerli, gönderilmişse boş veya yalnızca boşluk olamaz. */
@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NotBlankIfPresentValidator.class)
public @interface NotBlankIfPresent {
    String message() default "Gönderildiğinde boş olamaz";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
