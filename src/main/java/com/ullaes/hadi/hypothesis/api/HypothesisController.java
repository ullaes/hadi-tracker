package com.ullaes.hadi.hypothesis.api;

import com.ullaes.hadi.hypothesis.api.dto.HypothesisRequest;
import com.ullaes.hadi.hypothesis.api.dto.HypothesisResponse;
import com.ullaes.hadi.hypothesis.application.HypothesisService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cycles/{cycleId}/hypothesis")
public class HypothesisController {

    private final HypothesisService hypothesisService;

    public HypothesisController(HypothesisService hypothesisService) {
        this.hypothesisService = hypothesisService;
    }

    @PutMapping
    public HypothesisResponse saveHypothesis(@PathVariable UUID cycleId, @Valid @RequestBody HypothesisRequest request) {
        return hypothesisService.saveHypothesis(cycleId, request);
    }

    @GetMapping
    public HypothesisResponse getHypothesis(@PathVariable UUID cycleId) {
        return hypothesisService.getHypothesis(cycleId);
    }
}
