package ru.ilnur.loan.application.kafka.loan;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.ilnur.loan.application.config.kafka.KafkaTopics;
import ru.ilnur.loan.events.ApplicationCreatedEvent;

@Component
public class LoanApplicationPublisher {

    private final KafkaTemplate<String, ApplicationCreatedEvent> kafkaTemplate;

    public LoanApplicationPublisher(KafkaTemplate<String, ApplicationCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(ApplicationCreatedEvent event) {
        kafkaTemplate.send(KafkaTopics.APPLICATION_CREATED, event.applicationId().toString(), event);
    }
}