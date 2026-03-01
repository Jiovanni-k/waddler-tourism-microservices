package org.example.rest.security;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {}