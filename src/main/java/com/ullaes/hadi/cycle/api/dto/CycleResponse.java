package com.ullaes.hadi.cycle.api.dto;

import com.ullaes.hadi.cycle.domain.CycleStatus;

import java.time.Instant;
import java.util.UUID;

public record CycleResponse(
    UUID id,
    String title,
    String description,
    CycleStatus status,
    Instant createdAt,
    Instant startedAt,
    Instant dataCollectionCompletedAt,
    Instant analyzedAt,
    Instant closedAt,
    Instant cancelledAt,
    Long version
) {
}
