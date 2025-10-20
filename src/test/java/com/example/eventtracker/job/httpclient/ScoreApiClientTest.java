package com.example.eventtracker.job.httpclient;

import com.example.eventtracker.dto.EventScoreDto;
import com.example.eventtracker.job.httpClient.ScoreApiClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoreApiClientTest {

    MockWebServer server;
    ScoreApiClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();

        RestClient rest = RestClient.builder()
                .baseUrl(server.url("/").toString())
                .build();

        RetryTemplate retry = new RetryTemplate();
        retry.setRetryPolicy(new SimpleRetryPolicy(
                3,
                Map.of(
                        IOException.class, true,
                        SocketTimeoutException.class, true,
                        RestClientException.class, true,
                        RuntimeException.class, true
                ),
                true
        ));
        ExponentialBackOffPolicy backoff = new ExponentialBackOffPolicy();
        backoff.setInitialInterval(Duration.ofMillis(50).toMillis());
        backoff.setMultiplier(2.0);
        backoff.setMaxInterval(Duration.ofMillis(200).toMillis());
        retry.setBackOffPolicy(backoff);

        client = new ScoreApiClient(rest, retry);
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void fetchScore_success_first_try() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"eventId\":\"E1\",\"currentScore\":\"0:0\"}"));

        EventScoreDto dto = client.fetchScore("E1");

        assertThat(dto).isNotNull();
        assertThat(dto.eventId()).isEqualTo("E1");
        assertThat(dto.currentScore()).isEqualTo("0:0");
        assertThat(server.getRequestCount()).isEqualTo(1);
    }

    @Test
    void fetchScore_retries_then_succeeds() {
        server.enqueue(new MockResponse().setResponseCode(500));
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"eventId\":\"E2\",\"currentScore\":\"1:0\"}"));

        EventScoreDto dto = client.fetchScore("E2");

        assertThat(dto).isNotNull();
        assertThat(dto.eventId()).isEqualTo("E2");
        assertThat(dto.currentScore()).isEqualTo("1:0");
        assertThat(server.getRequestCount()).isEqualTo(2);
    }

    @Test
    void fetchScore_exhausts_retries_then_throws() {
        server.enqueue(new MockResponse().setResponseCode(500));
        server.enqueue(new MockResponse().setResponseCode(502));
        server.enqueue(new MockResponse().setResponseCode(503));

        Exception ex = assertThrows(Exception.class, () -> client.fetchScore("E3"));
        assertThat(ex.getMessage()).contains("Http call failed");
        assertThat(server.getRequestCount()).isEqualTo(3);
    }
}