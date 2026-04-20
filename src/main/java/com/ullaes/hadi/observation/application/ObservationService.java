package com.ullaes.hadi.observation.application;

import com.ullaes.hadi.common.error.BusinessRuleViolationException;
import com.ullaes.hadi.common.error.ConflictException;
import com.ullaes.hadi.common.error.NotFoundException;
import com.ullaes.hadi.common.util.EntityMapper;
import com.ullaes.hadi.cycle.application.CycleGuardService;
import com.ullaes.hadi.cycle.persistence.ExperimentCycleEntity;
import com.ullaes.hadi.event.application.CycleEventService;
import com.ullaes.hadi.event.domain.CycleEventType;
import com.ullaes.hadi.observation.api.dto.CreateObservationRequest;
import com.ullaes.hadi.observation.api.dto.ObservationResponse;
import com.ullaes.hadi.observation.api.dto.UpdateObservationRequest;
import com.ullaes.hadi.observation.persistence.ObservationEntity;
import com.ullaes.hadi.observation.persistence.ObservationStore;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ObservationService {

    private final ObservationStore observationRepository;
    private final CycleGuardService cycleGuardService;
    private final CycleEventService cycleEventService;

    public ObservationService(
        ObservationStore observationRepository,
        CycleGuardService cycleGuardService,
        CycleEventService cycleEventService
    ) {
        this.observationRepository = observationRepository;
        this.cycleGuardService = cycleGuardService;
        this.cycleEventService = cycleEventService;
    }

    @Transactional
    public ObservationResponse addObservation(UUID cycleId, CreateObservationRequest request) {
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleGuardService.ensureObservationMutable(cycle);
        validateObservationDate(cycle, request.observationDate());

        if (observationRepository.existsByCycleIdAndObservationDate(cycleId, request.observationDate())) {
            throw new ConflictException(
                "Observation for this date already exists",
                Map.of("cycleId", cycleId, "observationDate", request.observationDate())
            );
        }

        ObservationEntity entity = new ObservationEntity();
        entity.setCycleId(cycleId);
        entity.setObservationDate(request.observationDate());
        entity.setActionPerformed(request.actionPerformed());
        entity.setMetricValue(request.metricValue());
        entity.setNote(trimToNull(request.note()));

        ObservationEntity saved = observationRepository.save(entity);
        cycleEventService.recordEvent(
            cycleId,
            CycleEventType.OBSERVATION_ADDED,
            Map.of("observationId", saved.getId(), "observationDate", saved.getObservationDate())
        );
        return EntityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ObservationResponse> getObservations(UUID cycleId) {
        cycleGuardService.getCycleOrThrow(cycleId);
        return observationRepository.findByCycleIdOrderByObservationDateAsc(cycleId)
            .stream()
            .map(EntityMapper::toResponse)
            .toList();
    }

    @Transactional
    public ObservationResponse updateObservation(UUID cycleId, UUID observationId, UpdateObservationRequest request) {
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleGuardService.ensureObservationMutable(cycle);
        validateObservationDate(cycle, request.observationDate());

        ObservationEntity entity = observationRepository.findByIdAndCycleId(observationId, cycleId)
            .orElseThrow(() -> new NotFoundException(
                "Observation not found",
                Map.of("cycleId", cycleId, "observationId", observationId)
            ));

        boolean dateChanged = !entity.getObservationDate().equals(request.observationDate());
        if (dateChanged && observationRepository.existsByCycleIdAndObservationDate(cycleId, request.observationDate())) {
            throw new ConflictException(
                "Observation for this date already exists",
                Map.of("cycleId", cycleId, "observationDate", request.observationDate())
            );
        }

        entity.setObservationDate(request.observationDate());
        entity.setActionPerformed(request.actionPerformed());
        entity.setMetricValue(request.metricValue());
        entity.setNote(trimToNull(request.note()));

        ObservationEntity saved = observationRepository.save(entity);
        cycleEventService.recordEvent(
            cycleId,
            CycleEventType.OBSERVATION_UPDATED,
            Map.of("observationId", saved.getId(), "observationDate", saved.getObservationDate())
        );
        return EntityMapper.toResponse(saved);
    }

    @Transactional
    public void deleteObservation(UUID cycleId, UUID observationId) {
        ExperimentCycleEntity cycle = cycleGuardService.getCycleOrThrow(cycleId);
        cycleGuardService.ensureObservationMutable(cycle);

        ObservationEntity entity = observationRepository.findByIdAndCycleId(observationId, cycleId)
            .orElseThrow(() -> new NotFoundException(
                "Observation not found",
                Map.of("cycleId", cycleId, "observationId", observationId)
            ));
        observationRepository.delete(entity);
        cycleEventService.recordEvent(
            cycleId,
            CycleEventType.OBSERVATION_DELETED,
            Map.of("observationId", observationId)
        );
    }

    private void validateObservationDate(ExperimentCycleEntity cycle, LocalDate observationDate) {
        if (cycle.getStartedAt() == null) {
            throw new BusinessRuleViolationException(
                "Cycle start date is missing",
                Map.of("cycleId", cycle.getId())
            );
        }
        LocalDate startDate = cycle.getStartedAt().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate now = LocalDate.now(ZoneOffset.UTC);
        if (observationDate.isBefore(startDate) || observationDate.isAfter(now)) {
            throw new BusinessRuleViolationException(
                "Observation date must be between cycle start date and current date",
                Map.of("startDate", startDate, "observationDate", observationDate, "currentDate", now)
            );
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
