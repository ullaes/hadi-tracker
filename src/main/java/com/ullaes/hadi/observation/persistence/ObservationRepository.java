package com.ullaes.hadi.observation.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObservationRepository extends JpaRepository<ObservationEntity, UUID>, ObservationStore {

    List<ObservationEntity> findByCycleIdOrderByObservationDateAsc(UUID cycleId);

    boolean existsByCycleIdAndObservationDate(UUID cycleId, LocalDate observationDate);

    Optional<ObservationEntity> findByIdAndCycleId(UUID observationId, UUID cycleId);
}
