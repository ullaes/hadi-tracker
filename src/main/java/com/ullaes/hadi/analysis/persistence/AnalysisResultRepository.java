package com.ullaes.hadi.analysis.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisResultRepository extends JpaRepository<AnalysisResultEntity, UUID>, AnalysisResultStore {

    Optional<AnalysisResultEntity> findByCycleId(UUID cycleId);
}
