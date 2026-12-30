package com.joas.api_ai.flight.model;

import jakarta.validation.constraints.NotBlank;

public record ConciergeRequest(
        @NotBlank String message
) {
}
