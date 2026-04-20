package com.ullaes.hadi.analysis.domain;

import com.ullaes.hadi.actionplan.persistence.ActionPlanEntity;
import com.ullaes.hadi.hypothesis.domain.ComparisonOperator;
import com.ullaes.hadi.hypothesis.persistence.HypothesisEntity;
import com.ullaes.hadi.observation.persistence.ObservationEntity;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AnalysisEngine {

    public AnalysisComputation analyze(
        HypothesisEntity hypothesis,
        ActionPlanEntity actionPlan,
        List<ObservationEntity> observations
    ) {
        int observationsCount = observations.size();
        BigDecimal actualAverageValue = calculateAverage(observations);
        BigDecimal complianceRatePercent = calculateComplianceRate(observations);
        BigDecimal baselineValue = hypothesis.getBaselineValue();
        BigDecimal deltaValue = actualAverageValue.subtract(baselineValue).setScale(4, RoundingMode.HALF_UP);

        boolean enoughObservations = observationsCount >= hypothesis.getMinimumObservations();
        boolean enoughCompliance = complianceRatePercent.compareTo(actionPlan.getComplianceThresholdPercent()) >= 0;
        boolean thresholdReached = isThresholdReached(
            actualAverageValue,
            hypothesis.getTargetThreshold(),
            hypothesis.getComparisonOperator()
        );

        Verdict verdict = resolveVerdict(enoughObservations, enoughCompliance, thresholdReached);
        String reasoning = buildReasoning(
            observationsCount,
            complianceRatePercent,
            actionPlan.getComplianceThresholdPercent(),
            baselineValue,
            actualAverageValue,
            hypothesis.getComparisonOperator(),
            hypothesis.getTargetThreshold(),
            thresholdReached,
            verdict
        );

        return new AnalysisComputation(
            observationsCount,
            complianceRatePercent,
            baselineValue,
            actualAverageValue,
            deltaValue,
            verdict,
            reasoning
        );
    }

    private Verdict resolveVerdict(boolean enoughObservations, boolean enoughCompliance, boolean thresholdReached) {
        if (!enoughObservations || !enoughCompliance) {
            return Verdict.INCONCLUSIVE;
        }
        return thresholdReached ? Verdict.CONFIRMED : Verdict.REJECTED;
    }

    private boolean isThresholdReached(
        BigDecimal actualAverage,
        BigDecimal targetThreshold,
        ComparisonOperator comparisonOperator
    ) {
        return switch (comparisonOperator) {
            case LESS_THAN_OR_EQUAL -> actualAverage.compareTo(targetThreshold) <= 0;
            case GREATER_THAN_OR_EQUAL -> actualAverage.compareTo(targetThreshold) >= 0;
        };
    }

    private BigDecimal calculateAverage(List<ObservationEntity> observations) {
        if (observations.isEmpty()) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        BigDecimal sum = observations.stream()
            .map(ObservationEntity::getMetricValue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(observations.size()), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateComplianceRate(List<ObservationEntity> observations) {
        if (observations.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long compliantCount = observations.stream().filter(ObservationEntity::isActionPerformed).count();
        return BigDecimal.valueOf(compliantCount)
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(observations.size()), 2, RoundingMode.HALF_UP);
    }

    private String buildReasoning(
        int observationsCount,
        BigDecimal complianceRatePercent,
        BigDecimal complianceThresholdPercent,
        BigDecimal baselineValue,
        BigDecimal actualAverageValue,
        ComparisonOperator comparisonOperator,
        BigDecimal targetThreshold,
        boolean thresholdReached,
        Verdict verdict
    ) {
        String operator = comparisonOperator == ComparisonOperator.LESS_THAN_OR_EQUAL ? "<=" : ">=";
        String thresholdResult = thresholdReached ? "достигнут" : "не достигнут";
        return String.format(
            "Собрано %d наблюдений. Compliance составил %.2f%% (порог %.2f%%). "
                + "Среднее значение метрики %.4f при baseline %.4f. "
                + "Целевой threshold %s %.4f %s. Verdict: %s.",
            observationsCount,
            complianceRatePercent,
            complianceThresholdPercent,
            actualAverageValue,
            baselineValue,
            operator,
            targetThreshold,
            thresholdResult,
            verdict
        );
    }
}
