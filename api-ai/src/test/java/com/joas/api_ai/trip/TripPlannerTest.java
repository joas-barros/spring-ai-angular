package com.joas.api_ai.trip;

import com.joas.api_ai.trip.budget.Budget;
import com.joas.api_ai.trip.budget.BudgetPlanner;
import com.joas.api_ai.rag.model.RagResponse;
import com.joas.api_ai.trip.docs.TravelDocs;
import com.joas.api_ai.trip.exception.TripException;
import com.joas.api_ai.trip.flight.FlightSearch;
import com.joas.api_ai.trip.itinerary.Itinerary;
import com.joas.api_ai.trip.itinerary.ItineraryWriter;
import com.joas.api_ai.trip.model.TripDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TripPlannerTest {

    private static final TripDetails TRIP = new TripDetails("", "Lisboa",
            LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 14), 2, null, "BRL", "museus");
    private static final Itinerary ITINERARY = new Itinerary("ameno", List.of());
    private static final RagResponse DOCS = new RagResponse("ok", List.of());
    private static final Budget BUDGET = new Budget("BRL", null, BigDecimal.ONE, BigDecimal.ONE,
            BigDecimal.ONE, new BigDecimal(3), null, "");

    private final TripParser parser = mock(TripParser.class);
    private final FlightSearch flightSearch = mock(FlightSearch.class);
    private final ItineraryWriter itineraryWriter = mock(ItineraryWriter.class);
    private final BudgetPlanner budgetPlanner = mock(BudgetPlanner.class);
    private final TravelDocs travelDocs = mock(TravelDocs.class);
    private final TripPlanner planner =
            new TripPlanner(parser, flightSearch, itineraryWriter, budgetPlanner, travelDocs);

    @BeforeEach
    void setUp() {
        when(parser.parse(any())).thenReturn(TRIP);
        when(flightSearch.cheapest(any())).thenThrow(new TripException("sem origem"));
        when(itineraryWriter.write(any())).thenReturn(ITINERARY);
        when(budgetPlanner.plan(any(), isNull())).thenReturn(BUDGET);
        when(travelDocs.entryRequirements(any())).thenReturn(DOCS);
    }

    private List<TripEvent> plan() {
        return planner.plan("Lisboa").collectList().block(Duration.ofSeconds(10));
    }

    @Test
    void aFailedFlightDoesNotStopTheOthers() {
        List<TripEvent> events = plan();
        assertThat(events).extracting(TripEvent::type)
                .containsExactlyInAnyOrder("details", "error", "itinerary", "budget", "docs", "done")
                .startsWith("details")
                .endsWith("done");
        assertThat(events).contains(TripEvent.error("flight", "sem origem"));
    }

    @Test
    void runsIndependentStagesAtTheSameTime() {
        // cada um só termina quando o outro também começou
        var barrier = new CyclicBarrier(2);
        when(itineraryWriter.write(any())).thenAnswer(i -> {
            barrier.await(2, TimeUnit.SECONDS);
            return ITINERARY;
        });
        when(travelDocs.entryRequirements(any())).thenAnswer(i -> {
            barrier.await(2, TimeUnit.SECONDS);
            return DOCS;
        });
        assertThat(plan()).extracting(TripEvent::type).contains("itinerary", "docs");
    }

    @Test
    void stopsWhenTheRequestIsNotUnderstood() {
        when(parser.parse(any())).thenThrow(new TripException("sem destino"));
        assertThat(plan()).containsExactly(TripEvent.error("details", "sem destino"), TripEvent.done());
    }
}
