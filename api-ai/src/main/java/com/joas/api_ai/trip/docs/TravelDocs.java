package com.joas.api_ai.trip.docs;

import com.joas.api_ai.rag.RagService;
import com.joas.api_ai.rag.model.RagResponse;
import com.joas.api_ai.trip.model.TripDetails;
import org.springframework.stereotype.Service;

@Service
public class TravelDocs {

    private final RagService ragService;

    public TravelDocs(RagService ragService) {
        this.ragService = ragService;
    }

    public RagResponse entryRequirements(TripDetails trip) {
        String question = "Quais são as exigências de visto, passaporte e entrada para quem viaja a %s?"
                .formatted(trip.destination());
        return ragService.ask(question, null); // null: procura em todos os documentos
    }
}
