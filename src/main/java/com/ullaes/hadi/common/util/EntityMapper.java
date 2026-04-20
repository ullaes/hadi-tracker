package com.ullaes.hadi.common.util;

import com.ullaes.hadi.actionplan.api.dto.ActionPlanResponse;
import com.ullaes.hadi.actionplan.persistence.ActionPlanEntity;
import com.ullaes.hadi.analysis.api.dto.AnalysisResponse;
import com.ullaes.hadi.analysis.persistence.AnalysisResultEntity;
import com.ullaes.hadi.cycle.api.dto.CycleResponse;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleEntity;
import com.ullaes.hadi.hypothesis.api.dto.HypothesisResponse;
import com.ullaes.hadi.hypothesis.persistence.HypothesisEntity;
import com.ullaes.hadi.observation.api.dto.ObservationResponse;
import com.ullaes.hadi.observation.persistence.ObservationEntity;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static CycleResponse toResponse(ExperimentCycleEntity entity) {
        return new CycleResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getStartedAt(),
            entity.getDataCollectionCompletedAt(),
            entity.getAnalyzedAt(),
            entity.getClosedAt(),
            entity.getCancelledAt(),
            entity.getVersion()
        );
    }

    public static HypothesisResponse toResponse(HypothesisEntity entity) {
        return new HypothesisResponse(
            entity.getId(),
            entity.getCycleId(),
            entity.getStatement(),
            entity.getExpectedOutcome(),
            entity.getMetricName(),
            entity.getMetricUnit(),
            entity.getBaselineValue(),
            entity.getTargetThreshold(),
            entity.getComparisonOperator(),
            entity.getMinimumObservations(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public static ActionPlanResponse toResponse(ActionPlanEntity entity) {
        return new ActionPlanResponse(
            entity.getId(),
            entity.getCycleId(),
            entity.getActionDescription(),
            entity.getFrequencyDescription(),
            entity.getPlannedDurationDays(),
            entity.getComplianceThresholdPercent(),
            entity.getCriticalFailureRule(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public static ObservationResponse toResponse(ObservationEntity entity) {
        return new ObservationResponse(
            entity.getId(),
            entity.getCycleId(),
            entity.getObservationDate(),
            entity.isActionPerformed(),
            entity.getMetricValue(),
            entity.getNote(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public static AnalysisResponse toResponse(AnalysisResultEntity entity) {
        return new AnalysisResponse(
            entity.getId(),
            entity.getCycleId(),
            entity.getObservationsCount(),
            entity.getComplianceRatePercent(),
            entity.getBaselineValue(),
            entity.getActualAverageValue(),
            entity.getDeltaValue(),
            entity.getVerdict(),
            entity.getReasoning(),
            entity.getCreatedAt()
        );
    }
}
