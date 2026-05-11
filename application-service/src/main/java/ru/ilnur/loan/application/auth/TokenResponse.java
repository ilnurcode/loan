package ru.ilnur.loan.application.auth;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
