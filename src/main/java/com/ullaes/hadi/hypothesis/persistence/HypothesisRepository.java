package com.ullaes.hadi.hypothesis.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HypothesisRepository extends JpaRepository<HypothesisEntity, UUID>, HypothesisStore {

    Optional<HypothesisEntity> findByCycleId(UUID cycleId);

    boolean existsByCycleId(UUID cycleId);
}
