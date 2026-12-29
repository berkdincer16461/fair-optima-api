package com.fairoptima.identity.controller;

import com.fairoptima.identity.dto.LoginRequest;
import com.fairoptima.identity.dto.TokenResponse;
import com.fairoptima.identity.security.RsaKeyProvider;
import com.fairoptima.identity.service.AuthService;
import com.nimbusds.jose.jwk.JWKSet;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final Map<String, Object> jwks;

    public AuthController(AuthService authService, RsaKeyProvider keys) {
        this.authService = authService;
        this.jwks = new JWKSet(keys.publicKey()).toJSONObject(true);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(authService.login(request));
    }

    /** Ana API'nin imza doğrulamada kullandığı açık anahtarlar. */
    @GetMapping("/jwks")
    public Map<String, Object> jwks() {
        return jwks;
    }
}
