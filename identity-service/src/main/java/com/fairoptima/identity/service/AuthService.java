package com.fairoptima.identity.service;

import com.fairoptima.identity.dto.LoginRequest;
import com.fairoptima.identity.dto.TokenResponse;

public interface AuthService {
    TokenResponse login(LoginRequest request);
}
