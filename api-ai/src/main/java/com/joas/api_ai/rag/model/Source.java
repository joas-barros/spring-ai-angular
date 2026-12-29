package com.joas.api_ai.rag.model;

public record Source(
        String filename,
        Integer page,
        Double score,
        String snippet
) {
}
