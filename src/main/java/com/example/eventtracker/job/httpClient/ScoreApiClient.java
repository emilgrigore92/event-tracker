package com.example.eventtracker.job.httpClient;

import com.example.eventtracker.dto.EventScoreDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;


@Component
public class ScoreApiClient {
    private static final Logger log = LoggerFactory.getLogger(ScoreApiClient.class);

    private final RestClient rest;
    private final RetryTemplate retry;

    public ScoreApiClient(RestClient scoreRestClient, RetryTemplate ioRetryTemplate) {
        this.rest = scoreRestClient;
        this.retry = ioRetryTemplate;
    }

    public EventScoreDto fetchScore(String eventId) {
        return retry.execute(ctx -> {
            int attempt = ctx.getRetryCount() + 1;
            try {
                var body = rest.get()
                        .uri("/score/{eventId}", eventId)
                        .retrieve()
                        .body(EventScoreDto.class);

                log.info("[HTTP] success eventId={} attempt={} score={}",
                        eventId, attempt, body != null ? body.currentScore() : "null");
                return body;
            } catch (Exception ex) {
                log.warn("[HTTP] failure eventId={} attempt={} error={}",
                        eventId, attempt, ex.toString());
                throw ex;
            }
        }, ctx -> {
            log.error("[HTTP] giving up eventId={} attempts={} lastError={}",
                    eventId, ctx.getRetryCount(), ctx.getLastThrowable() != null ? ctx.getLastThrowable().toString() : "n/a");
            throw new Exception("Http call failed");
        });
    }
}