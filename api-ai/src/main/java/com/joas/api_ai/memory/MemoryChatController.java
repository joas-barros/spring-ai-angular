package com.joas.api_ai.memory;

import com.joas.api_ai.chat.ChatMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat-memory")
public class MemoryChatController {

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
        return this.memoryChatService.createNewChat(chatMessage.message());
    }

    @GetMapping
    List<Chat> getAllChatsForUser() {
        return this.memoryChatService.getAllChatsForUser();
    }

    @GetMapping("/{chatId}")
    List<ChatMessage> getChatMessages(@PathVariable String chatId) {
        return this.memoryChatService.getChatMessages(chatId);
    }

    @DeleteMapping("/{chatId}")
    ResponseEntity<Void> deleteChat(@PathVariable String chatId) {
        return memoryChatService.deleteChat(chatId)
                ? ResponseEntity.noContent().build()   // 204
                : ResponseEntity.notFound().build();   // 404
    }
}
