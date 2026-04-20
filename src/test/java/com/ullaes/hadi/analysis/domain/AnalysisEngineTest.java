package com.ullaes.hadi.analysis.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ullaes.hadi.actionplan.persistence.ActionPlanEntity;
import com.ullaes.hadi.hypothesis.domain.ComparisonOperator;
import com.ullaes.hadi.hypothesis.persistence.HypothesisEntity;
import com.ullaes.hadi.observation.persistence.ObservationEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class AnalysisEngineTest {

    private final AnalysisEngine analysisEngine = new AnalysisEngine();

    @Test
    void shouldReturnConfirmedWhenThresholdReachedAndComplianceEnough() {
        HypothesisEntity hypothesis = hypothesis("7.0", "5.0", ComparisonOperator.LESS_THAN_OR_EQUAL, 3);
        ActionPlanEntity actionPlan = actionPlan("70.0");
        List<ObservationEntity> observations = List.of(
            observation("5.0", true, 1),
            observation("4.0", true, 2),
            observation("5.0", true, 3)
        );

        AnalysisComputation result = analysisEngine.analyze(hypothesis, actionPlan, observations);

        assertThat(result.verdict()).isEqualTo(Verdict.CONFIRMED);
        assertThat(result.observationsCount()).isEqualTo(3);
        assertThat(result.complianceRatePercent()).isEqualByComparingTo("100.00");
        assertThat(result.actualAverageValue()).isEqualByComparingTo("4.6667");
    }

    @Test
    void shouldReturnRejectedWhenThresholdNotReachedButComplianceEnough() {
        HypothesisEntity hypothesis = hypothesis("7.0", "5.0", ComparisonOperator.LESS_THAN_OR_EQUAL, 3);
        ActionPlanEntity actionPlan = actionPlan("70.0");
        List<ObservationEntity> observations = List.of(
            observation("6.0", true, 1),
            observation("6.5", true, 2),
            observation("5.8", true, 3)
        );

        AnalysisComputation result = analysisEngine.analyze(hypothesis, actionPlan, observations);

        assertThat(result.verdict()).isEqualTo(Verdict.REJECTED);
    }

    @Test
    void shouldReturnInconclusiveWhenNotEnoughObservations() {
        HypothesisEntity hypothesis = hypothesis("7.0", "5.0", ComparisonOperator.LESS_THAN_OR_EQUAL, 5);
        ActionPlanEntity actionPlan = actionPlan("70.0");
        List<ObservationEntity> observations = List.of(
            observation("4.0", true, 1),
            observation("4.5", true, 2)
        );

        AnalysisComputation result = analysisEngine.analyze(hypothesis, actionPlan, observations);

        assertThat(result.verdict()).isEqualTo(Verdict.INCONCLUSIVE);
    }

    @Test
    void shouldReturnInconclusiveWhenComplianceIsLow() {
        HypothesisEntity hypothesis = hypothesis("7.0", "5.0", ComparisonOperator.LESS_THAN_OR_EQUAL, 3);
        ActionPlanEntity actionPlan = actionPlan("70.0");
        List<ObservationEntity> observations = List.of(
            observation("4.0", true, 1),
            observation("4.5", false, 2),
            observation("4.7", false, 3)
        );

        AnalysisComputation result = analysisEngine.analyze(hypothesis, actionPlan, observations);

        assertThat(result.verdict()).isEqualTo(Verdict.INCONCLUSIVE);
        assertThat(result.complianceRatePercent()).isEqualByComparingTo("33.33");
    }

    private HypothesisEntity hypothesis(
        String baseline,
        String threshold,
        ComparisonOperator comparisonOperator,
        int minimumObservations
    ) {
        HypothesisEntity entity = new HypothesisEntity();
        entity.setBaselineValue(new BigDecimal(baseline));
        entity.setTargetThreshold(new BigDecimal(threshold));
        entity.setComparisonOperator(comparisonOperator);
        entity.setMinimumObservations(minimumObservations);
        return entity;
    }

    private ActionPlanEntity actionPlan(String complianceThresholdPercent) {
        ActionPlanEntity entity = new ActionPlanEntity();
        entity.setComplianceThresholdPercent(new BigDecimal(complianceThresholdPercent));
        return entity;
    }

    private ObservationEntity observation(String metricValue, boolean actionPerformed, int dayOffset) {
        ObservationEntity entity = new ObservationEntity();
        entity.setMetricValue(new BigDecimal(metricValue));
        entity.setActionPerformed(actionPerformed);
        entity.setObservationDate(LocalDate.now().minusDays(dayOffset));
        return entity;
    }
}
