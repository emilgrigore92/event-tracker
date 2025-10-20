package com.example.eventtracker.repository;

import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.util.Status;

import java.util.Collection;
import java.util.Optional;


public interface EventRepository {
	Optional<LiveEvent> findById(String eventId);
	Collection<LiveEvent> findAllByStatus(Status status);
	LiveEvent save(LiveEvent event);
	boolean delete(String eventId);
}
