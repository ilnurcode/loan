package ru.ilnur.loan.application.dto.auth;

import java.time.Instant;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        Instant refreshTokenExpiresAt
) {
}