package ru.ilnur.loan.application.config.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.user")
public record AppUserProperties(
        String username,
        String password
) {
}