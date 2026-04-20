package com.ullaes.hadi.analysis.application;

import com.ullaes.hadi.analysis.api.dto.AnalysisResponse;
import com.ullaes.hadi.analysis.persistence.AnalysisResultStore;
import com.ullaes.hadi.common.error.NotFoundException;
import com.ullaes.hadi.common.util.EntityMapper;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalysisService {

    private final AnalysisResultStore analysisResultRepository;

    public AnalysisService(AnalysisResultStore analysisResultRepository) {
        this.analysisResultRepository = analysisResultRepository;
    }

    @Transactional(readOnly = true)
    public AnalysisResponse getAnalysis(UUID cycleId) {
        return analysisResultRepository.findByCycleId(cycleId)
            .map(EntityMapper::toResponse)
            .orElseThrow(() -> new NotFoundException("Analysis result not found", Map.of("cycleId", cycleId)));
    }
}
