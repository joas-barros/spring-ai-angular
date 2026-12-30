package com.joas.api_ai.flight;

import com.joas.api_ai.flight.model.CreateReservationRequest;
import com.joas.api_ai.flight.model.FlightReservation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flight-reservations")
public class FlightReservationController {

    private final FlightReservationService service;

    public FlightReservationController(FlightReservationService service) {
        this.service = service;
    }

    @GetMapping
    List<FlightReservation> findAll() {
        return service.findAll();
    }

    @GetMapping("/{reservationId}")
    ResponseEntity<FlightReservation> findById(@PathVariable String reservationId) {
        return ResponseEntity.of(service.findById(reservationId));
    }

    @GetMapping("/search")
    List<FlightReservation> findByEmail(@RequestParam String email) {
        return service.findByEmail(email);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    FlightReservation create(@Valid @RequestBody CreateReservationRequest request) {
        return service.create(request);
    }

    @PutMapping("/{reservationId}/cancel")
    FlightReservation cancel(@PathVariable String reservationId) {
        return service.cancel(reservationId);
    }
}
