package com.fairoptima.exception;

import org.springframework.http.HttpStatus;

/** Yapay zekâ çağrısının beklenen hataları. Her birinin HTTP kodu bellidir, hiçbiri 500 değildir. */
public class AiException extends RuntimeException {

    private final HttpStatus status;
    private final Long retryAfterSeconds;

    private AiException(HttpStatus status, String message, Long retryAfterSeconds, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    /** 429: kullanıcı kısa sürede çok fazla çağrı yaptı. */
    public static AiException quotaExceeded(long retryAfterSeconds) {
        return new AiException(HttpStatus.TOO_MANY_REQUESTS,
                "Yapay zekâ kullanım sınırına ulaştınız. " + retryAfterSeconds + " saniye sonra tekrar deneyin.",
                retryAfterSeconds, null);
    }

    /** 502: model yanıt verdi ama yanıt kurallara uymuyor. */
    public static AiException invalidOutput(String reason) {
        return new AiException(HttpStatus.BAD_GATEWAY,
                "Yapay zekâ modeli geçerli bir yanıt üretemedi: " + reason, null, null);
    }

    /** 503: model servisine ulaşılamıyor. */
    public static AiException unavailable(Throwable cause) {
        return new AiException(HttpStatus.SERVICE_UNAVAILABLE,
                "Yapay zekâ modeline şu anda erişilemiyor.", null, cause);
    }

    /** 504: model süresi içinde yanıt vermedi. */
    public static AiException timeout(Throwable cause) {
        return new AiException(HttpStatus.GATEWAY_TIMEOUT,
                "Yapay zekâ modeli zamanında yanıt vermedi.", null, cause);
    }

    public HttpStatus getStatus() { return status; }
    public Long getRetryAfterSeconds() { return retryAfterSeconds; }
}
