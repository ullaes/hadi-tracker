package com.ullaes.hadi.persistence.inmemory;

import com.ullaes.hadi.analysis.persistence.AnalysisResultEntity;
import com.ullaes.hadi.analysis.persistence.AnalysisResultStore;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "hadi.storage.type", havingValue = "in-memory")
public class InMemoryAnalysisResultStore implements AnalysisResultStore {

    private final ConcurrentMap<UUID, AnalysisResultEntity> storage = new ConcurrentHashMap<>();

    @Override
    public AnalysisResultEntity save(AnalysisResultEntity entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        findByCycleId(entity.getCycleId())
            .filter(existing -> !existing.getId().equals(entity.getId()))
            .ifPresent(existing -> storage.remove(existing.getId()));

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(Instant.now());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<AnalysisResultEntity> findByCycleId(UUID cycleId) {
        return storage.values()
            .stream()
            .filter(entity -> cycleId.equals(entity.getCycleId()))
            .findFirst();
    }
}
