package com.joas.api_ai.flight.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class NoPendingDecisionException extends RuntimeException {
    public NoPendingDecisionException() {
        super("Esta conversa não tem nenhuma ação esperando confirmação.");
    }
}
