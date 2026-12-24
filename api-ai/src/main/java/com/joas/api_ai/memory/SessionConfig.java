package com.joas.api_ai.memory;

import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class SessionConfig {

    // Keeps sessions in memory (lost on restart). Swap for the
    // spring-ai-starter-model-session-jdbc starter to persist them in a database.
    @Bean
    SessionRepository sessionRepository() {
        return InMemorySessionRepository.builder().build();
    }
}
