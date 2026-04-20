package com.ullaes.hadi.cycle.application;

import com.ullaes.hadi.actionplan.api.dto.ActionPlanResponse;
import com.ullaes.hadi.actionplan.persistence.ActionPlanEntity;
import com.ullaes.hadi.actionplan.persistence.ActionPlanStore;
import com.ullaes.hadi.analysis.api.dto.AnalysisResponse;
import com.ullaes.hadi.analysis.domain.AnalysisComputation;
import com.ullaes.hadi.analysis.domain.AnalysisEngine;
import com.ullaes.hadi.analysis.persistence.AnalysisResultEntity;
import com.ullaes.hadi.analysis.persistence.AnalysisResultStore;
import com.ullaes.hadi.common.error.BusinessRuleViolationException;
import com.ullaes.hadi.common.error.InvalidStateTransitionException;
import com.ullaes.hadi.common.util.EntityMapper;
import com.ullaes.hadi.cycle.api.dto.CreateCycleRequest;
import com.ullaes.hadi.cycle.api.dto.CycleResponse;
import com.ullaes.hadi.cycle.api.dto.CycleSummaryResponse;
import com.ullaes.hadi.cycle.api.dto.UpdateCycleRequest;
import com.ullaes.hadi.cycle.domain.CycleStateMachine;
import com.ullaes.hadi.cycle.domain.CycleStatus;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleEntity;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleStore;
import com.ullaes.hadi.event.application.CycleEventService;
import com.ullaes.hadi.event.domain.CycleEventType;
import com.ullaes.hadi.hypothesis.api.dto.HypothesisResponse;
import com.ullaes.hadi.hypothesis.persistence.HypothesisEntity;
import com.ullaes.hadi.hypothesis.persistence.HypothesisStore;
import com.ullaes.hadi.observation.api.dto.ObservationStatisticsResponse;
import com.ullaes.hadi.observation.persistence.ObservationEntity;
import com.ullaes.hadi.observation.persistence.ObservationStore;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CycleService {

    private static final Logger log = LoggerFactory.getLogger(CycleService.class);

    private final ExperimentCycleStore cycleRepository;
    private final HypothesisStore hypothesisRepository;
    private final ActionPlanStore actionPlanRepository;
    private final ObservationStore observationRepository;
    private final AnalysisResultStore analysisResultRepository;
    private final CycleGuardService cycleGuardService;
    private final CycleStateMachine cycleStateMachine;
    private final AnalysisEngine analysisEngine;
    private final CycleEventService cycleEventService;

    public CycleService(
        ExperimentCycleStore cycleRepository,
        HypothesisStore hypothesisRepository,
        ActionPlanStore actionPlanRepository,
        ObservationStore observationRepository,
        AnalysisResultStore analysisResultRepository,
        CycleGuardService cycleGuardService,
        CycleStateMachine cycleStateMachine,
        AnalysisEngine analysisEngine,
        CycleEventService cycleEventService
    ) {
        this.cycleRepository = cycleRepository;
        this.hypothesisRepository = hypothesisRepository;
        this.actionPlanRepository = actionPlanRepository;
        this.observationRepository = observationRepository;
        this.analysisResultRepository = analysisResultRepository;
        this.cycleGuardService = cycleGuardService;
        this.cycleStateMachine = cycleStateMachine;
        this.analysisEngine = analysisEngine;
        this.cycleEventService = cycleEventService;
    }

    @Transactional
    public CycleResponse createCycle(CreateCycleRequest request) {
        log.info("Creating cycle with title='{}'", request.title());
        ExperimentCycleEntity cycle = new ExperimentCycleEntity();
        cycle.setTitle(request.title().trim());
        cycle.setDescription(trimToNull(request.description()));
        cycle.setStatus(CycleStatus.DRAFT);

        ExperimentCycleEntity saved = cycleRepository.save(cycle);
        cycleEventService.recordEvent(
            saved.getId(),
            CycleEventType.CYCLE_CREATED,
            Map.of("title", saved.getTitle(), "status", saved.getStatus().name())
        );
        return EntityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CycleResponse> getCycles(CycleStatus status) {
        List<ExperimentCycleEntity> cycles = status == null
            ? cycleRepository.findAllByOrderByCreatedAtDesc()
            : cycleRepository.findByStatusOrderByCreatedAtDesc(status);
        return cycles.stream().map(EntityMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CycleResponse getCycle(UUID cycleId) {
        return EntityMapper.toResponse(cycleGuardService.getCycleOrThrow(cycleId));
    }

    @Transactional
    public CycleResponse updateCycle(UUID cycleId, UpdateCycleRequest request) {
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleGuardService.ensureEditableBeforeRunning(cycle, "Cycle can be updated only before RUNNING status");

        if (request.title() == null && request.description() == null) {
            throw new BusinessRuleViolationException(
                "At least one field should be provided for update",
                Map.of("cycleId", cycleId)
            );
        }
        if (request.title() != null) {
            if (!StringUtils.hasText(request.title())) {
                throw new BusinessRuleViolationException(
                    "title must not be blank",
                    Map.of("cycleId", cycleId, "field", "title")
                );
            }
            cycle.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            cycle.setDescription(trimToNull(request.description()));
        }

        return EntityMapper.toResponse(cycleRepository.save(cycle));
    }

    @Transactional
    public CycleResponse startCycle(UUID cycleId) {
        log.info("Starting cycle {}", cycleId);
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        boolean hasHypothesis = hypothesisRepository.existsByCycleId(cycleId);
        boolean hasActionPlan = actionPlanRepository.existsByCycleId(cycleId);
        if (!hasHypothesis || !hasActionPlan) {
            throw new InvalidStateTransitionException(
                "Cycle cannot be started because hypothesis or action plan is missing",
                Map.of(
                    "cycleId", cycleId,
                    "currentStatus", cycle.getStatus().name(),
                    "hasHypothesis", hasHypothesis,
                    "hasActionPlan", hasActionPlan
                )
            );
        }

        cycleStateMachine.requireTransition(cycle.getStatus(), CycleStatus.RUNNING, "Cycle cannot be started");
        cycle.setStatus(CycleStatus.RUNNING);
        cycle.setStartedAt(Instant.now());
        ExperimentCycleEntity saved = cycleRepository.save(cycle);
        cycleEventService.recordEvent(saved.getId(), CycleEventType.CYCLE_STARTED, Map.of("status", saved.getStatus().name()));
        return EntityMapper.toResponse(saved);
    }

    @Transactional
    public CycleResponse completeDataCollection(UUID cycleId) {
        log.info("Completing data collection for cycle {}", cycleId);
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleStateMachine.requireTransition(
            cycle.getStatus(),
            CycleStatus.DATA_COLLECTION_COMPLETED,
            "Data collection can be completed only for RUNNING cycle"
        );
        cycle.setStatus(CycleStatus.DATA_COLLECTION_COMPLETED);
        cycle.setDataCollectionCompletedAt(Instant.now());
        ExperimentCycleEntity saved = cycleRepository.save(cycle);
        cycleEventService.recordEvent(saved.getId(), CycleEventType.DATA_COLLECTION_COMPLETED, Map.of());
        return EntityMapper.toResponse(saved);
    }

    @Transactional
    public AnalysisResponse analyzeCycle(UUID cycleId) {
        log.info("Analyzing cycle {}", cycleId);
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleStateMachine.requireTransition(
            cycle.getStatus(),
            CycleStatus.ANALYZED,
            "Cycle can be analyzed only after data collection is completed"
        );
        HypothesisEntity hypothesis = hypothesisRepository.findByCycleId(cycleId)
            .orElseThrow(() -> new BusinessRuleViolationException(
                "Cycle cannot be analyzed without hypothesis",
                Map.of("cycleId", cycleId)
            ));
        ActionPlanEntity actionPlan = actionPlanRepository.findByCycleId(cycleId)
            .orElseThrow(() -> new BusinessRuleViolationException(
                "Cycle cannot be analyzed without action plan",
                Map.of("cycleId", cycleId)
            ));
        List<ObservationEntity> observations = observationRepository.findByCycleIdOrderByObservationDateAsc(cycleId);
        AnalysisComputation computation = analysisEngine.analyze(hypothesis, actionPlan, observations);

        AnalysisResultEntity analysisResult = analysisResultRepository.findByCycleId(cycleId)
            .orElseGet(() -> {
                AnalysisResultEntity entity = new AnalysisResultEntity();
                entity.setCycleId(cycleId);
                return entity;
            });
        analysisResult.setObservationsCount(computation.observationsCount());
        analysisResult.setComplianceRatePercent(computation.complianceRatePercent());
        analysisResult.setBaselineValue(computation.baselineValue());
        analysisResult.setActualAverageValue(computation.actualAverageValue());
        analysisResult.setDeltaValue(computation.deltaValue());
        analysisResult.setVerdict(computation.verdict());
        analysisResult.setReasoning(computation.reasoning());

        AnalysisResultEntity savedAnalysis = analysisResultRepository.save(analysisResult);
        cycle.setStatus(CycleStatus.ANALYZED);
        cycle.setAnalyzedAt(Instant.now());
        cycleRepository.save(cycle);

        cycleEventService.recordEvent(
            cycleId,
            CycleEventType.ANALYSIS_COMPLETED,
            Map.of("verdict", computation.verdict().name(), "observationsCount", computation.observationsCount())
        );
        return EntityMapper.toResponse(savedAnalysis);
    }

    @Transactional
    public CycleResponse closeCycle(UUID cycleId) {
        log.info("Closing cycle {}", cycleId);
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleStateMachine.requireTransition(cycle.getStatus(), CycleStatus.CLOSED, "Cycle can be closed only from ANALYZED");
        cycle.setStatus(CycleStatus.CLOSED);
        cycle.setClosedAt(Instant.now());
        ExperimentCycleEntity saved = cycleRepository.save(cycle);
        cycleEventService.recordEvent(saved.getId(), CycleEventType.CYCLE_CLOSED, Map.of());
        return EntityMapper.toResponse(saved);
    }

    @Transactional
    public CycleResponse cancelCycle(UUID cycleId) {
        log.info("Cancelling cycle {}", cycleId);
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleStateMachine.requireTransition(cycle.getStatus(), CycleStatus.CANCELLED, "Cycle cannot be cancelled");
        cycle.setStatus(CycleStatus.CANCELLED);
        cycle.setCancelledAt(Instant.now());
        ExperimentCycleEntity saved = cycleRepository.save(cycle);
        cycleEventService.recordEvent(saved.getId(), CycleEventType.CYCLE_CANCELLED, Map.of());
        return EntityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CycleSummaryResponse getSummary(UUID cycleId) {
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        Optional<HypothesisResponse> hypothesis = hypothesisRepository.findByCycleId(cycleId).map(EntityMapper::toResponse);
        Optional<ActionPlanResponse> actionPlan = actionPlanRepository.findByCycleId(cycleId).map(EntityMapper::toResponse);
        Optional<AnalysisResponse> analysis = analysisResultRepository.findByCycleId(cycleId).map(EntityMapper::toResponse);

        List<ObservationEntity> observations = observationRepository.findByCycleIdOrderByObservationDateAsc(cycleId);
        ObservationStatisticsResponse statistics = buildObservationStatistics(observations);

        return new CycleSummaryResponse(
            EntityMapper.toResponse(cycle),
            hypothesis.orElse(null),
            actionPlan.orElse(null),
            statistics,
            analysis.orElse(null)
        );
    }

    private ObservationStatisticsResponse buildObservationStatistics(List<ObservationEntity> observations) {
        int count = observations.size();
        if (count == 0) {
            return new ObservationStatisticsResponse(0, BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        BigDecimal sum = observations.stream().map(ObservationEntity::getMetricValue).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = sum.divide(BigDecimal.valueOf(count), 4, RoundingMode.HALF_UP);
        long performedCount = observations.stream().filter(ObservationEntity::isActionPerformed).count();
        BigDecimal compliance = BigDecimal.valueOf(performedCount)
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        return new ObservationStatisticsResponse(count, avg, compliance);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
