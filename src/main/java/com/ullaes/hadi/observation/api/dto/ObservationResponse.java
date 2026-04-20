package com.ullaes.hadi.observation.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ObservationResponse(
    UUID id,
    UUID cycleId,
    LocalDate observationDate,
    boolean actionPerformed,
    BigDecimal metricValue,
    String note,
    Instant createdAt,
    Instant updatedAt
) {
}
