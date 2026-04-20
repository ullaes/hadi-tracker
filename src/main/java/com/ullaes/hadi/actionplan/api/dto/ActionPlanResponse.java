package com.ullaes.hadi.actionplan.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ActionPlanResponse(
    UUID id,
    UUID cycleId,
    String actionDescription,
    String frequencyDescription,
    Integer plannedDurationDays,
    BigDecimal complianceThresholdPercent,
    String criticalFailureRule,
    Instant createdAt,
    Instant updatedAt
) {
}
