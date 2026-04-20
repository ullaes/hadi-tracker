package com.ullaes.hadi.event.persistence;

import java.util.List;
import java.util.UUID;

public interface CycleEventStore {

    CycleEventEntity save(CycleEventEntity entity);

    List<CycleEventEntity> findByCycleIdOrderByCreatedAtAsc(UUID cycleId);
}
