package com.example.eventtracker.facade;

import com.example.eventtracker.dto.EventStatusRequestDto;

import java.util.Collection;


public interface EventTrackerFacade {
	EventStatusRequestDto save(EventStatusRequestDto event);

	Collection<EventStatusRequestDto> getAllLiveEvents();
}
