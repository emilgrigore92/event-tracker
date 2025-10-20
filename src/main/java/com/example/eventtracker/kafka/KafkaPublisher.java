package com.example.eventtracker.kafka;

import com.example.eventtracker.kafka.message.KafkaEventMessage;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class KafkaPublisher {
    private static final Logger log = LoggerFactory.getLogger(KafkaPublisher.class);

    private final KafkaTemplate<String, KafkaEventMessage> template;
    private final RetryTemplate kafkaRetryTemplate;
    private final String topic;

    public KafkaPublisher(
            KafkaTemplate<String, KafkaEventMessage> template,
            RetryTemplate kafkaRetryTemplate,
            @Value("${app.kafka.topic:live-events}") String topic
    ) {
        this.template = template;
        this.kafkaRetryTemplate = kafkaRetryTemplate;
        this.topic = topic;
    }

    public void publish(KafkaEventMessage msg) throws Exception {
        kafkaRetryTemplate.execute(ctx -> {
            int attempt = ctx.getRetryCount() + 1;
            try {
                SendResult<String, KafkaEventMessage> result = template
                        .send(topic, msg.eventId(), msg)
                        .get(5, TimeUnit.SECONDS);

                RecordMetadata meta = result.getRecordMetadata();
                log.info("[KAFKA] success eventId={} attempt={} partition={} offset={}",
                        msg.eventId(), attempt, meta.partition(), meta.offset());
                return null;
            } catch (Exception ex) {
                log.warn("[KAFKA] failure eventId={} attempt={} error={}",
                        msg.eventId(), attempt, ex.toString());
                throw ex;
            }
        }, ctx -> {
            var last = ctx.getLastThrowable();
            log.error("[KAFKA] giving up eventId={} attempts={} lastError={}",
                    msg.eventId(), ctx.getRetryCount(), last != null ? last.toString() : "n/a");
            throw new Exception("Could not publish message to kafka");
        });
    }
}