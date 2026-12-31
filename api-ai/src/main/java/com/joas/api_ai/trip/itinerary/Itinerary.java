package com.joas.api_ai.trip.itinerary;

import java.util.List;

public record Itinerary(
        String climate,
        List<DayPlan> days
) {
}
