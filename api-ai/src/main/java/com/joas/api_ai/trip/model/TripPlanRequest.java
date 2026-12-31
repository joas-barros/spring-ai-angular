package com.joas.api_ai.trip.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TripPlanRequest(
        @NotBlank @Size(max = 500) String message
) {
}
