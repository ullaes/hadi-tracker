package com.ullaes.hadi.cycle.persistence;

import com.ullaes.hadi.cycle.domain.CycleStatus;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperimentCycleRepository extends JpaRepository<ExperimentCycleEntity, UUID>, ExperimentCycleStore {

    List<ExperimentCycleEntity> findByStatusOrderByCreatedAtDesc(CycleStatus status);

    List<ExperimentCycleEntity> findAllByOrderByCreatedAtDesc();
}
