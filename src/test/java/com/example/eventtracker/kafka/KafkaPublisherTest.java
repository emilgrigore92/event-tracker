package com.example.eventtracker.kafka;
import com.example.eventtracker.kafka.message.KafkaEventMessage;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.retry.backoff.FixedBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class KafkaPublisherTest {

    KafkaTemplate<String, KafkaEventMessage> template;
    RetryTemplate retry;
    KafkaPublisher publisher;

    @BeforeEach
    void setup() {
        template = mock(KafkaTemplate.class);

        retry = new RetryTemplate();
        var policy = new SimpleRetryPolicy(3, Map.of(Exception.class, true), true);
        var backoff = new FixedBackOffPolicy();
        backoff.setBackOffPeriod(Duration.ofMillis(10).toMillis());
        retry.setRetryPolicy(policy);
        retry.setBackOffPolicy(backoff);

        publisher = new KafkaPublisher(template, retry, "live-events");
    }

    private static SendResult<String, KafkaEventMessage> sendResult(String topic, String key, KafkaEventMessage value,
                                                                    int partition, long offset) {
        var md = new RecordMetadata(new TopicPartition(topic, partition), 0L, offset,
                System.currentTimeMillis(), null, 0, 0);
        var pr = new ProducerRecord<>(topic, null, key, value);
        return new SendResult<>(pr, md);
    }

    @Test
    void publish_success() throws Exception {
        var msg = new KafkaEventMessage("E1", "0:0");
        when(template.send("live-events", "E1", msg))
                .thenReturn(CompletableFuture.completedFuture(
                        sendResult("live-events", "E1", msg, 0, 5)));

        publisher.publish(msg);

        verify(template, times(1)).send("live-events", "E1", msg);
    }

    @Test
    void publish_retries_then_succeeds() throws Exception {
        var msg = new KafkaEventMessage("E2", "1:0");
        when(template.send("live-events", "E2", msg))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("first")))
                .thenReturn(CompletableFuture.completedFuture(
                        sendResult("live-events", "E2", msg, 1, 10)));

        publisher.publish(msg);

        verify(template, times(2)).send("live-events", "E2", msg);
    }

    @Test
    void publish_exhausts_retries_then_throws() {
        var msg = new KafkaEventMessage("E3", "2:1");
        when(template.send("live-events", "E3", msg))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("boom1")))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("boom2")))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("boom3")));

        assertThatThrownBy(() -> publisher.publish(msg))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Could not publish message to kafka");

        verify(template, times(3)).send("live-events", "E3", msg);
    }
}