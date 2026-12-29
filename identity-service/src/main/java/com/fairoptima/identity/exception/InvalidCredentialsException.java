package com.fairoptima.identity.exception;

/** Yanlış parola, bilinmeyen kullanıcı ve pasif hesap için ortak hata; nedenini istemciye açıklamaz. */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Kullanıcı adı veya parola hatalı");
    }
}
