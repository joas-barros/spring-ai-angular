package com.joas.api_ai.flight.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotBlank String flightNumber,
        @NotBlank String passengerName,
        @NotBlank @Email String passengerEmail,
        @NotBlank String departureAirport,
        @NotBlank String arrivalAirport,
        @NotNull @Future LocalDateTime departureAt,
        String seatNumber,
        @NotNull FlightClass flightClass
) {
}
