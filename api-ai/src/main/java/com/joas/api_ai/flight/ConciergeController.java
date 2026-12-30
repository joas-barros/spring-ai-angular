package com.joas.api_ai.flight;

import com.joas.api_ai.flight.model.ConciergeDecision;
import com.joas.api_ai.flight.model.ConciergeRequest;
import com.joas.api_ai.flight.model.ConciergeResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/concierge")
public class ConciergeController {

    private final ConciergeService conciergeService;

    public ConciergeController(ConciergeService conciergeService) {
        this.conciergeService = conciergeService;
    }

    @PostMapping
    ConciergeResponse chat(@Valid @RequestBody ConciergeRequest request) {
        return conciergeService.chat(request);
    }

    @PostMapping("/{conversationId}/decision")
    ConciergeResponse decide(@PathVariable UUID conversationId, @RequestBody ConciergeDecision decision) {
        return conciergeService.decide(conversationId, decision.approved());
    }
}
