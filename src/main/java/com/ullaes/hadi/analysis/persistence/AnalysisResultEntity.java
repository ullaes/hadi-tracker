package com.ullaes.hadi.analysis.persistence;

import com.ullaes.hadi.analysis.domain.Verdict;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "analysis_result")
public class AnalysisResultEntity {

    @Id
    private UUID id;

    @Column(name = "cycle_id", nullable = false, unique = true)
    private UUID cycleId;

    @Column(name = "observations_count", nullable = false)
    private Integer observationsCount;

    @Column(name = "compliance_rate_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal complianceRatePercent;

    @Column(name = "baseline_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal baselineValue;

    @Column(name = "actual_average_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal actualAverageValue;

    @Column(name = "delta_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal deltaValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Verdict verdict;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reasoning;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getCycleId() {
        return cycleId;
    }

    public void setCycleId(UUID cycleId) {
        this.cycleId = cycleId;
    }

    public Integer getObservationsCount() {
        return observationsCount;
    }

    public void setObservationsCount(Integer observationsCount) {
        this.observationsCount = observationsCount;
    }

    public BigDecimal getComplianceRatePercent() {
        return complianceRatePercent;
    }

    public void setComplianceRatePercent(BigDecimal complianceRatePercent) {
        this.complianceRatePercent = complianceRatePercent;
    }

    public BigDecimal getBaselineValue() {
        return baselineValue;
    }

    public void setBaselineValue(BigDecimal baselineValue) {
        this.baselineValue = baselineValue;
    }

    public BigDecimal getActualAverageValue() {
        return actualAverageValue;
    }

    public void setActualAverageValue(BigDecimal actualAverageValue) {
        this.actualAverageValue = actualAverageValue;
    }

    public BigDecimal getDeltaValue() {
        return deltaValue;
    }

    public void setDeltaValue(BigDecimal deltaValue) {
        this.deltaValue = deltaValue;
    }

    public Verdict getVerdict() {
        return verdict;
    }

    public void setVerdict(Verdict verdict) {
        this.verdict = verdict;
    }

    public String getReasoning() {
        return reasoning;
    }

    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
