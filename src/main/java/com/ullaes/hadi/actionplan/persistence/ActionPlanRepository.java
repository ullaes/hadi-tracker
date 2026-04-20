package com.ullaes.hadi.actionplan.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionPlanRepository extends JpaRepository<ActionPlanEntity, UUID>, ActionPlanStore {

    Optional<ActionPlanEntity> findByCycleId(UUID cycleId);

    boolean existsByCycleId(UUID cycleId);
}
