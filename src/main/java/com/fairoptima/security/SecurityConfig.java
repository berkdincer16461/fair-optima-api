package com.fairoptima.security;

import org.springframework.context.annotation.Bean;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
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
@EnableMethodSecurity // Service katmanındaki @PreAuthorize kurallarını etkinleştirir
public class SecurityConfig {

    private static final String[] CATALOG = {
            "/api/fairs/**", "/api/halls/**", "/api/booths/**", "/api/booth-types/**",
            "/api/extra-services/**", "/api/pricing/**"
    };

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
            // CORS denetimi kimlik denetiminden önce çalışır; ön kontrol (OPTIONS) token istemez
            .cors(Customizer.withDefaults())
            // CSRF, tarayıcının kimlik bilgisini (çerez, Basic) kendiliğinden göndermesine dayanır.
            // Bearer başlığını tarayıcı kendiliğinden eklemez, bu yüzden koruma gerekmez.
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
                .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")

                // 3. İşlem izinleri: HTTP metodu + yol + token'daki kapsam (scope)
                // Rezervasyonlar. Onay/ret iznini ayrıca Service katmanındaki @PreAuthorize denetler.
                .requestMatchers(HttpMethod.GET, "/api/reservations/**").hasAuthority("SCOPE_reservation:read")
                .requestMatchers(HttpMethod.POST, "/api/reservations/*/approve", "/api/reservations/*/reject")
                    .hasAnyAuthority("SCOPE_reservation:write", "SCOPE_reservation:approve")
                .requestMatchers(HttpMethod.DELETE, "/api/reservations/*/extra-services/*").hasAuthority("SCOPE_reservation:write")
                .requestMatchers(HttpMethod.DELETE, "/api/reservations/**").hasAuthority("SCOPE_reservation:delete")
                .requestMatchers("/api/reservations/**").hasAuthority("SCOPE_reservation:write")
                // Şirketler. Profil (vergi no, telefon) ayrı izin ister.
                .requestMatchers(HttpMethod.GET, "/api/companies/*/profile").hasAuthority("SCOPE_company:profile")
                .requestMatchers(HttpMethod.GET, "/api/companies/**").hasAuthority("SCOPE_company:read")
                .requestMatchers(HttpMethod.DELETE, "/api/companies/*/profile").hasAuthority("SCOPE_company:write")
                .requestMatchers(HttpMethod.DELETE, "/api/companies/**").hasAuthority("SCOPE_company:delete")
                .requestMatchers("/api/companies/**").hasAuthority("SCOPE_company:write")
                // Katalog: fuar, salon, stant, stant tipi, ek hizmet, fiyat
                .requestMatchers(HttpMethod.GET, CATALOG).hasAuthority("SCOPE_catalog:read")
                .requestMatchers(HttpMethod.DELETE, CATALOG).hasAuthority("SCOPE_catalog:delete")
                .requestMatchers(CATALOG).hasAuthority("SCOPE_catalog:write")

                // Yapay zekâ işlevleri: yetki, model çağrılmadan önce denetlenir
                .requestMatchers("/api/ai/**").hasAuthority("SCOPE_ai:use")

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
