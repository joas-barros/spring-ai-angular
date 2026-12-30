package com.joas.api_ai.flight;

import com.joas.api_ai.flight.exception.ReservationNotFoundException;
import com.joas.api_ai.flight.model.FlightReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlightReservationTools {

    private static final Logger log = LoggerFactory.getLogger(FlightReservationTools.class);

    private final FlightReservationService service;

    public FlightReservationTools(FlightReservationService service) {
        this.service = service;
    }

    @Tool(description = "Lista todas as reservas de voo, com passageiro, trecho, data, assento e status")
    public List<FlightReservation> listReservations() {
        log.info("Ferramenta: listReservations");
        return service.findAll();
    }

    @Tool(description = "Busca uma reserva pelo código, no formato FR-XXXXXXXX")
    public FlightReservation getReservation(
            @ToolParam(description = "Código da reserva") String reservationId) {
        log.info("Ferramenta: getReservation {}", reservationId);
        return service.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
    }

    @Tool(description = "Busca as reservas de um passageiro pelo email")
    public List<FlightReservation> searchReservationsByEmail(
            @ToolParam(description = "Email do passageiro") String email) {
        log.info("Ferramenta: searchReservationsByEmail");
        return service.findByEmail(email);
    }

    @Tool(description = "Cancela uma reserva pelo código. O sistema pede a confirmação do passageiro antes de executar.",
            requiresConfirmation = true)
    public FlightReservation cancelReservation(
            @ToolParam(description = "Código da reserva") String reservationId) {
        log.info("Ferramenta: cancelReservation {}", reservationId);
        return service.cancel(reservationId);
    }
}
