package com.joas.api_ai.flight.mcp;

import com.joas.api_ai.flight.FlightReservationService;
import com.joas.api_ai.flight.model.FlightClass;
import com.joas.api_ai.flight.model.FlightReservation;
import com.joas.api_ai.flight.model.ReservationStatus;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult.Action;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.mcp.annotation.context.StructuredElicitResult;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FlightMcpToolsTest {

    private static final String ID = "FR-1A2B3C4D";

    private final FlightReservationService service = mock(FlightReservationService.class);
    private final McpSyncRequestContext context = mock(McpSyncRequestContext.class);
    private final FlightMcpTools tools = new FlightMcpTools(service);

    @BeforeEach
    void setUp() {
        when(service.findById(ID)).thenReturn(Optional.of(new FlightReservation(ID, "SF101", "Ana", "ana@example.com",
                "FOR", "LIS", LocalDateTime.of(2027, 1, 10, 9, 0), "12A", FlightClass.ECONOMY, ReservationStatus.CONFIRMED)));
        when(context.elicitEnabled()).thenReturn(true);
    }

    private void passengerAnswers(Action action, CancelConfirmation confirmation) {
        when(context.elicit(any(), eq(CancelConfirmation.class)))
                .thenReturn(new StructuredElicitResult<>(action, confirmation, Map.of()));
    }

    @Test
    void cancelsWhenThePassengerConfirms() {
        passengerAnswers(Action.ACCEPT, new CancelConfirmation(true));
        tools.cancelReservation(context, ID);
        verify(service).cancel(ID);
    }

    @Test
    void doesNotCancelWhenThePassengerDeclines() {
        passengerAnswers(Action.DECLINE, null);
        tools.cancelReservation(context, ID);
        verify(service, never()).cancel(any());
    }

    @Test
    void doesNotCancelWhenTheFormIsSentUnchecked() {
        passengerAnswers(Action.ACCEPT, new CancelConfirmation(false));
        tools.cancelReservation(context, ID);
        verify(service, never()).cancel(any());
    }

    @Test
    void doesNotCancelWhenTheClientCannotAsk() {
        when(context.elicitEnabled()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> tools.cancelReservation(context, ID));
        verify(service, never()).cancel(any());
    }
}