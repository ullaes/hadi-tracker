package com.ullaes.hadi.hypothesis.api.dto;

import com.ullaes.hadi.hypothesis.domain.ComparisonOperator;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record HypothesisResponse(
    UUID id,
    UUID cycleId,
    String statement,
    String expectedOutcome,
    String metricName,
    String metricUnit,
    BigDecimal baselineValue,
    BigDecimal targetThreshold,
    ComparisonOperator comparisonOperator,
    Integer minimumObservations,
    Instant createdAt,
    Instant updatedAt
) {
}
