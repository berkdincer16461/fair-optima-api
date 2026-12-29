package com.fairoptima.identity.security;

import com.fairoptima.identity.dto.TokenResponse;
import com.fairoptima.identity.entity.AppUser;
import com.fairoptima.identity.entity.Permission;
import com.fairoptima.identity.entity.Role;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TokenService {

    /** RFC 9068: erişim token'ını diğer JWT'lerden (ör. ID token) ayıran tür. */
    private static final String ACCESS_TOKEN_TYPE = "at+jwt";

    private final JwtEncoder encoder;
    private final String keyId;
    private final String issuer;
    private final String audience;
    private final Duration ttl;

    public TokenService(RsaKeyProvider keys,
                        @Value("${app.jwt.issuer}") String issuer,
                        @Value("${app.jwt.audience}") String audience,
                        @Value("${app.jwt.access-token-ttl}") Duration ttl) {
        this.encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(keys.signingKey())));
        this.keyId = keys.signingKey().getKeyID();
        this.issuer = issuer;
        this.audience = audience;
        this.ttl = ttl;
    }

    /** Rol ve yetkiler istekten değil, veritabanından yüklenen kullanıcıdan alınır. */
    public TokenResponse createAccessToken(AppUser user) {
        Instant now = Instant.now();
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        String scope = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .distinct().sorted()
                .collect(Collectors.joining(" "));

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).type(ACCESS_TOKEN_TYPE).keyId(keyId).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId())
                .issuer(issuer)
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .claim("preferred_username", user.getUsername())
                .claim("roles", roles)
                .claim("scope", scope)
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", ttl.toSeconds());
    }
}
