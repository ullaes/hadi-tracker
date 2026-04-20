package com.ullaes.hadi.analysis.api.dto;

import com.ullaes.hadi.analysis.domain.Verdict;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AnalysisResponse(
    UUID id,
    UUID cycleId,
    Integer observationsCount,
    BigDecimal complianceRatePercent,
    BigDecimal baselineValue,
    BigDecimal actualAverageValue,
    BigDecimal deltaValue,
    Verdict verdict,
    String reasoning,
    Instant createdAt
) {
}
