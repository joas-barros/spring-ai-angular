package com.joas.api_ai.book.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidImageException extends RuntimeException {

    public InvalidImageException() {
        super("Envie uma imagem PNG, JPEG ou WebP.");
    }

}
