package com.joas.api_ai.book.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.GATEWAY_TIMEOUT)
public class ModelTimeoutException extends RuntimeException {

    public ModelTimeoutException(Throwable cause) {
        super("O modelo demorou demais para responder. Tente de novo.", cause);
    }

}
