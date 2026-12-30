package com.joas.api_ai.flight;

import com.joas.api_ai.flight.exception.ReservationNotFoundException;
import com.joas.api_ai.flight.exception.ReservationStateException;
import com.joas.api_ai.flight.model.CreateReservationRequest;
import com.joas.api_ai.flight.model.FlightReservation;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FlightReservationService {

    private final FlightReservationRepository repository;

    public FlightReservationService(FlightReservationRepository repository) {
        this.repository = repository;
    }

    public List<FlightReservation> findAll() {
        return repository.findAll();
    }

    public Optional<FlightReservation> findById(String reservationId) {
        return repository.findById(reservationId);
    }

    public List<FlightReservation> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    public FlightReservation create(CreateReservationRequest request) {
        String reservationId = "FR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return repository.create(reservationId, request);
    }

    public FlightReservation cancel(String reservationId) {
        return repository.cancel(reservationId).orElseThrow(() -> repository.findById(reservationId)
                .<RuntimeException>map(ReservationStateException::new)
                .orElseGet(() -> new ReservationNotFoundException(reservationId)));
    }
}
