package com.fairoptima.exception;

import java.util.List;

public class BadRequestException extends RuntimeException {

    private final List<FieldErrorDetail> fieldErrors;

    public BadRequestException(String message) {
        this(message, List.of());
    }

    public BadRequestException(String message, List<FieldErrorDetail> fieldErrors) {
        super(message);
        this.fieldErrors = List.copyOf(fieldErrors);
    }

    /** Tek bir alana bağlı iş kuralı ihlali. */
    public static BadRequestException forField(String field, String message) {
        return new BadRequestException(message, List.of(new FieldErrorDetail(field, message)));
    }

    public List<FieldErrorDetail> getFieldErrors() {
        return fieldErrors;
    }
}
