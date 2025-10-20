package com.example.eventtracker.controller;

import com.example.eventtracker.dto.EventStatusRequestDto;
import com.example.eventtracker.facade.EventTrackerFacade;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;


@RestController
@RequestMapping("/events")
public class EventController {

	private final EventTrackerFacade eventFacade;

	public EventController(EventTrackerFacade eventFacade) {
		this.eventFacade = eventFacade;
	}

	@PostMapping("/status")
	public ResponseEntity<EventStatusRequestDto> updateStatus(@Valid @RequestBody EventStatusRequestDto req) {
		EventStatusRequestDto result = eventFacade.save(req);
        return ResponseEntity.ok(result);

	}
}
