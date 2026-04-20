package com.ullaes.hadi.persistence.inmemory;

import com.ullaes.hadi.event.persistence.CycleEventEntity;
import com.ullaes.hadi.event.persistence.CycleEventStore;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "hadi.storage.type", havingValue = "in-memory")
public class InMemoryCycleEventStore implements CycleEventStore {

    private static final Comparator<CycleEventEntity> CREATED_AT_ASC =
        Comparator.comparing(CycleEventEntity::getCreatedAt);

    private final ConcurrentMap<UUID, CycleEventEntity> storage = new ConcurrentHashMap<>();

    @Override
    public CycleEventEntity save(CycleEventEntity entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(Instant.now());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public List<CycleEventEntity> findByCycleIdOrderByCreatedAtAsc(UUID cycleId) {
        return storage.values()
            .stream()
            .filter(entity -> cycleId.equals(entity.getCycleId()))
            .sorted(CREATED_AT_ASC)
            .toList();
    }
}
