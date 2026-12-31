package com.joas.api_ai.trip;

import com.joas.api_ai.trip.budget.Budget;
import com.joas.api_ai.rag.model.RagResponse;
import com.joas.api_ai.trip.flight.TripFlight;
import com.joas.api_ai.trip.itinerary.Itinerary;
import com.joas.api_ai.trip.model.TripDetails;

public record TripEvent(
        String type,
        TripDetails details,
        TripFlight flight,
        Itinerary itinerary,
        Budget budget,
        RagResponse docs,
        String stage,
        String message
) {

    public static TripEvent details(TripDetails details) {
        return new TripEvent("details", details, null, null, null, null, null, null);
    }

    public static TripEvent flight(TripFlight flight) {
        return new TripEvent("flight", null, flight, null, null, null, null, null);
    }

    public static TripEvent itinerary(Itinerary itinerary) {
        return new TripEvent("itinerary", null, null, itinerary, null, null, null, null);
    }

    public static TripEvent budget(Budget budget) {
        return new TripEvent("budget", null, null, null, budget, null, null, null);
    }

    public static TripEvent docs(RagResponse docs) {
        return new TripEvent("docs", null, null, null, null, docs, null, null);
    }

    public static TripEvent error(String stage, String message) {
        return new TripEvent("error", null, null, null, null, null, stage, message);
    }

    public static TripEvent done() {
        return new TripEvent("done", null, null, null, null, null, null, null);
    }
}
