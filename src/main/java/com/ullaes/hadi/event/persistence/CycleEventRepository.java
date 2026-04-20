package com.ullaes.hadi.event.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CycleEventRepository extends JpaRepository<CycleEventEntity, UUID>, CycleEventStore {

    List<CycleEventEntity> findByCycleIdOrderByCreatedAtAsc(UUID cycleId);
}
