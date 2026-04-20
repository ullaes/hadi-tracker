package com.ullaes.hadi.event.api.dto;

import com.ullaes.hadi.event.domain.CycleEventType;
import java.time.Instant;
import java.util.UUID;

public record CycleEventResponse(
    UUID id,
    UUID cycleId,
    CycleEventType eventType,
    String payloadJson,
    Instant createdAt
) {
}
