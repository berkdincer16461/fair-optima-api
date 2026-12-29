package com.fairoptima.identity.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
