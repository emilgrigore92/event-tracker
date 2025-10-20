package com.example.eventtracker.facade.impl;

import com.example.eventtracker.dto.EventStatusRequestDto;
import com.example.eventtracker.facade.EventTrackerFacade;
import com.example.eventtracker.facade.mapper.EventMapper;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.service.EventTrackerService;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class EventTrackerFacadeImpl implements EventTrackerFacade {
	private final EventTrackerService service;
	private final EventMapper mapper;

	public EventTrackerFacadeImpl(EventTrackerService service, EventMapper mapper) {
		this.service = service;
		this.mapper = mapper;
	}

	@Override
	public EventStatusRequestDto save(EventStatusRequestDto event) {
		LiveEvent model = mapper.toModel(event);
		return mapper.toDto(service.save(model));
	}

	@Override
	public Collection<EventStatusRequestDto> getAllLiveEvents() {
		return service.getAllLiveEvents().stream()
					  .map(mapper::toDto)
					  .toList();
	}
}
