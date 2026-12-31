package com.joas.api_ai.trip.itinerary;

import java.time.LocalDate;

public record DayPlan(
        LocalDate date,
        DailyForecast forecast, // null quando a data está longe demais
        String activities
) {
}
