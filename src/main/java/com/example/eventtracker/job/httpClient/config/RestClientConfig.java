package com.example.eventtracker.job.httpClient.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient scoreRestClient(
            RestClient.Builder builder,
            @Value("${app.external.base-url}") String baseUrl,
            @Value("${app.external.connect-timeout:2s}") Duration connectTimeout,
            @Value("${app.external.read-timeout:3s}") Duration readTimeout
    ) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) connectTimeout.toMillis());
        factory.setReadTimeout((int) readTimeout.toMillis());

        return builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }
}