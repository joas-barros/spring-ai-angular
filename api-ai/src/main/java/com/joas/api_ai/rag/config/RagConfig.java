package com.joas.api_ai.rag.config;

import com.google.genai.Client;
import org.springframework.ai.google.genai.embedding.GoogleGenAiEmbeddingConnectionDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RagConfig {

    @Bean
    GoogleGenAiEmbeddingConnectionDetails embeddingConnectionDetails(
            Client googleGenAiClient,
            @Value("${spring.ai.google.genai.api-key}") String apiKey) {
        return GoogleGenAiEmbeddingConnectionDetails.builder()
                .apiKey(apiKey)
                .genAiClient(googleGenAiClient)
                .build();
    }
}
