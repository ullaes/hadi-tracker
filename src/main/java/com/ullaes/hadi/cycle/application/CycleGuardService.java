package com.ullaes.hadi.cycle.application;

import com.ullaes.hadi.common.error.InvalidStateTransitionException;
import com.ullaes.hadi.common.error.NotFoundException;
import com.ullaes.hadi.cycle.domain.CycleStatus;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleEntity;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleStore;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class CycleGuardService {

    private final ExperimentCycleStore cycleRepository;

    public CycleGuardService(ExperimentCycleStore cycleRepository) {
        this.cycleRepository = cycleRepository;
    }

    public ExperimentCycleEntity getCycleOrThrow(UUID cycleId) {
        return cycleRepository.findById(cycleId)
            .orElseThrow(() -> new NotFoundException("Cycle not found", Map.of("cycleId", cycleId)));
    }

    public void ensureEditableBeforeRunning(ExperimentCycleEntity cycle, String message) {
        if (isRunningOrLater(cycle.getStatus())) {
            throw new InvalidStateTransitionException(
                message,
                Map.of("cycleId", cycle.getId(), "currentStatus", cycle.getStatus().name())
            );
        }
    }

    public void ensureObservationMutable(ExperimentCycleEntity cycle) {
        if (cycle.getStatus() != CycleStatus.RUNNING) {
            throw new InvalidStateTransitionException(
                "Observations can be changed only in RUNNING status",
                Map.of("cycleId", cycle.getId(), "currentStatus", cycle.getStatus().name())
            );
        }
    }

    private boolean isRunningOrLater(CycleStatus status) {
        return switch (status) {
            case RUNNING, DATA_COLLECTION_COMPLETED, ANALYZED, CLOSED, CANCELLED -> true;
            case DRAFT, HYPOTHESIS_DEFINED, ACTION_PLANNED -> false;
        };
    }
}
