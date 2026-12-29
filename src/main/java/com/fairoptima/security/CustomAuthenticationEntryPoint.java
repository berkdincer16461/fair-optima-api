package com.fairoptima.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Eksik veya geçersiz token: 401. Açık anahtarlar alınamadığı için doğrulama yapılamıyorsa: 503. */
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log = LoggerFactory.getLogger(CustomAuthenticationEntryPoint.class);

    private final SecurityErrorWriter errorWriter;

    public CustomAuthenticationEntryPoint(SecurityErrorWriter errorWriter) {
        this.errorWriter = errorWriter;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException exception) throws IOException {
        if (exception instanceof AuthenticationServiceException) {
            log.error("Kimlik servisinden acik anahtarlar alinamadi: {}", exception.getMessage());
            errorWriter.write(response, HttpStatus.SERVICE_UNAVAILABLE,
                    "Kimlik doğrulama servisine şu anda erişilemiyor.");
            return;
        }
        // Ayrıntılı neden (süre, imza, hedef...) günlükte kalır, istemciye genel mesaj döner
        log.warn("Kimlik dogrulama reddedildi: {}", exception.getMessage());
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        errorWriter.write(response, HttpStatus.UNAUTHORIZED,
                "Kimlik doğrulama başarısız: geçerli bir Bearer token gönderin.");
    }
}
