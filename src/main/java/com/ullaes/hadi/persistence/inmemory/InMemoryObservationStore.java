package com.ullaes.hadi.persistence.inmemory;

import com.ullaes.hadi.observation.persistence.ObservationEntity;
import com.ullaes.hadi.observation.persistence.ObservationStore;
import java.time.Instant;
import java.time.LocalDate;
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
public class InMemoryObservationStore implements ObservationStore {

    private static final Comparator<ObservationEntity> OBSERVATION_DATE_ASC =
        Comparator.comparing(ObservationEntity::getObservationDate);

    private final ConcurrentMap<UUID, ObservationEntity> storage = new ConcurrentHashMap<>();

    @Override
    public ObservationEntity save(ObservationEntity entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }

        Instant now = Instant.now();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public List<ObservationEntity> findByCycleIdOrderByObservationDateAsc(UUID cycleId) {
        return storage.values()
            .stream()
            .filter(entity -> cycleId.equals(entity.getCycleId()))
            .sorted(OBSERVATION_DATE_ASC)
            .toList();
    }

    @Override
    public boolean existsByCycleIdAndObservationDate(UUID cycleId, LocalDate observationDate) {
        return storage.values()
            .stream()
            .anyMatch(entity -> cycleId.equals(entity.getCycleId()) && observationDate.equals(entity.getObservationDate()));
    }

    @Override
    public Optional<ObservationEntity> findByIdAndCycleId(UUID observationId, UUID cycleId) {
        return Optional.ofNullable(storage.get(observationId))
            .filter(entity -> cycleId.equals(entity.getCycleId()));
    }

    @Override
    public void delete(ObservationEntity entity) {
        if (entity != null && entity.getId() != null) {
            storage.remove(entity.getId());
        }
    }
}
