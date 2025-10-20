package com.example.eventtracker.kafka.message;

public record KafkaEventMessage(String eventId, String currentScore) {}