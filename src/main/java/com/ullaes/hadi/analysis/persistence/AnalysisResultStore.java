package com.ullaes.hadi.analysis.persistence;

import java.util.Optional;
import java.util.UUID;

public interface AnalysisResultStore {

    AnalysisResultEntity save(AnalysisResultEntity entity);

    Optional<AnalysisResultEntity> findByCycleId(UUID cycleId);
}
