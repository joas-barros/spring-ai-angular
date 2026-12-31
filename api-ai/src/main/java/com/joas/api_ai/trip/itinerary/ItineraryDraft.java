package com.joas.api_ai.trip.itinerary;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

public record ItineraryDraft(

        @JsonPropertyDescription("Clima típico do destino nessa época, em uma frase")
        String climate,

        @JsonPropertyDescription("Atividades de cada dia, uma entrada por dia, na ordem recebida")
        List<String> activities
) {
}
