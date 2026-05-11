package ru.ilnur.loan.scoring.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.ilnur.loan.events.ApplicationCreatedEvent;
import ru.ilnur.loan.scoring.config.KafkaTopics;
import ru.ilnur.loan.scoring.service.ScoringService;

@Component
public class ApplicationCreatedConsumer {

    private final ScoringService scoringService;

    public ApplicationCreatedConsumer(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @KafkaListener(topics = KafkaTopics.APPLICATION_CREATED, groupId = "scoring-service")
    public void consume(ApplicationCreatedEvent event) {
        scoringService.score(event);
    }
}
