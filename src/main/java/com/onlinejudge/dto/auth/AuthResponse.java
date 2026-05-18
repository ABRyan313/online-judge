package com.onlinejudge.dto.auth;

public record AuthResponse(String token,
                           String identifier,
                           Long expiresAt) {
}
