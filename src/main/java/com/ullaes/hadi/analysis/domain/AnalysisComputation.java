package com.ullaes.hadi.analysis.domain;

import java.math.BigDecimal;

public record AnalysisComputation(
    int observationsCount,
    BigDecimal complianceRatePercent,
    BigDecimal baselineValue,
    BigDecimal actualAverageValue,
    BigDecimal deltaValue,
    Verdict verdict,
    String reasoning
) {
}
