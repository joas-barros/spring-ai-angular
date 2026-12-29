package com.joas.api_ai.rag.model;

import java.util.UUID;

public record RagRequest(String question, UUID documentId) {
}
