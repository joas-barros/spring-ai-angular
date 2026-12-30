package com.joas.api_ai.flight.exception;

import com.joas.api_ai.flight.model.FlightReservation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ReservationStateException extends RuntimeException {

    public ReservationStateException(FlightReservation reservation) {
        super("A reserva %s está com status %s e não pode ser cancelada."
                .formatted(reservation.reservationId(), reservation.status()));
    }
}
