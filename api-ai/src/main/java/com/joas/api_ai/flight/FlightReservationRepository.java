package com.joas.api_ai.flight;

import com.joas.api_ai.flight.model.CreateReservationRequest;
import com.joas.api_ai.flight.model.FlightClass;
import com.joas.api_ai.flight.model.FlightReservation;
import com.joas.api_ai.flight.model.ReservationStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class FlightReservationRepository {

    private static final RowMapper<FlightReservation> ROW_MAPPER = (rs, rowNum) -> new FlightReservation(
            rs.getString("reservation_id"),
            rs.getString("flight_number"),
            rs.getString("passenger_name"),
            rs.getString("passenger_email"),
            rs.getString("departure_airport"),
            rs.getString("arrival_airport"),
            rs.getObject("departure_at", LocalDateTime.class),
            rs.getString("seat_number"),
            FlightClass.valueOf(rs.getString("flight_class")),
            ReservationStatus.valueOf(rs.getString("status"))
    );

    private final JdbcTemplate jdbcTemplate;

    public FlightReservationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<FlightReservation> findAll() {
        return jdbcTemplate.query("SELECT * FROM flight_reservations ORDER BY departure_at", ROW_MAPPER);
    }

    public Optional<FlightReservation> findById(String reservationId) {
        final String sql = "SELECT * FROM flight_reservations WHERE reservation_id = ?";
        return jdbcTemplate.query(sql, ROW_MAPPER, reservationId).stream().findFirst();
    }

    public List<FlightReservation> findByEmail(String email) {
        final String sql = """
                SELECT * FROM flight_reservations
                WHERE LOWER(passenger_email) = LOWER(?)
                ORDER BY departure_at
                """;
        return jdbcTemplate.query(sql, ROW_MAPPER, email);
    }

    public FlightReservation create(String reservationId, CreateReservationRequest request) {
        final String sql = """
                INSERT INTO flight_reservations (reservation_id, flight_number, passenger_name, passenger_email,
                                                 departure_airport, arrival_airport, departure_at, seat_number, flight_class)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING *
                """;
        return jdbcTemplate.queryForObject(sql, ROW_MAPPER,
                reservationId, request.flightNumber(), request.passengerName(), request.passengerEmail(),
                request.departureAirport(), request.arrivalAirport(), request.departureAt(),
                request.seatNumber(), request.flightClass().name());
    }

    // Vazio quando a reserva não existe ou não pode mais ser cancelada
    public Optional<FlightReservation> cancel(String reservationId) {
        final String sql = """
                UPDATE flight_reservations
                SET status = 'CANCELLED', updated_at = CURRENT_TIMESTAMP
                WHERE reservation_id = ? AND status NOT IN ('CANCELLED', 'COMPLETED')
                RETURNING *
                """;
        return jdbcTemplate.query(sql, ROW_MAPPER, reservationId).stream().findFirst();
    }
}
