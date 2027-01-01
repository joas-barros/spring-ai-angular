package com.joas.mcp_client_ai;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Answers the questions that the server sends in the middle of a tool call.
 */
@Component
public class PassengerConfirmation {
    @McpElicitation(clients = "flight-reservations")
    public McpSchema.ElicitResult confirm(McpSchema.ElicitRequest request) {
        String reply = IO.readln("\n[flight-reservations pergunta] " + request.message() + " (s/n) ");
        if (reply != null && reply.strip().equalsIgnoreCase("s")) {
            return new McpSchema.ElicitResult(McpSchema.ElicitResult.Action.ACCEPT, Map.of("confirm", true));
        }
        return new McpSchema.ElicitResult(McpSchema.ElicitResult.Action.DECLINE, null);
    }
}
