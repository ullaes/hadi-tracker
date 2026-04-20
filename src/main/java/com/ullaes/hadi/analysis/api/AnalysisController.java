package com.ullaes.hadi.analysis.api;

import com.ullaes.hadi.analysis.api.dto.AnalysisResponse;
import com.ullaes.hadi.analysis.application.AnalysisService;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cycles/{cycleId}/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping
    public AnalysisResponse getAnalysis(@PathVariable UUID cycleId) {
        return analysisService.getAnalysis(cycleId);
    }
}
