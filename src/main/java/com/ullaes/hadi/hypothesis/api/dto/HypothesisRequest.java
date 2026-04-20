package com.ullaes.hadi.hypothesis.api.dto;

import com.ullaes.hadi.hypothesis.domain.ComparisonOperator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record HypothesisRequest(
    @NotBlank(message = "statement is required")
    @Size(max = 4000, message = "statement must be <= 4000 chars")
    String statement,
    @Size(max = 4000, message = "expectedOutcome must be <= 4000 chars")
    String expectedOutcome,
    @NotBlank(message = "metricName is required")
    @Size(max = 255, message = "metricName must be <= 255 chars")
    String metricName,
    @Size(max = 64, message = "metricUnit must be <= 64 chars")
    String metricUnit,
    @NotNull(message = "baselineValue is required")
    BigDecimal baselineValue,
    @NotNull(message = "targetThreshold is required")
    BigDecimal targetThreshold,
    @NotNull(message = "comparisonOperator is required")
    ComparisonOperator comparisonOperator,
    @NotNull(message = "minimumObservations is required")
    @Positive(message = "minimumObservations must be > 0")
    Integer minimumObservations
) {
}
