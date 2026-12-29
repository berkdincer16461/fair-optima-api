package com.fairoptima.security;

import org.springframework.context.annotation.Bean;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter;

    public SecurityConfig(CustomAuthenticationEntryPoint authenticationEntryPoint,
                          CustomAccessDeniedHandler accessDeniedHandler,
                          Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            .authorizeHttpRequests(auth -> auth
                // 1. Hata ve Dokümantasyon Uçları
                .requestMatchers("/error").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                // 2. Actuator Uçları (Health ve Info serbest, yönetim uçları ADMIN)
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")

                // 3. RBAC Yetki Matrisi (HTTP Metot Bazlı)
                .requestMatchers(HttpMethod.POST, "/api/reservations/*/approve", "/api/reservations/*/reject").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/extra-services/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/extra-services/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/extra-services/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/reservations/*/extra-services/*", "/api/companies/*/profile").hasAnyRole("COMPANY", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("READONLY", "COMPANY", "STAFF", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/**").hasAnyRole("COMPANY", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/**").hasAnyRole("COMPANY", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/**").hasAnyRole("COMPANY", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")

                // 4. Diğer tüm istekler kimlik doğrulamasına tabi
                .anyRequest().authenticated()
            )
            // Token yalnızca Authorization: Bearer başlığından okunur
            .oauth2ResourceServer(oauth2 -> oauth2
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                .withObjectPostProcessor(new ObjectPostProcessor<BearerTokenAuthenticationFilter>() {
                    // Varsayılan davranış, JWKS'e ulaşılamadığında 500 üretir; bunun yerine ortak JSON ile 503 döner
                    @Override
                    public <O extends BearerTokenAuthenticationFilter> O postProcess(O filter) {
                        filter.setAuthenticationFailureHandler(authenticationEntryPoint::commence);
                        return filter;
                    }
                }));

        return http.build();
    }
}
