package com.joas.api_ai.trip;

import com.joas.api_ai.trip.budget.BudgetPlanner;
import com.joas.api_ai.trip.docs.TravelDocs;
import com.joas.api_ai.trip.exception.TripException;
import com.joas.api_ai.trip.flight.FlightSearch;
import com.joas.api_ai.trip.flight.TripFlight;
import com.joas.api_ai.trip.itinerary.ItineraryWriter;
import com.joas.api_ai.trip.model.TripDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeoutException;

@Service
public class TripPlanner {

    private static final Logger log = LoggerFactory.getLogger(TripPlanner.class);
    private static final Duration STAGE_TIMEOUT = Duration.ofSeconds(90);

    private final TripParser tripParser;
    private final FlightSearch flightSearch;
    private final ItineraryWriter itineraryWriter;
    private final BudgetPlanner budgetPlanner;
    private final TravelDocs travelDocs;

    public TripPlanner(TripParser tripParser, FlightSearch flightSearch, ItineraryWriter itineraryWriter,
                       BudgetPlanner budgetPlanner, TravelDocs travelDocs) {
        this.tripParser = tripParser;
        this.flightSearch = flightSearch;
        this.itineraryWriter = itineraryWriter;
        this.budgetPlanner = budgetPlanner;
        this.travelDocs = travelDocs;
    }

    public Flux<TripEvent> plan(String message) {
        return run(
                () -> tripParser.parse(message)
        ).flatMapMany(trip -> Flux.concat(Mono.just(TripEvent.details(trip)), specialists(trip)))
                .onErrorResume(e -> Mono.just(failure("details", e)))
                .concatWithValues(TripEvent.done());
    }

    private Flux<TripEvent> specialists(TripDetails trip) {
        // cache: o evento e o orçamento usam o mesmo voo, com uma busca só
        Mono<TripFlight> flight = run(() -> flightSearch.cheapest(trip)).cache();

        // o orçamento espera o voo, mesmo que ele falhe
        Mono<TripEvent> budget = flight.map(Optional::of)
                .onErrorReturn(Optional.empty())
                .flatMap(found -> run(() -> budgetPlanner.plan(trip, found.orElse(null))))
                .map(TripEvent::budget);

        return Flux.merge(
                stage("flight", flight.map(TripEvent::flight)),
                stage("itinerary", run(() -> itineraryWriter.write(trip)).map(TripEvent::itinerary)),
                stage("budget", budget),
                stage("docs", run(() -> travelDocs.entryRequirements(trip)).map(TripEvent::docs))
        );
    }

    /** Roda código bloqueante em outra thread, quando alguém se inscreve. */
    private <T> Mono<T> run(Callable<T> work) {
        return Mono.fromCallable(work)
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(STAGE_TIMEOUT);
    }

    /** Transforma a falha de um especialista em um evento, para não derrubar os outros. */
    private Mono<TripEvent> stage(String name, Mono<TripEvent> event) {
        return event.onErrorResume(e -> Mono.just(failure(name, e)));
    }

    private TripEvent failure(String stage, Throwable e) {
        if (e instanceof TripException) {
            log.warn("Falha no estágio {}: {}", stage, e.getMessage());
            return TripEvent.error(stage, e.getMessage());
        }

        log.error("Falha na etapa {}", stage, e);
        return TripEvent.error(stage, e instanceof TimeoutException
                ? "Esta parte demorou demais."
                : "Não consegui concluir esta parte.");
    }
}
