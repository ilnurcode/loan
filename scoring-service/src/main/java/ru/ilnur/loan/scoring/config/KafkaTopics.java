package ru.ilnur.loan.scoring.config;

public final class KafkaTopics {

    public static final String APPLICATION_CREATED = "loan.application.created";
    public static final String APPLICATION_SCORED = "loan.application.scored";

    private KafkaTopics() {
    }
}
