package com.ullaes.hadi.persistence.inmemory;

import com.ullaes.hadi.actionplan.persistence.ActionPlanEntity;
import com.ullaes.hadi.actionplan.persistence.ActionPlanStore;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "hadi.storage.type", havingValue = "in-memory")
public class InMemoryActionPlanStore implements ActionPlanStore {

    private final ConcurrentMap<UUID, ActionPlanEntity> storage = new ConcurrentHashMap<>();

    @Override
    public ActionPlanEntity save(ActionPlanEntity entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        findByCycleId(entity.getCycleId())
            .filter(existing -> !existing.getId().equals(entity.getId()))
            .ifPresent(existing -> storage.remove(existing.getId()));

        Instant now = Instant.now();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<ActionPlanEntity> findByCycleId(UUID cycleId) {
        return storage.values()
            .stream()
            .filter(entity -> cycleId.equals(entity.getCycleId()))
            .findFirst();
    }

    @Override
    public boolean existsByCycleId(UUID cycleId) {
        return storage.values()
            .stream()
            .anyMatch(entity -> cycleId.equals(entity.getCycleId()));
    }
}
