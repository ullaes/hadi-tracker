package com.ullaes.hadi.actionplan.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ActionPlanRequest(
    @NotBlank(message = "actionDescription is required")
    @Size(max = 4000, message = "actionDescription must be <= 4000 chars")
    String actionDescription,
    @NotBlank(message = "frequencyDescription is required")
    @Size(max = 4000, message = "frequencyDescription must be <= 4000 chars")
    String frequencyDescription,
    @NotNull(message = "plannedDurationDays is required")
    @Positive(message = "plannedDurationDays must be > 0")
    Integer plannedDurationDays,
    @NotNull(message = "complianceThresholdPercent is required")
    @DecimalMin(value = "0.0", message = "complianceThresholdPercent must be >= 0")
    @DecimalMax(value = "100.0", message = "complianceThresholdPercent must be <= 100")
    BigDecimal complianceThresholdPercent,
    @Size(max = 4000, message = "criticalFailureRule must be <= 4000 chars")
    String criticalFailureRule
) {
}
