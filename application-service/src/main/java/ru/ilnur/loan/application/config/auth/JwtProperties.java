package ru.ilnur.loan.application.config.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        long accessExpirationMinutes,
        long refreshExpirationDays
) {
}