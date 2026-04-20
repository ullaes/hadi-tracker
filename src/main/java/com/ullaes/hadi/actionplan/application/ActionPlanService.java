package com.ullaes.hadi.actionplan.application;

import com.ullaes.hadi.actionplan.api.dto.ActionPlanRequest;
import com.ullaes.hadi.actionplan.api.dto.ActionPlanResponse;
import com.ullaes.hadi.actionplan.persistence.ActionPlanEntity;
import com.ullaes.hadi.actionplan.persistence.ActionPlanStore;
import com.ullaes.hadi.common.error.InvalidStateTransitionException;
import com.ullaes.hadi.common.error.NotFoundException;
import com.ullaes.hadi.common.util.EntityMapper;
import com.ullaes.hadi.cycle.application.CycleGuardService;
import com.ullaes.hadi.cycle.domain.CycleStateMachine;
import com.ullaes.hadi.cycle.domain.CycleStatus;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleEntity;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleStore;
import com.ullaes.hadi.event.application.CycleEventService;
import com.ullaes.hadi.event.domain.CycleEventType;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActionPlanService {

    private final ActionPlanStore actionPlanRepository;
    private final ExperimentCycleStore cycleRepository;
    private final CycleGuardService cycleGuardService;
    private final CycleStateMachine cycleStateMachine;
    private final CycleEventService cycleEventService;

    public ActionPlanService(
        ActionPlanStore actionPlanRepository,
        ExperimentCycleStore cycleRepository,
        CycleGuardService cycleGuardService,
        CycleStateMachine cycleStateMachine,
        CycleEventService cycleEventService
    ) {
        this.actionPlanRepository = actionPlanRepository;
        this.cycleRepository = cycleRepository;
        this.cycleGuardService = cycleGuardService;
        this.cycleStateMachine = cycleStateMachine;
        this.cycleEventService = cycleEventService;
    }

    @Transactional
    public ActionPlanResponse saveActionPlan(UUID cycleId, ActionPlanRequest request) {
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleGuardService.ensureEditableBeforeRunning(cycle, "Action plan cannot be changed after cycle started");
        if (cycle.getStatus() == CycleStatus.DRAFT) {
            throw new InvalidStateTransitionException(
                "Action plan cannot be created before hypothesis",
                Map.of("cycleId", cycleId, "currentStatus", cycle.getStatus().name())
            );
        }

        if (cycle.getStatus() == CycleStatus.HYPOTHESIS_DEFINED) {
            cycleStateMachine.requireTransition(
                CycleStatus.HYPOTHESIS_DEFINED,
                CycleStatus.ACTION_PLANNED,
                "Cannot move cycle to ACTION_PLANNED"
            );
            cycle.setStatus(CycleStatus.ACTION_PLANNED);
            cycleRepository.save(cycle);
        }

        ActionPlanEntity entity = actionPlanRepository.findByCycleId(cycleId).orElseGet(ActionPlanEntity::new);
        entity.setCycleId(cycleId);
        entity.setActionDescription(request.actionDescription().trim());
        entity.setFrequencyDescription(request.frequencyDescription().trim());
        entity.setPlannedDurationDays(request.plannedDurationDays());
        entity.setComplianceThresholdPercent(request.complianceThresholdPercent());
        entity.setCriticalFailureRule(trimToNull(request.criticalFailureRule()));

        ActionPlanEntity saved = actionPlanRepository.save(entity);
        cycleEventService.recordEvent(
            cycleId,
            CycleEventType.ACTION_PLAN_SAVED,
            Map.of("complianceThresholdPercent", saved.getComplianceThresholdPercent())
        );
        return EntityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ActionPlanResponse getActionPlan(UUID cycleId) {
        return actionPlanRepository.findByCycleId(cycleId)
            .map(EntityMapper::toResponse)
            .orElseThrow(() -> new NotFoundException("Action plan not found", Map.of("cycleId", cycleId)));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
