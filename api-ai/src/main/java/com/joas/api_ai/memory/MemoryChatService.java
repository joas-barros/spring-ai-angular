package com.joas.api_ai.memory;

import com.joas.api_ai.chat.ChatMessage;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MemoryChatService {

    private final ChatClient chatClient;

    // No session advisors: descriptions must not be stored in (or read from) any chat's memory
    private final ChatClient descriptionClient;

    private final MemoryChatRepository memoryChatRepository;

    private static final String USER_ID = "joas";
    private static final String DESCRIPTION_PROMPT =
            "Generate a chat description based on the message, limiting the description to 30 characters: ";

    private final SessionService sessionService;

    public MemoryChatService(ChatClient.Builder chatClientBuilder, SessionService sessionService,
                             MemoryChatRepository memoryChatRepository) {
        this.memoryChatRepository = memoryChatRepository;
        this.sessionService = sessionService;

        // clone() before defaultAdvisors(...), which mutates the builder
        this.descriptionClient = chatClientBuilder.clone().build();

        this.chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(m -> m.eventFilter(EventFilter.lastN(20)))
                        .build())
//                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    public String generation(String message, String sessionId) {
        return this.chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    public NewChatResponse createNewChat(String message) {
        String description = generateDescription(message);
        String chatId = memoryChatRepository.generateChatId(USER_ID, description);

        String response = this.generation(message, chatId);

        return new NewChatResponse(chatId, description, response);
    }

    private String generateDescription(String message) {
        return this.descriptionClient.prompt()
                .user(DESCRIPTION_PROMPT + message)
                .call()
                .content();
    }

    public List<Chat> getAllChatsForUser() {
        return memoryChatRepository.getAllChatsForUser(USER_ID);
    }

    public List<ChatMessage> getChatMessages(String chatId) {
        return memoryChatRepository.getChatMessages(chatId);
    }

    @Transactional
    public boolean deleteChat(String chatId) {
        UUID conversationId;
        try {
            conversationId = UUID.fromString(chatId);
        } catch (IllegalArgumentException e) {
            return false; // not a valid chat id, so no such chat
        }

        this.sessionService.delete(chatId);
        return memoryChatRepository.deleteChat(conversationId) > 0;
    }
}
