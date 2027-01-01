package com.joas.api_ai.flight.mcp;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record CancelConfirmation(
        @JsonPropertyDescription("Marque para cancelar a reserva") Boolean confirm
) {
}
