package com.example.eventtracker.job;

import com.example.eventtracker.dto.EventScoreDto;
import com.example.eventtracker.job.httpClient.ScoreApiClient;
import com.example.eventtracker.kafka.KafkaPublisher;
import com.example.eventtracker.kafka.message.KafkaEventMessage;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.service.EventTrackerService;
import com.example.eventtracker.util.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class LiveEventPollerJobTest {

    EventTrackerService service = mock(EventTrackerService.class);
    ScoreApiClient http = mock(ScoreApiClient.class);
    KafkaPublisher publisher = mock(KafkaPublisher.class);
    ExecutorService executor;

    LiveEventPollerJob job;

    @BeforeEach
    void setUp() {
        executor = Executors.newFixedThreadPool(4);
        job = new LiveEventPollerJob(service, http, executor, publisher);
    }

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    @Test
    void no_live_events_does_nothing() {
        when(service.getAllLiveEvents()).thenReturn(List.of());

        job.checkEvents();

        verifyNoInteractions(http, publisher);
    }

    @Test
    void processes_each_live_event_and_publishes() throws Exception {
        var e1 = new LiveEvent("E1", Status.LIVE);
        var e2 = new LiveEvent("E2", Status.LIVE);
        when(service.getAllLiveEvents()).thenReturn(List.of(e1, e2));
        when(http.fetchScore("E1")).thenReturn(new EventScoreDto("E1", "0:0"));
        when(http.fetchScore("E2")).thenReturn(new EventScoreDto("E2", "1:0"));

        job.checkEvents();

        verify(http, timeout(1000)).fetchScore("E1");
        verify(http, timeout(1000)).fetchScore("E2");

        ArgumentMatcher<KafkaEventMessage> msgE1 = m -> m.eventId().equals("E1") && m.currentScore().equals("0:0");
        ArgumentMatcher<KafkaEventMessage> msgE2 = m -> m.eventId().equals("E2") && m.currentScore().equals("1:0");

        verify(publisher, timeout(1000)).publish(argThat(msgE1));
        verify(publisher, timeout(1000)).publish(argThat(msgE2));
        verifyNoMoreInteractions(publisher);
    }

    @Test
    void http_failure_skips_publish_for_that_event() {
        var e1 = new LiveEvent("E1", Status.LIVE);
        when(service.getAllLiveEvents()).thenReturn(List.of(e1));
        when(http.fetchScore("E1")).thenThrow(new RuntimeException("boom"));

        job.checkEvents();

        verify(http, timeout(1000)).fetchScore("E1");
        verifyNoInteractions(publisher);
    }
}