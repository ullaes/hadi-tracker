package com.ullaes.hadi.hypothesis.application;

import com.ullaes.hadi.common.error.BusinessRuleViolationException;
import com.ullaes.hadi.common.error.NotFoundException;
import com.ullaes.hadi.common.util.EntityMapper;
import com.ullaes.hadi.cycle.application.CycleGuardService;
import com.ullaes.hadi.cycle.domain.CycleStateMachine;
import com.ullaes.hadi.cycle.domain.CycleStatus;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleEntity;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleStore;
import com.ullaes.hadi.event.application.CycleEventService;
import com.ullaes.hadi.event.domain.CycleEventType;
import com.ullaes.hadi.hypothesis.api.dto.HypothesisRequest;
import com.ullaes.hadi.hypothesis.api.dto.HypothesisResponse;
import com.ullaes.hadi.hypothesis.persistence.HypothesisEntity;
import com.ullaes.hadi.hypothesis.persistence.HypothesisStore;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HypothesisService {

    private final HypothesisStore hypothesisRepository;
    private final ExperimentCycleStore cycleRepository;
    private final CycleGuardService cycleGuardService;
    private final CycleStateMachine cycleStateMachine;
    private final CycleEventService cycleEventService;

    public HypothesisService(
        HypothesisStore hypothesisRepository,
        ExperimentCycleStore cycleRepository,
        CycleGuardService cycleGuardService,
        CycleStateMachine cycleStateMachine,
        CycleEventService cycleEventService
    ) {
        this.hypothesisRepository = hypothesisRepository;
        this.cycleRepository = cycleRepository;
        this.cycleGuardService = cycleGuardService;
        this.cycleStateMachine = cycleStateMachine;
        this.cycleEventService = cycleEventService;
    }

    @Transactional
    public HypothesisResponse saveHypothesis(UUID cycleId, HypothesisRequest request) {
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleGuardService.ensureEditableBeforeRunning(cycle, "Hypothesis cannot be changed after cycle started");

        if (request.minimumObservations() == null || request.minimumObservations() <= 0) {
            throw new BusinessRuleViolationException(
                "minimumObservations must be > 0",
                Map.of("cycleId", cycleId, "minimumObservations", request.minimumObservations())
            );
        }

        if (cycle.getStatus() == CycleStatus.DRAFT) {
            cycleStateMachine.requireTransition(
                CycleStatus.DRAFT,
                CycleStatus.HYPOTHESIS_DEFINED,
                "Cannot move cycle to HYPOTHESIS_DEFINED"
            );
            cycle.setStatus(CycleStatus.HYPOTHESIS_DEFINED);
            cycleRepository.save(cycle);
        }

        HypothesisEntity entity = hypothesisRepository.findByCycleId(cycleId).orElseGet(HypothesisEntity::new);
        entity.setCycleId(cycleId);
        entity.setStatement(request.statement().trim());
        entity.setExpectedOutcome(trimToNull(request.expectedOutcome()));
        entity.setMetricName(request.metricName().trim());
        entity.setMetricUnit(trimToNull(request.metricUnit()));
        entity.setBaselineValue(request.baselineValue());
        entity.setTargetThreshold(request.targetThreshold());
        entity.setComparisonOperator(request.comparisonOperator());
        entity.setMinimumObservations(request.minimumObservations());

        HypothesisEntity saved = hypothesisRepository.save(entity);
        cycleEventService.recordEvent(cycleId, CycleEventType.HYPOTHESIS_SAVED, Map.of("metricName", saved.getMetricName()));
        return EntityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public HypothesisResponse getHypothesis(UUID cycleId) {
        return hypothesisRepository.findByCycleId(cycleId)
            .map(EntityMapper::toResponse)
            .orElseThrow(() -> new NotFoundException("Hypothesis not found", Map.of("cycleId", cycleId)));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
