package com.joas.api_ai.flight;

import com.joas.api_ai.flight.model.ConciergeRequest;
import com.joas.api_ai.flight.model.ConciergeResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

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
}
