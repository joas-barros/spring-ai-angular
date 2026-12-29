package com.joas.api_ai.rag.model;

import java.util.List;

public record RagStreamEvent(String type, String content, List<Source> sources) {

    public static RagStreamEvent answer(String content) {
        return new RagStreamEvent("answer", content, null);
    }

    public static RagStreamEvent sources(List<Source> sources) {
        return new RagStreamEvent("sources", null, sources);
    }

    public static RagStreamEvent error(String message) {
        return new RagStreamEvent("error", message, null);
    }
}
