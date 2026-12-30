package com.joas.api_ai.flight.model;

import java.util.List;
import java.util.UUID;

public record ConciergeEvent(
        String type,
        UUID conversationId,
        String content,
        List<FlightReservation> toCancel
) {

    public static ConciergeEvent started(UUID conversationId) {
        return new ConciergeEvent("started", conversationId, null, null);
    }

    public static ConciergeEvent answer(String content) {
        return new ConciergeEvent("answer", null, content, null);
    }

    public static ConciergeEvent confirmation(List<FlightReservation> toCancel) {
        return new ConciergeEvent("confirmation", null, null, toCancel);
    }

    public static ConciergeEvent error(String message) {
        return new ConciergeEvent("error", null, message, null);
    }
}
