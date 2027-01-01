package com.joas.api_ai.flight.mcp;

import com.joas.api_ai.flight.FlightReservationService;
import com.joas.api_ai.flight.exception.ReservationNotFoundException;
import com.joas.api_ai.flight.model.FlightReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Flight tools published over MCP. Everything here can be called by programs we do not control.
 */
@Component
public class FlightMcpTools {

    private static final Logger log = LoggerFactory.getLogger(FlightMcpTools.class);

    private final FlightReservationService service;

    public FlightMcpTools(FlightReservationService service) {
        this.service = service;
    }

    @McpTool(description = "Lista todas as reservas de voo, com passageiro, trecho, data, assento e status",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, openWorldHint = false))
    public List<FlightReservation> listReservations() {
        log.info("MCP: listReservations");
        return service.findAll();
    }

    @McpTool(description = "Busca uma reserva pelo código, no formato FR-XXXXXXXX",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, openWorldHint = false))
    public FlightReservation getReservation(
            @McpToolParam(description = "Código da reserva") String reservationId) {
        log.info("MCP: getReservation {}", reservationId);
        return find(reservationId);
    }

    @McpTool(description = "Busca as reservas de um passageiro pelo email",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, openWorldHint = false))
    public List<FlightReservation> searchReservationsByEmail(
            @McpToolParam(description = "Email do passageiro") String email) {
        log.info("MCP: searchReservationsByEmail");
        return service.findByEmail(email);
    }

    private FlightReservation find(String reservationId) {
        return service.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
    }
}
