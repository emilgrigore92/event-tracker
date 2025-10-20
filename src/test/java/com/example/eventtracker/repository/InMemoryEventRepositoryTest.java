package com.example.eventtracker.repository;

import com.example.eventtracker.repository.implementation.InMemoryEventRepository;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.util.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryEventRepositoryTest {

    EventRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryEventRepository();
    }

    @Test
    void save_and_findById_returns_copy_not_same_reference() {
        var e = new LiveEvent("E1", Status.LIVE);

        var saved = repo.save(e);
        assertThat(saved).isNotSameAs(e);
        assertThat(saved.getEventId()).isEqualTo("E1");
        assertThat(saved.getStatus()).isEqualTo(Status.LIVE);

        Optional<LiveEvent> fetchedOpt = repo.findById("E1");
        assertThat(fetchedOpt).isPresent();
        var fetched = fetchedOpt.get();

        assertThat(fetched).isNotSameAs(saved);
        assertThat(fetched.getEventId()).isEqualTo("E1");
        assertThat(fetched.getStatus()).isEqualTo(Status.LIVE);
    }

    @Test
    void findAllByStatus_filters_and_returns_copies() {
        repo.save(new LiveEvent("A", Status.LIVE));
        repo.save(new LiveEvent("B", Status.NOT_LIVE));
        repo.save(new LiveEvent("C", Status.LIVE));

        Collection<LiveEvent> live = repo.findAllByStatus(Status.LIVE);
        assertThat(live).extracting(LiveEvent::getEventId).containsExactlyInAnyOrder("A", "C");

        var first = live.iterator().next();
        var again = repo.findById(first.getEventId()).orElseThrow();
        assertThat(first).isNotSameAs(again);
    }

    @Test
    void save_overwrites_existing_by_id() {
        repo.save(new LiveEvent("X", Status.NOT_LIVE));
        var saved = repo.save(new LiveEvent("X", Status.LIVE));

        assertThat(saved.getStatus()).isEqualTo(Status.LIVE);

        var fetched = repo.findById("X").orElseThrow();
        assertThat(fetched.getStatus()).isEqualTo(Status.LIVE);
    }

    @Test
    void modifying_returned_instance_does_not_mutate_store() {
        repo.save(new LiveEvent("M", Status.LIVE));

        var fetched1 = repo.findById("M").orElseThrow();
        fetched1.setStatus(Status.NOT_LIVE);

        var fetched2 = repo.findById("M").orElseThrow();
        assertThat(fetched2.getStatus()).isEqualTo(Status.LIVE);
    }

    @Test
    void delete_returns_true_when_present_false_when_absent() {
        repo.save(new LiveEvent("DEL", Status.NOT_LIVE));

        assertThat(repo.delete("DEL")).isTrue();
        assertThat(repo.findById("DEL")).isEmpty();
        assertThat(repo.delete("DEL")).isFalse();
    }
}