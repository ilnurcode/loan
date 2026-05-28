package ru.ilnur.loan.application.kafka.loan;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.ilnur.loan.application.config.kafka.KafkaTopics;
import ru.ilnur.loan.application.service.loan.LoanApplicationService;
import ru.ilnur.loan.events.ApplicationScoredEvent;

@Component
public class ScoringResultConsumer {

    private final LoanApplicationService loanApplicationService;

    public ScoringResultConsumer(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @KafkaListener(topics = KafkaTopics.APPLICATION_SCORED, groupId = "application-service")
    public void consume(ApplicationScoredEvent event) {
        loanApplicationService.applyScoringResult(event);
    }
}