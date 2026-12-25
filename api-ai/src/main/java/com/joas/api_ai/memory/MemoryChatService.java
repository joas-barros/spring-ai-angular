package com.joas.api_ai.memory;

import com.joas.api_ai.chat.ChatMessage;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemoryChatService {

    private final ChatClient chatClient;

    private final MemoryChatRepository memoryChatRepository;

    private static final String USER_ID = "joas";
    private static final String DESCRIPTION_PROMPT =
            "Generate a chat description based on the message, limiting the description to 30 characters: ";

    public MemoryChatService(ChatClient.Builder chatClientBuilder, SessionService sessionService,
                             MemoryChatRepository memoryChatRepository) {
        this.memoryChatRepository = memoryChatRepository;

        this.chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(m -> m.eventFilter(EventFilter.lastN(20)))
                        .build())
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    public String generation(String message, String sessionId) {
        return this.chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    public NewChatResponse createNewChat(String message, String sessionId) {
        String description = generateDescription(message, sessionId);
        String chatId = memoryChatRepository.generateChatId(USER_ID, description);

        String response = this.generation(message, chatId);

        return new NewChatResponse(chatId, description, response);
    }

    private String generateDescription(String message, String sessionId) {
        return this.chatClient.prompt()
                .user(DESCRIPTION_PROMPT + message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    public List<Chat> getAllChatsForUser() {
        return memoryChatRepository.getAllChatsForUser(USER_ID);
    }

    public List<ChatMessage> getChatMessages(String chatId) {
        return memoryChatRepository.getChatMessages(chatId);
    }
}
