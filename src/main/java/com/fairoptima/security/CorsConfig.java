package com.fairoptima.security;

import com.fairoptima.config.RequestLoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.DefaultCorsProcessor;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

/** Hangi web sitelerinin tarayıcıdan bu API'yi çağırabileceği. */
@Configuration
public class CorsConfig {

    // Spring Security bu bean'i adından ("corsFilter") tanır ve kimlik denetiminden önce çalıştırır
    @Bean
    public CorsFilter corsFilter(@Value("${app.cors.allowed-origins}") List<String> allowedOrigins,
                                 SecurityErrorWriter errorWriter) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of(RequestLoggingFilter.HEADER));
        config.setAllowCredentials(false); // çerez kullanılmıyor
        config.setMaxAge(Duration.ofHours(1));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        CorsFilter filter = new CorsFilter(source);
        filter.setCorsProcessor(new DefaultCorsProcessor() {
            // Varsayılan yanıt düz metindir; ortak JSON hata biçimine çevrilir
            @Override
            protected void rejectRequest(ServerHttpResponse response) throws IOException {
                errorWriter.write(((ServletServerHttpResponse) response).getServletResponse(),
                        HttpStatus.FORBIDDEN, "Bu köken, metot veya başlık için CORS izni yok.");
            }
        });
        return filter;
    }
}
