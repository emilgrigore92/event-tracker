package com.example.eventtracker.repository.integration;
import com.example.eventtracker.repository.EventRepository;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.util.Status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InMemoryEventRepositoryIntegrationTest {

    @Autowired
    EventRepository repo;

    @Test
    void save_find_delete_roundtrip() {
        repo.save(new LiveEvent("E1", Status.LIVE));

        var found = repo.findById("E1");
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(Status.LIVE);

        var live = repo.findAllByStatus(Status.LIVE);
        assertThat(live).extracting(LiveEvent::getEventId).contains("E1");

        assertThat(repo.delete("E1")).isTrue();
        assertThat(repo.findById("E1")).isEmpty();
    }
}