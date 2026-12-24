package com.joas.api_ai.memory;

public record MemoryChatRequest(
        String message,
        String sessionId
) {
}
