package com.ullaes.hadi.cycle.api.dto;

import com.ullaes.hadi.actionplan.api.dto.ActionPlanResponse;
import com.ullaes.hadi.analysis.api.dto.AnalysisResponse;
import com.ullaes.hadi.hypothesis.api.dto.HypothesisResponse;
import com.ullaes.hadi.observation.api.dto.ObservationStatisticsResponse;

public record CycleSummaryResponse(
    CycleResponse cycle,
    HypothesisResponse hypothesis,
    ActionPlanResponse actionPlan,
    ObservationStatisticsResponse observationStatistics,
    AnalysisResponse analysis
) {
}
