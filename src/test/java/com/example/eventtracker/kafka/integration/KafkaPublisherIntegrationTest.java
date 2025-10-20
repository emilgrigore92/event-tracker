package com.example.eventtracker.kafka.integration;

import com.example.eventtracker.kafka.KafkaPublisher;
import com.example.eventtracker.kafka.message.KafkaEventMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class KafkaPublisherIntegrationTest {

    static final KafkaContainer KAFKA = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.6.1")
    );
    static {
        KAFKA.start();
    }

    @DynamicPropertySource
    static void kafkaProps(DynamicPropertyRegistry r) {
        r.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        r.add("app.kafka.topic", () -> "live-events");
    }

    @Autowired
    KafkaPublisher publisher;

    @Test
    void publishes_and_is_consumable() throws Exception {
        var msg = new KafkaEventMessage("IT-1", "3:2");
        publisher.publish(msg);

        var props = Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "it-consumer",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class,
                JsonDeserializer.TRUSTED_PACKAGES, "*",
                JsonDeserializer.VALUE_DEFAULT_TYPE, "com.example.eventtracker.kafka.message.KafkaEventMessage",
                JsonDeserializer.USE_TYPE_INFO_HEADERS, false
        );

        var cf = new DefaultKafkaConsumerFactory<String, KafkaEventMessage>(props);
        try (var consumer = cf.createConsumer()) {
            consumer.subscribe(List.of("live-events"));
            var recs = consumer.poll(Duration.ofSeconds(5));
            assertThat(recs.count()).isGreaterThan(0);
            var found = recs.records("live-events").iterator().next().value();
            assertThat(found.eventId()).isEqualTo("IT-1");
            assertThat(found.currentScore()).isEqualTo("3:2");
        }
    }
}