package ru.ilnur.loan.scoring.service;

import ru.ilnur.loan.events.ApplicationStatus;

public record ScoringDecision(
        ApplicationStatus status,
        String reason
) {
}
