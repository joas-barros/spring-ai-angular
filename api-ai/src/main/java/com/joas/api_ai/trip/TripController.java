package com.joas.api_ai.trip;

import com.joas.api_ai.trip.model.TripDetails;
import com.joas.api_ai.trip.model.TripPlanRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/trip")
public class TripController {

    private final TripParser tripParser;
    private final TripPlanner tripPlanner;

    public TripController(TripParser tripParser, TripPlanner tripPlanner) {
        this.tripPlanner = tripPlanner;
        this.tripParser = tripParser;
    }

    @PostMapping("/details")
    TripDetails details(@Valid @RequestBody TripPlanRequest request) {
        return tripParser.parse(request.message());
    }

    @PostMapping(value = "/plan/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<ServerSentEvent<TripEvent>> plan(@Valid @RequestBody TripPlanRequest request){
        return tripPlanner.plan(request.message())
                .map(event -> ServerSentEvent.builder(event).event(event.type()).build());
    }
}
