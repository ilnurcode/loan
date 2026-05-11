package ru.ilnur.loan.application.dto;

import ru.ilnur.loan.events.ApplicationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LoanApplicationResponse(
        UUID id,
        String fullName,
        Integer age,
        BigDecimal monthlyIncome,
        BigDecimal requestedAmount,
        Integer termMonths,
        ApplicationStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
