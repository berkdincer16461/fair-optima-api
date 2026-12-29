package com.fairoptima.identity.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

/** Ana API ile aynı ortak hata biçimi. */
public record ErrorResponse(int status, String error, String message, LocalDateTime timestamp,
                            List<FieldErrorDetail> fieldErrors) {

    public static ErrorResponse of(HttpStatus status, String message) {
        return of(status, message, List.of());
    }

    public static ErrorResponse of(HttpStatus status, String message, List<FieldErrorDetail> fieldErrors) {
        return new ErrorResponse(status.value(), status.getReasonPhrase(), message, LocalDateTime.now(), fieldErrors);
    }
}
