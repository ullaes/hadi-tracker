package com.ullaes.hadi.cycle.domain;

import com.ullaes.hadi.common.error.InvalidStateTransitionException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class CycleStateMachine {

    private static final Map<CycleStatus, Set<CycleStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(CycleStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(CycleStatus.DRAFT, EnumSet.of(CycleStatus.HYPOTHESIS_DEFINED, CycleStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(
            CycleStatus.HYPOTHESIS_DEFINED,
            EnumSet.of(CycleStatus.ACTION_PLANNED, CycleStatus.CANCELLED)
        );
        ALLOWED_TRANSITIONS.put(CycleStatus.ACTION_PLANNED, EnumSet.of(CycleStatus.RUNNING, CycleStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(
            CycleStatus.RUNNING,
            EnumSet.of(CycleStatus.DATA_COLLECTION_COMPLETED, CycleStatus.CANCELLED)
        );
        ALLOWED_TRANSITIONS.put(
            CycleStatus.DATA_COLLECTION_COMPLETED,
            EnumSet.of(CycleStatus.ANALYZED, CycleStatus.CANCELLED)
        );
        ALLOWED_TRANSITIONS.put(CycleStatus.ANALYZED, EnumSet.of(CycleStatus.CLOSED));
        ALLOWED_TRANSITIONS.put(CycleStatus.CLOSED, EnumSet.noneOf(CycleStatus.class));
        ALLOWED_TRANSITIONS.put(CycleStatus.CANCELLED, EnumSet.noneOf(CycleStatus.class));
    }

    public void requireTransition(CycleStatus from, CycleStatus to, String message) {
        Set<CycleStatus> allowedTargets = ALLOWED_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(CycleStatus.class));
        if (!allowedTargets.contains(to)) {
            throw new InvalidStateTransitionException(
                message,
                Map.of("currentStatus", from.name(), "targetStatus", to.name())
            );
        }
    }
}
