package ru.ilnur.loan.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApplicationCreatedEvent(
        UUID applicationId,
        Integer age,
        BigDecimal monthlyIncome,
        BigDecimal requestedAmount,
        Integer termMonths,
        Instant createdAt
) {
}
