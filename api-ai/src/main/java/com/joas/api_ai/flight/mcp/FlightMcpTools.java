package com.joas.api_ai.flight.mcp;

import com.joas.api_ai.flight.FlightReservationService;
import com.joas.api_ai.flight.exception.ReservationNotFoundException;
import com.joas.api_ai.flight.model.FlightReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;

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

    @McpTool(description = "Cancela uma reserva pelo código. O servidor pede a confirmação do passageiro antes de cancelar.",
            annotations = @McpTool.McpAnnotations(destructiveHint = true, openWorldHint = false))
    public String cancelReservation(McpSyncRequestContext context,
                                    @McpToolParam(description = "Código da reserva") String reservationId) {
        log.info("MCP: cancelReservation {}", reservationId);
        FlightReservation reservation = find(reservationId);

        if (!context.elicitEnabled()) {
            throw new IllegalStateException(
                    "Este cliente não sabe pedir confirmação ao passageiro. A reserva não foi cancelada.");
        }

        var answer = context.elicit(spec -> spec.message(question(reservation)), CancelConfirmation.class);
        if (answer.action() != ElicitResult.Action.ACCEPT || !isConfirmed(answer.structuredContent())) {
            return "O passageiro não confirmou. A reserva %s não foi cancelada.".formatted(reservationId);
        }

        service.cancel(reservationId);
        return "Reserva %s cancelada.".formatted(reservationId);
    }

    private String question(FlightReservation reservation) {
        return "Cancelar a reserva %s, voo %s de %s para %s em %tF, de %s?".formatted(
                reservation.reservationId(), reservation.flightNumber(), reservation.departureAirport(),
                reservation.arrivalAirport(), reservation.departureAt(), reservation.passengerName());
    }

    private boolean isConfirmed(CancelConfirmation confirmation) {
        return confirmation != null && Boolean.TRUE.equals(confirmation.confirm());
    }
}
