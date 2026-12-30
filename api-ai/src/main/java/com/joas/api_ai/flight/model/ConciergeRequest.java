package com.joas.api_ai.flight.model;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record ConciergeRequest(
        @NotBlank String message,
        UUID conversationId,
        String reservationId
) {
}
