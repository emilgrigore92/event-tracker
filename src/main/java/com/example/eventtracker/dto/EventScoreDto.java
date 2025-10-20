package com.example.eventtracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record EventScoreDto(@NotBlank String eventId,
							@NotNull String currentScore) {
}
