package com.joas.api_ai.flight.model;

import java.util.UUID;

public record ConciergeResponse(
        UUID conversationId,
        String content
) {
}
