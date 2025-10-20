package com.example.eventtracker.job.httpClient.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.Map;


@Configuration
public class RetryConfig {

    @Bean
    public RetryTemplate ioRetryTemplate(
            @Value("${app.external.retry.max-attempts:3}") int maxAttempts,
            @Value("${app.external.retry.initial-backoff:200ms}") Duration initialBackoff,
            @Value("${app.external.retry.max-backoff:2s}") Duration maxBackoff,
            @Value("${app.external.retry.multiplier:2.0}") double multiplier
    ) {
        RetryTemplate template = new RetryTemplate();

        SimpleRetryPolicy policy = new SimpleRetryPolicy(
                maxAttempts,
                Map.of(
                        IOException.class, true,
                        SocketTimeoutException.class, true,
                        RestClientException.class, true
                ),
                true
        );

        ExponentialBackOffPolicy backoff = new ExponentialBackOffPolicy();
        backoff.setInitialInterval(initialBackoff.toMillis());
        backoff.setMultiplier(multiplier);
        backoff.setMaxInterval(maxBackoff.toMillis());

        template.setRetryPolicy(policy);
        template.setBackOffPolicy(backoff);
        return template;
    }
}