package com.joas.api_ai.trip.flight;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TripFlight(
        String airline,
        String flightNumber,
        String origin,
        String destination,
        LocalDate departureDate,
        LocalDate returnDate,
        BigDecimal pricePerPerson, // ida e volta
        BigDecimal totalPrice,
        String currency
) {
}
