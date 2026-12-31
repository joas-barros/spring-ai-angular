package com.joas.api_ai.trip;

import com.joas.api_ai.trip.model.TripDetails;
import com.joas.api_ai.trip.model.TripPlanRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trip")
public class TripController {

    private final TripParser tripParser;

    public TripController(TripParser tripParser) {
        this.tripParser = tripParser;
    }

    @PostMapping("/details")
    TripDetails details(@Valid @RequestBody TripPlanRequest request) {
        return tripParser.parse(request.message());
    }
}
