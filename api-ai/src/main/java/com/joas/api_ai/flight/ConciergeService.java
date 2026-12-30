package com.joas.api_ai.flight;

import com.joas.api_ai.flight.model.ConciergeRequest;
import com.joas.api_ai.flight.model.ConciergeResponse;
import com.joas.api_ai.flight.model.FlightReservation;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class ConciergeService {

    private static final String SYSTEM_PROMPT = """
            Você é o Concierge da SpringFly, uma companhia aérea. Você ajuda passageiros com as reservas de voo.

            - Use as ferramentas para consultar reservas. Nunca invente dados.
            - Os dados mudam durante a conversa. Consulte de novo antes de afirmar o status de uma reserva.
            - Se não encontrar uma reserva, sugira conferir o código ou o email.
            - Responda de forma curta, no idioma do passageiro.
            - Fale apenas de reservas e viagens da SpringFly.

            Hoje é {today}.
            Reserva aberta na tela do passageiro: {selectedReservation}
            """;

    private final ChatClient chatClient;
    private final FlightReservationService reservationService;

    public ConciergeService(ChatClient.Builder chatClientBuilder, FlightReservationTools tools,
                            FlightReservationService reservationService, SessionService sessionService) {
        this.reservationService = reservationService;

        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(tools)
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(m -> m.eventFilter(EventFilter.lastN(20)))
                        .build())
                .build();
    }

    public ConciergeResponse chat(ConciergeRequest request) {
        UUID conversationId = conversationIdOf(request);
        String content = prompt(conversationId, request.reservationId())
                .user(request.message())
                .call()
                .content();
        return new ConciergeResponse(conversationId, content);
    }

    private UUID conversationIdOf(ConciergeRequest request) {
        return request.conversationId() != null ? request.conversationId() : UUID.randomUUID();
    }

    private ChatClient.ChatClientRequestSpec prompt(UUID conversationId, String reservationId) {
        return chatClient.prompt()
                .system(s -> s
                        .param("today", LocalDate.now())
                        .param("selectedReservation", selectedReservation(reservationId)))
                .advisors(SessionAdvisors.session(conversationId.toString()));
    }

    private String selectedReservation(String reservationId) {
        if (reservationId == null) {
            return "nenhuma";
        }
        return reservationService.findById(reservationId)
                .map(FlightReservation::reservationId)
                .orElse("nenhuma");
    }
}
