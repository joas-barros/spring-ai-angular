package com.joas.api_ai.flight;

import com.joas.api_ai.flight.model.ConciergeDecision;
import com.joas.api_ai.flight.model.ConciergeEvent;
import com.joas.api_ai.flight.model.ConciergeRequest;
import com.joas.api_ai.flight.model.ConciergeResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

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

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<ServerSentEvent<ConciergeEvent>> chatStream(@Valid @RequestBody ConciergeRequest request) {
        return toSse(conciergeService.chatStream(request));
    }

    @PostMapping(value = "/{conversationId}/decision/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<ServerSentEvent<ConciergeEvent>> decideStream(@PathVariable UUID conversationId,
                                                       @RequestBody ConciergeDecision decision) {
        return toSse(conciergeService.decideStream(conversationId, decision.approved()));
    }

    private Flux<ServerSentEvent<ConciergeEvent>> toSse(Flux<ConciergeEvent> events) {
        return events.map(event -> ServerSentEvent.builder(event).event(event.type()).build());
    }
}
