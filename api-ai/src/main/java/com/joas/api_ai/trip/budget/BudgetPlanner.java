package com.joas.api_ai.trip.budget;

import com.joas.api_ai.trip.flight.TripFlight;
import com.joas.api_ai.trip.model.TripDetails;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.stream.Stream;

@Service
public class BudgetPlanner {

    private static final String PROMPT = """
            Você estima preços de viagem em dólares.

            - Dê valores médios e realistas para o destino e a época.
            - Dê só os preços unitários pedidos. Não multiplique nem some nada.
            """;

    private final ChatClient chatClient;
    private final CurrencyConverter converter;

    public BudgetPlanner(ChatClient.Builder chatClientBuilder, CurrencyConverter converter) {
        this.chatClient = chatClientBuilder.build();
        this.converter = converter;
    }

    public Budget plan(TripDetails trip, TripFlight flight) {
        converter.fromDollars(BigDecimal.ONE, trip.currency()); // moeda desconhecida falha antes de gastar a chamada

        CostEstimate estimate = chatClient.prompt()
                .system(PROMPT)
                .user("Destino: %s\nMês: %s".formatted(trip.destination(), trip.startDate().getMonth()))
                .call()
                .entity(CostEstimate.class, spec -> spec.useProviderStructuredOutput().validateSchema());

        if (estimate == null) {
            throw new IllegalStateException("O modelo não devolveu a estimativa");
        }
        return calculate(trip, flight, estimate);
    }

    Budget calculate(TripDetails trip, TripFlight flight, CostEstimate estimate) {
        int rooms = Math.ceilDiv(trip.travelers(), 2);
        int personDays = trip.travelers() * trip.dates().size();

        BigDecimal flightCost = flight == null ? null : converter.fromDollars(flight.totalPrice(), trip.currency());
        BigDecimal lodging = cost(estimate.roomPerNight(), rooms * trip.nights(), trip);
        BigDecimal food = cost(estimate.foodPerDay(), personDays, trip);
        BigDecimal activities = cost(estimate.activitiesPerDay(), personDays, trip);

        BigDecimal total = Stream.of(flightCost, lodging, food, activities)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = trip.budget() == null ? null : trip.budget().subtract(total);

        return new Budget(trip.currency(), flightCost, lodging, food, activities, total, remaining, estimate.tip());
    }

    private BigDecimal cost(BigDecimal unitPrice, int quantity, TripDetails trip) {
        return converter.fromDollars(unitPrice.multiply(BigDecimal.valueOf(quantity)), trip.currency());
    }
}
