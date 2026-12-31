package com.joas.api_ai.trip.itinerary;

import com.joas.api_ai.trip.model.TripDetails;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class ItineraryWriter {

    private static final String PROMPT = """
            Você monta roteiros de viagem, em português.

            - Escreva as atividades de cada dia em até 2 frases curtas.
            - Combine com a previsão do dia: com chuva, prefira lugares cobertos.
            - Nos dias sem previsão, use o clima típico da época. Nunca invente temperaturas.
            - Leve em conta os interesses do viajante e não repita lugares.
            """;

    private final ChatClient chatClient;
    private final WeatherClient weatherClient;

    public ItineraryWriter(ChatClient.Builder chatClientBuilder, WeatherClient weatherClient) {
        this.chatClient = chatClientBuilder.build();
        this.weatherClient = weatherClient;
    }

    public Itinerary write(TripDetails trip) {
        Map<LocalDate, DailyForecast> forecasts = weatherClient
                .forecast(trip.destination(), trip.startDate(), trip.endDate()).stream()
                .collect(Collectors.toMap(DailyForecast::date, Function.identity()));

        String days = trip.dates().stream()
                .map(date -> "%s: %s".formatted(date, describe(forecasts.get(date))))
                .collect(Collectors.joining("\n"));

        ItineraryDraft draft = chatClient.prompt()
                .system(PROMPT)
                .user("Destino: %s\nInteresses: %s\nDias:\n%s"
                        .formatted(trip.destination(), trip.interests(), days))
                .call()
                .entity(ItineraryDraft.class, spec -> spec.useProviderStructuredOutput().validateSchema());

        return merge(trip.dates(), forecasts, draft);
    }

    private String describe(DailyForecast forecast) {
        return forecast == null
                ? "sem previsão"
                : "%s, de %d a %d °C".formatted(forecast.condition(), forecast.minC(), forecast.maxC());
    }

    private Itinerary merge(List<LocalDate> dates, Map<LocalDate, DailyForecast> forecasts, ItineraryDraft draft) {
        if (draft == null || draft.activities().size() != dates.size()) {
            throw new IllegalStateException("O roteiro não tem uma entrada por dia");
        }
        List<DayPlan> days = IntStream.range(0, dates.size())
                .mapToObj(i -> new DayPlan(dates.get(i), forecasts.get(dates.get(i)), draft.activities().get(i)))
                .toList();
        return new Itinerary(draft.climate(), days);
    }
}
