package com.example.eventtracker.service;

import com.example.eventtracker.repository.model.LiveEvent;

import java.util.Collection;


public interface EventTrackerService {

	 LiveEvent save(LiveEvent event);

	 Collection<LiveEvent> getAllLiveEvents();
}
