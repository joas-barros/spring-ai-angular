package com.joas.api_ai.trip.itinerary;

import java.time.LocalDate;

public record DailyForecast(
        LocalDate date,
        long minC,
        long maxC,
        String condition
) {
}
