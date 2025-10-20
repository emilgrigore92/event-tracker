package com.example.eventtracker.dto;

import com.example.eventtracker.util.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record EventStatusRequestDto(
		@NotBlank String eventId,
		@NotNull Status status
) {

}
