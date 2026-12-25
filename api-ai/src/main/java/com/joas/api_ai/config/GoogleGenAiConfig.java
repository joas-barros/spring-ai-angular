package com.joas.api_ai.config;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Replaces the auto-configured Google GenAI client so requests have a timeout.
 * Without one, a call stuck on a dead HTTP/2 connection waits forever.
 */
@Configuration
public class GoogleGenAiConfig {

    @Bean
    Client googleGenAiClient(@Value("${spring.ai.google.genai.api-key}") String apiKey,
                             @Value("${app.ai.timeout-ms:60000}") int timeoutMs) {
        return Client.builder()
                .apiKey(apiKey)
                .httpOptions(HttpOptions.builder()
                        .apiVersion("v1beta")
                        .timeout(timeoutMs)
                        .build())
                .build();
    }
}
