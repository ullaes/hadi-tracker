package com.ullaes.hadi.observation.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateObservationRequest(
    @NotNull(message = "observationDate is required")
    LocalDate observationDate,
    @NotNull(message = "actionPerformed is required")
    Boolean actionPerformed,
    @NotNull(message = "metricValue is required")
    BigDecimal metricValue,
    @Size(max = 4000, message = "note must be <= 4000 chars")
    String note
) {
}
