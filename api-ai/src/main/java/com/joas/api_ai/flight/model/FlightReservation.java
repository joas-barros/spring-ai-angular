package com.joas.api_ai.flight.model;

import java.time.LocalDateTime;

public record FlightReservation(
        String reservationId,
        String flightNumber,
        String passengerName,
        String passengerEmail,
        String departureAirport,
        String arrivalAirport,
        LocalDateTime departureAt,
        String seatNumber,
        FlightClass flightClass,
        ReservationStatus status
) {
}
