package com.ullaes.hadi.cycle.persistence;

import com.ullaes.hadi.cycle.domain.CycleStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExperimentCycleStore {

    ExperimentCycleEntity save(ExperimentCycleEntity entity);

    Optional<ExperimentCycleEntity> findById(UUID id);

    List<ExperimentCycleEntity> findByStatusOrderByCreatedAtDesc(CycleStatus status);

    List<ExperimentCycleEntity> findAllByOrderByCreatedAtDesc();
}
