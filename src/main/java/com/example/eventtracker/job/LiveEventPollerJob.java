package com.example.eventtracker.job;

import com.example.eventtracker.kafka.KafkaPublisher;
import com.example.eventtracker.kafka.message.KafkaEventMessage;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.service.EventTrackerService;
import com.example.eventtracker.job.httpClient.ScoreApiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;


@Component
public class LiveEventPollerJob {
	private static final Logger log = LoggerFactory.getLogger(LiveEventPollerJob.class);

	private final EventTrackerService service;
	private final ScoreApiClient httpClient;
	private final ExecutorService executor;
    private final KafkaPublisher kafkaPublisher;


	public LiveEventPollerJob(EventTrackerService service,ScoreApiClient httpClient,
	ExecutorService executor, KafkaPublisher kafkaPublisher) {
		this.service = service;
		this.httpClient=httpClient;
		this.executor=executor;
        this.kafkaPublisher = kafkaPublisher;
	}

	@Scheduled(fixedDelayString = "${app.job.fixed-delay-ms:10000}", initialDelay = 2000)
	public void checkEvents() {
		Collection<LiveEvent> liveEvents = service.getAllLiveEvents();

		if (liveEvents.isEmpty()) {
			log.info("No LIVE events in repository.");
			return;
		}

		for (LiveEvent event : liveEvents) {
			String eventId = event.getEventId();

			 CompletableFuture.runAsync(() -> {
				try {
					var resp = httpClient.fetchScore(eventId);
					log.info("Polled eventId={} → currentScore={}", resp.eventId(), resp.currentScore());
                    var msg = new KafkaEventMessage(resp.eventId(), resp.currentScore());
                    kafkaPublisher.publish(msg);
				} catch (Exception ex) {
					log.warn("Poll failed for {}: {}", eventId, ex.toString());
				}
			}, executor);

		}

	}
}
