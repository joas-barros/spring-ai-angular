package com.joas.api_ai.rag.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record DocumentMetadata(
        UUID id,
        String filename,
        long fileSize,
        DocumentStatus status,
        String errorMessage,
        LocalDateTime uploadDate
) {
}
