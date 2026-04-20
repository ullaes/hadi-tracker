package com.ullaes.hadi.event.application;

import com.ullaes.hadi.event.api.dto.CycleEventResponse;
import com.ullaes.hadi.event.domain.CycleEventType;
import com.ullaes.hadi.event.persistence.CycleEventEntity;
import com.ullaes.hadi.event.persistence.CycleEventStore;
import com.ullaes.hadi.cycle.application.CycleGuardService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class CycleEventService {

    private final CycleEventStore cycleEventRepository;
    private final ObjectMapper objectMapper;
    private final CycleGuardService cycleGuardService;

    public CycleEventService(
        CycleEventStore cycleEventRepository,
        ObjectMapper objectMapper,
        CycleGuardService cycleGuardService
    ) {
        this.cycleEventRepository = cycleEventRepository;
        this.objectMapper = objectMapper;
        this.cycleGuardService = cycleGuardService;
    }

    public void recordEvent(UUID cycleId, CycleEventType eventType, Map<String, Object> payload) {
        CycleEventEntity entity = new CycleEventEntity();
        entity.setCycleId(cycleId);
        entity.setEventType(eventType);
        entity.setPayloadJson(toJson(payload));
        cycleEventRepository.save(entity);
    }

    public void recordEvent(UUID cycleId, CycleEventType eventType) {
        recordEvent(cycleId, eventType, Collections.emptyMap());
    }

    public List<CycleEventResponse> getEvents(UUID cycleId) {
        cycleGuardService.getCycleOrThrow(cycleId);
        return cycleEventRepository.findByCycleIdOrderByCreatedAtAsc(cycleId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private CycleEventResponse toResponse(CycleEventEntity entity) {
        return new CycleEventResponse(
            entity.getId(),
            entity.getCycleId(),
            entity.getEventType(),
            entity.getPayloadJson(),
            entity.getCreatedAt()
        );
    }

    private String toJson(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            return "{\"serializationError\":true}";
        }
    }
}
