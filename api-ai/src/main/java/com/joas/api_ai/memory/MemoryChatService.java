package com.joas.api_ai.memory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

@Service
public class MemoryChatService {

    private final ChatClient chatClient;

    public MemoryChatService(ChatClient.Builder chatClientBuilder, SessionService sessionService) {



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
}
