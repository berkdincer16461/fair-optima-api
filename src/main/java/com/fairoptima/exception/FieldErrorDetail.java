package com.fairoptima.exception;

/** Hatalı tek bir alan ve kullanıcıya gösterilecek açıklaması. */
public record FieldErrorDetail(String field, String message) {
}
