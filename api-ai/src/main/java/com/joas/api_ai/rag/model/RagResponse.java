package com.joas.api_ai.rag.model;

import java.util.List;

public record RagResponse(
        String answer, List<Source> sources
) {
}
