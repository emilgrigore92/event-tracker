package com.example.eventtracker.repository.model;

import com.example.eventtracker.util.Status;



public class LiveEvent {
	private String eventId;
	private Status status;

	public LiveEvent(String eventId, Status status) {
		this.eventId = eventId;
		this.status = status;
	}

	public String getEventId() {
		return eventId;
	}

	public void setEventId(String eventId) {
		this.eventId = eventId;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}
}
