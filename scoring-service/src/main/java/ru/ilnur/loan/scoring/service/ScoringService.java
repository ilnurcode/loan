package ru.ilnur.loan.scoring.service;

import org.springframework.stereotype.Service;
import ru.ilnur.loan.events.ApplicationCreatedEvent;
import ru.ilnur.loan.events.ApplicationScoredEvent;
import ru.ilnur.loan.events.ApplicationStatus;
import ru.ilnur.loan.scoring.kafka.ScoringResultPublisher;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class ScoringService {

    private static final BigDecimal MIN_MONTHLY_INCOME = new BigDecimal("30000");
    private static final BigDecimal MAX_INCOME_MULTIPLIER = new BigDecimal("24");

    private final ScoringResultPublisher publisher;

    public ScoringService(ScoringResultPublisher publisher) {
        this.publisher = publisher;
    }

    public void score(ApplicationCreatedEvent event) {
        ScoringDecision decision = evaluate(event);
        ApplicationScoredEvent scoredEvent = new ApplicationScoredEvent(
                event.applicationId(),
                decision.status(),
                decision.reason(),
                Instant.now()
        );
        publisher.publish(scoredEvent);
    }

    public ScoringDecision evaluate(ApplicationCreatedEvent event) {
        if (event.age() < 18) {
            return new ScoringDecision(ApplicationStatus.REJECTED, "Client is younger than 18");
        }
        if (event.monthlyIncome().compareTo(MIN_MONTHLY_INCOME) < 0) {
            return new ScoringDecision(ApplicationStatus.REJECTED, "Monthly income is too low");
        }
        BigDecimal maxAutomaticAmount = event.monthlyIncome().multiply(MAX_INCOME_MULTIPLIER);
        if (event.requestedAmount().compareTo(maxAutomaticAmount) > 0) {
            return new ScoringDecision(ApplicationStatus.MANUAL_REVIEW, "Requested amount requires manual review");
        }
        return new ScoringDecision(ApplicationStatus.APPROVED, "Approved by automatic scoring");
    }
}
