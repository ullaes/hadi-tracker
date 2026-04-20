package com.ullaes.hadi.observation.api.dto;

import java.math.BigDecimal;

public record ObservationStatisticsResponse(
    int observationsCount,
    BigDecimal averageMetricValue,
    BigDecimal complianceRatePercent
) {
}
