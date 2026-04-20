package com.ullaes.hadi.observation.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ObservationStore {

    ObservationEntity save(ObservationEntity entity);

    List<ObservationEntity> findByCycleIdOrderByObservationDateAsc(UUID cycleId);

    boolean existsByCycleIdAndObservationDate(UUID cycleId, LocalDate observationDate);

    Optional<ObservationEntity> findByIdAndCycleId(UUID observationId, UUID cycleId);

    void delete(ObservationEntity entity);
}
