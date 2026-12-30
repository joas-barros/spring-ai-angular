package com.joas.api_ai.flight.model;

import java.util.List;
import java.util.UUID;

public record ConciergeResponse(
        UUID conversationId,
        String content,
        boolean awaitingConfirmation,
        List<FlightReservation> toCancel
) {
}
