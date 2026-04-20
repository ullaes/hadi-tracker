package com.ullaes.hadi.actionplan.persistence;

import java.util.Optional;
import java.util.UUID;

public interface ActionPlanStore {

    ActionPlanEntity save(ActionPlanEntity entity);

    Optional<ActionPlanEntity> findByCycleId(UUID cycleId);

    boolean existsByCycleId(UUID cycleId);
}
