package ru.ilnur.loan.scoring.service;

import org.junit.jupiter.api.Test;
import ru.ilnur.loan.events.ApplicationCreatedEvent;
import ru.ilnur.loan.events.ApplicationStatus;
import ru.ilnur.loan.scoring.kafka.ScoringResultPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ScoringServiceTest {

    private final ScoringService scoringService = new ScoringService(mock(ScoringResultPublisher.class));

    @Test
    void rejectsApplicationForClientYoungerThanEighteen() {
        ScoringDecision decision = scoringService.evaluate(event(17, "50000", "100000"));

        assertThat(decision.status()).isEqualTo(ApplicationStatus.REJECTED);
    }

    @Test
    void sendsApplicationToManualReviewWhenRequestedAmountIsTooHigh() {
        ScoringDecision decision = scoringService.evaluate(event(30, "50000", "1300000"));

        assertThat(decision.status()).isEqualTo(ApplicationStatus.MANUAL_REVIEW);
    }

    @Test
    void approvesApplicationWhenClientPassesChecks() {
        ScoringDecision decision = scoringService.evaluate(event(30, "90000", "500000"));

        assertThat(decision.status()).isEqualTo(ApplicationStatus.APPROVED);
    }

    private ApplicationCreatedEvent event(int age, String monthlyIncome, String requestedAmount) {
        return new ApplicationCreatedEvent(
                UUID.randomUUID(),
                age,
                new BigDecimal(monthlyIncome),
                new BigDecimal(requestedAmount),
                24,
                Instant.now()
        );
    }
}
