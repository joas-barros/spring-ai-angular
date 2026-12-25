package com.joas.api_ai.memory;

import com.joas.api_ai.chat.ChatMessage;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat-memory")
public class MemoryChatController {

    private static final String DEFAULT_SESSION_ID = "default";

    private final MemoryChatService memoryChatService;

    public MemoryChatController(MemoryChatService memoryChatService) {
        this.memoryChatService = memoryChatService;
    }

    @PostMapping("/{chatId}")
    ChatMessage simpleChat(@PathVariable String chatId, @RequestBody MemoryChatRequest request) {
        String response = memoryChatService.generation(request.message(), chatId);
        return new ChatMessage(response, true);
    }

    @PostMapping("/start")
    NewChatResponse startNewChat(@RequestBody ChatMessage chatMessage) {
        return this.memoryChatService.createNewChat(chatMessage.message(), DEFAULT_SESSION_ID);
    }

    @GetMapping
    List<Chat> getAllChatsForUser() {
        return this.memoryChatService.getAllChatsForUser();
    }

    @GetMapping("/{chatId}")
    List<ChatMessage> getChatMessages(@PathVariable String chatId) {
        return this.memoryChatService.getChatMessages(chatId);
    }
}
