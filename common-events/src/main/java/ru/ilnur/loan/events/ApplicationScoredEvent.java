package ru.ilnur.loan.events;

import java.time.Instant;
import java.util.UUID;

public record ApplicationScoredEvent(
        UUID applicationId,
        ApplicationStatus status,
        String reason,
        Instant scoredAt
) {
}
