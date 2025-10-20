package com.example.eventtracker.kafka.config;

import org.apache.kafka.common.errors.RetriableException;
import org.apache.kafka.common.errors.TimeoutException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

import java.net.ConnectException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Configuration
public class KafkaRetryConfig {

    @Bean(name = "kafkaRetryTemplate")
    public RetryTemplate kafkaRetryTemplate(
            @Value("${app.kafka.retry.max-attempts:5}") int maxAttempts,
            @Value("${app.kafka.retry.initial-backoff:200ms}") Duration initialBackoff,
            @Value("${app.kafka.retry.multiplier:2.0}") double multiplier,
            @Value("${app.kafka.retry.max-backoff:5s}") Duration maxBackoff
    ) {
        var policy = new SimpleRetryPolicy(
                maxAttempts,
                Map.of(
                        RetriableException.class, true,
                        TimeoutException.class, true,
                        ConnectException.class, true,
                        ExecutionException.class, true
                ),
                true
        );

        var backoff = new ExponentialBackOffPolicy();
        backoff.setInitialInterval(initialBackoff.toMillis());
        backoff.setMultiplier(multiplier);
        backoff.setMaxInterval(maxBackoff.toMillis());

        var template = new RetryTemplate();
        template.setRetryPolicy(policy);
        template.setBackOffPolicy(backoff);
        return template;
    }
}