package com.example.eventtracker.facade.mapper;

import com.example.eventtracker.dto.EventStatusRequestDto;
import com.example.eventtracker.repository.model.LiveEvent;
import org.springframework.stereotype.Component;


@Component
public class EventMapper {

	public LiveEvent toModel(EventStatusRequestDto dto) {
		if (dto == null) return null;
		String id = dto.eventId() != null ? dto.eventId().trim() : null;
		return new LiveEvent(id, dto.status());
	}

	public EventStatusRequestDto toDto(LiveEvent model) {
		if (model == null) return null;
		return new EventStatusRequestDto(model.getEventId(), model.getStatus());
	}
}
