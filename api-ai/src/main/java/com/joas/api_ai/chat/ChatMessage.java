package com.joas.api_ai.chat;

public record ChatMessage(
        String message,
        Boolean isBot
) {
}
