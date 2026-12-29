package com.fairoptima.identity.service.impl;

import com.fairoptima.identity.dto.LoginRequest;
import com.fairoptima.identity.dto.TokenResponse;
import com.fairoptima.identity.entity.AppUser;
import com.fairoptima.identity.exception.InvalidCredentialsException;
import com.fairoptima.identity.repository.UserRepository;
import com.fairoptima.identity.security.TokenService;
import com.fairoptima.identity.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final String dummyHash;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        AppUser user = userRepository.findWithRolesByUsername(request.username()).orElse(null);
        // Kullanıcı yoksa da özet hesaplanır: yanıt süresinden hangi kullanıcıların var olduğu anlaşılmasın
        boolean passwordMatches = passwordEncoder.matches(request.password(),
                user != null ? user.getPasswordHash() : dummyHash);

        if (user == null || !passwordMatches || !user.isEnabled()) {
            // Girilen kullanıcı adı yazılmaz: kullanıcı yanlışlıkla parolasını o alana girmiş olabilir
            log.warn("Basarisiz giris: neden={}, kullanici={}",
                    user == null ? "BILINMEYEN_KULLANICI" : !passwordMatches ? "HATALI_PAROLA" : "PASIF_HESAP",
                    user == null ? "-" : user.getId());
            throw new InvalidCredentialsException();
        }
        log.info("Basarili giris: kullanici={}", user.getId());
        return tokenService.createAccessToken(user);
    }
}
