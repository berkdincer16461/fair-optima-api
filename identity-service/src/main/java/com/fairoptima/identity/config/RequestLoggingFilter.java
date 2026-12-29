package com.fairoptima.identity.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Her isteğe izleme kimliği verir ve sonucu günlüğe yazar. Güvenlik filtrelerinden önce çalışır,
 * böylece 401 ve 403 ile biten istekler de kaydedilir.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Request-Id";
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString();
        long start = System.nanoTime();
        MDC.put("requestId", requestId);
        response.setHeader(HEADER, requestId);
        boolean failed = true;
        try {
            chain.doFilter(request, response);
            failed = false;
        } finally {
            int status = failed ? HttpServletResponse.SC_INTERNAL_SERVER_ERROR : response.getStatus();
            long millis = (System.nanoTime() - start) / 1_000_000;
            // Sorgu metni, başlıklar ve gövde bilerek yazılmaz: token, parola veya istem içerebilir
            if (request.getRequestURI().startsWith("/actuator/health")) {
                log.debug("{} {} {} {}ms", request.getMethod(), request.getRequestURI(), status, millis);
            } else {
                log.info("{} {} {} {}ms", request.getMethod(), request.getRequestURI(), status, millis);
            }
            MDC.remove("requestId");
        }
    }
}
