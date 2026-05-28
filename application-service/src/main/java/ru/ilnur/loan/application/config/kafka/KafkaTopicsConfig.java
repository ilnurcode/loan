package ru.ilnur.loan.application.config.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic applicationCreatedTopic() {
        return TopicBuilder.name(KafkaTopics.APPLICATION_CREATED)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic applicationScoredTopic() {
        return TopicBuilder.name(KafkaTopics.APPLICATION_SCORED)
                .partitions(1)
                .replicas(1)
                .build();
    }
}