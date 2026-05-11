package ru.ilnur.loan.scoring.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.ilnur.loan.events.ApplicationScoredEvent;
import ru.ilnur.loan.scoring.config.KafkaTopics;

@Component
public class ScoringResultPublisher {

    private final KafkaTemplate<String, ApplicationScoredEvent> kafkaTemplate;

    public ScoringResultPublisher(KafkaTemplate<String, ApplicationScoredEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(ApplicationScoredEvent event) {
        kafkaTemplate.send(KafkaTopics.APPLICATION_SCORED, event.applicationId().toString(), event);
    }
}
