package com.fairoptima.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Tüm hataların ortak JSON modeli. fieldErrors, alana bağlı hata yoksa boş listedir. */
public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        List<FieldErrorDetail> fieldErrors
) {
    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, LocalDateTime.now(), List.of());
    }

    public ErrorResponse(int status, String error, String message, List<FieldErrorDetail> fieldErrors) {
        this(status, error, message, LocalDateTime.now(), List.copyOf(fieldErrors));
    }
}
