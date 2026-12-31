package com.joas.api_ai.trip.model;

import com.joas.api_ai.trip.exception.TripException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public record TripDetails(
        String origin,
        String destination,
        LocalDate startDate,
        LocalDate endDate,
        int travelers,
        BigDecimal budget, // null quando não foi informado
        String currency,
        String interests
) {

    private static final int DEFAULT_DAYS = 5;
    private static final int MAX_DAYS = 10;
    private static final int MAX_TRAVELERS = 9;

    public static TripDetails from(ParsedTrip trip, LocalDate today) {
        if (trip.destination().isBlank()) {
            throw new TripException("Diga para onde você quer viajar.");
        }
        LocalDate start = startDate(trip.startDate(), today);
        int days = trip.days() <= 0 ? DEFAULT_DAYS : Math.min(trip.days(), MAX_DAYS);

        return new TripDetails(
                trip.origin().strip(),
                trip.destination().strip(),
                start,
                start.plusDays(days - 1),
                Math.clamp(trip.travelers(), 1, MAX_TRAVELERS),
                trip.budget().signum() > 0 ? trip.budget() : null,
                trip.currency().isBlank() ? "BRL" : trip.currency().strip().toUpperCase(),
                trip.interests().isBlank() ? "passeios em geral" : trip.interests().strip()
        );
    }

    public List<LocalDate> dates() {
        return startDate.datesUntil(endDate.plusDays(1)).toList();
    }

    public int nights() {
        return Math.max(1, dates().size() - 1);
    }

    private static LocalDate startDate(String text, LocalDate today) {
        try {
            LocalDate date = LocalDate.parse(text);
            if (!date.isBefore(today)) {
                return date;
            }
        } catch (DateTimeParseException e) {
            // vazio ou fora do formato: usa a data padrão
        }
        return today.plusMonths(1);
    }
}
