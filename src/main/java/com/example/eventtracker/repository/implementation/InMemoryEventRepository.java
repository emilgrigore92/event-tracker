package com.example.eventtracker.repository.implementation;

import com.example.eventtracker.repository.EventRepository;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.util.Status;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


@Repository
public class InMemoryEventRepository implements EventRepository {

	private final ConcurrentHashMap<String, LiveEvent> store = new ConcurrentHashMap<>();

	private static LiveEvent copyOf(LiveEvent event) {
		if (event == null) return null;
		return new LiveEvent(event.getEventId(), event.getStatus());
	}

	@Override
	public Optional<LiveEvent> findById(String eventId) {
		return Optional.ofNullable(copyOf(store.get(eventId)));
	}

	@Override
	public Collection<LiveEvent> findAllByStatus(Status status) {
		return store.values().stream()
					.filter(e -> e.getStatus() == status)
					.map(InMemoryEventRepository::copyOf)
					.toList();
	}

	@Override
	public LiveEvent save(LiveEvent event) {
		LiveEvent stored = copyOf(event);
		store.put(event.getEventId(), stored);
		return copyOf(stored);
	}

	@Override
	public boolean delete(String eventId) {
		return store.remove(eventId) != null;
	}
}
