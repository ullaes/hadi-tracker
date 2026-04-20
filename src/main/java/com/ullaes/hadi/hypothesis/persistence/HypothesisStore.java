package com.ullaes.hadi.hypothesis.persistence;

import java.util.Optional;
import java.util.UUID;

public interface HypothesisStore {

    HypothesisEntity save(HypothesisEntity entity);

    Optional<HypothesisEntity> findByCycleId(UUID cycleId);

    boolean existsByCycleId(UUID cycleId);
}
