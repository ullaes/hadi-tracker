package com.ullaes.hadi.persistence.inmemory;

import com.ullaes.hadi.cycle.domain.CycleStatus;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleEntity;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleStore;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "hadi.storage.type", havingValue = "in-memory")
public class InMemoryExperimentCycleStore implements ExperimentCycleStore {

    private static final Comparator<ExperimentCycleEntity> CREATED_AT_DESC =
        Comparator.comparing(ExperimentCycleEntity::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));

    private final ConcurrentMap<UUID, ExperimentCycleEntity> storage = new ConcurrentHashMap<>();

    @Override
    public ExperimentCycleEntity save(ExperimentCycleEntity entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(Instant.now());
        }
        if (entity.getStatus() == null) {
            entity.setStatus(CycleStatus.DRAFT);
        }

        ExperimentCycleEntity existing = storage.get(entity.getId());
        if (existing == null) {
            entity.setVersion(entity.getVersion() == null ? 0L : entity.getVersion());
        } else {
            long currentVersion = existing.getVersion() == null ? 0L : existing.getVersion();
            entity.setVersion(currentVersion + 1);
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<ExperimentCycleEntity> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<ExperimentCycleEntity> findByStatusOrderByCreatedAtDesc(CycleStatus status) {
        return storage.values()
            .stream()
            .filter(entity -> entity.getStatus() == status)
            .sorted(CREATED_AT_DESC)
            .toList();
    }

    @Override
    public List<ExperimentCycleEntity> findAllByOrderByCreatedAtDesc() {
        return storage.values()
            .stream()
            .sorted(CREATED_AT_DESC)
            .toList();
    }
}
