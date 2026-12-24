package com.joas.api_ai.memory;

import com.joas.api_ai.chat.ChatMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat-memory")
public class MemoryChatController {

    private static final String DEFAULT_SESSION_ID = "default";

    private final MemoryChatService memoryChatService;

    public MemoryChatController(MemoryChatService memoryChatService) {
        this.memoryChatService = memoryChatService;
    }

    @PostMapping
    ChatMessage simpleChat(@RequestBody MemoryChatRequest request) {
        String sessionId = (request.sessionId() == null || request.sessionId().isBlank())
                ? DEFAULT_SESSION_ID
                : request.sessionId();
        String response = memoryChatService.generation(request.message(), sessionId);
        return new ChatMessage(response, true);
    }
}
