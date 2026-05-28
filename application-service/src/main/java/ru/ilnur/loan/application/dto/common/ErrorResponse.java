package ru.ilnur.loan.application.dto.common;

import java.time.Instant;

public record ErrorResponse(
        String message,
        Instant timestamp
) {
}