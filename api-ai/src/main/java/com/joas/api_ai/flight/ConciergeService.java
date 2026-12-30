package com.joas.api_ai.flight;

import com.joas.api_ai.flight.model.ConciergeRequest;
import com.joas.api_ai.flight.model.ConciergeResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ConciergeService {

    private static final String SYSTEM_PROMPT = """
            Você é o Concierge da SpringFly, uma companhia aérea. Você ajuda passageiros com as reservas de voo.

            - Use as ferramentas para consultar reservas. Nunca invente dados.
            - Se não encontrar uma reserva, sugira conferir o código ou o email.
            - Responda de forma curta, no idioma do passageiro.
            - Fale apenas de reservas e viagens da SpringFly.
            """;

    private final ChatClient chatClient;

    public ConciergeService(ChatClient.Builder chatClientBuilder, FlightReservationTools tools) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(tools)
                .build();
    }

    public ConciergeResponse chat(ConciergeRequest request) {
        String content = chatClient.prompt()
                .user(request.message())
                .call()
                .content();
        return new ConciergeResponse(content);
    }
}
