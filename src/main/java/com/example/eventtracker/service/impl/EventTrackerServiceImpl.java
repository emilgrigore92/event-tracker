package com.example.eventtracker.service.impl;

import com.example.eventtracker.repository.EventRepository;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.service.EventTrackerService;
import com.example.eventtracker.util.Status;
import org.springframework.stereotype.Service;

import java.util.Collection;


@Service
public class EventTrackerServiceImpl implements EventTrackerService {

	private final EventRepository repo;

	public EventTrackerServiceImpl(EventRepository repo) {
		this.repo = repo;
	}

	public LiveEvent save(LiveEvent event) {
		return repo.save(event);
	}

	public Collection<LiveEvent> getAllLiveEvents() {
		return repo.findAllByStatus(Status.LIVE);
	}
}
