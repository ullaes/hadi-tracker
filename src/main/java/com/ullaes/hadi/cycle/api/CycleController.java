package com.ullaes.hadi.cycle.api;

import com.ullaes.hadi.analysis.api.dto.AnalysisResponse;
import com.ullaes.hadi.cycle.api.dto.CreateCycleRequest;
import com.ullaes.hadi.cycle.api.dto.CycleResponse;
import com.ullaes.hadi.cycle.api.dto.CycleSummaryResponse;
import com.ullaes.hadi.cycle.api.dto.UpdateCycleRequest;
import com.ullaes.hadi.cycle.application.CycleService;
import com.ullaes.hadi.cycle.domain.CycleStatus;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cycles")
public class CycleController {

    private final CycleService cycleService;

    public CycleController(CycleService cycleService) {
        this.cycleService = cycleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CycleResponse createCycle(@Valid @RequestBody CreateCycleRequest request) {
        return cycleService.createCycle(request);
    }

    @GetMapping
    public List<CycleResponse> getCycles(@RequestParam(required = false) CycleStatus status) {
        return cycleService.getCycles(status);
    }

    @GetMapping("/{cycleId}")
    public CycleResponse getCycle(@PathVariable UUID cycleId) {
        return cycleService.getCycle(cycleId);
    }

    @PatchMapping("/{cycleId}")
    public CycleResponse updateCycle(@PathVariable UUID cycleId, @Valid @RequestBody UpdateCycleRequest request) {
        return cycleService.updateCycle(cycleId, request);
    }

    @PostMapping("/{cycleId}/start")
    public CycleResponse startCycle(@PathVariable UUID cycleId) {
        return cycleService.startCycle(cycleId);
    }

    @PostMapping("/{cycleId}/complete-data-collection")
    public CycleResponse completeDataCollection(@PathVariable UUID cycleId) {
        return cycleService.completeDataCollection(cycleId);
    }

    @PostMapping("/{cycleId}/analyze")
    public AnalysisResponse analyzeCycle(@PathVariable UUID cycleId) {
        return cycleService.analyzeCycle(cycleId);
    }

    @PostMapping("/{cycleId}/close")
    public CycleResponse closeCycle(@PathVariable UUID cycleId) {
        return cycleService.closeCycle(cycleId);
    }

    @PostMapping("/{cycleId}/cancel")
    public CycleResponse cancelCycle(@PathVariable UUID cycleId) {
        return cycleService.cancelCycle(cycleId);
    }

    @GetMapping("/{cycleId}/summary")
    public CycleSummaryResponse getSummary(@PathVariable UUID cycleId) {
        return cycleService.getSummary(cycleId);
    }
}
