package com.ullaes.hadi.actionplan.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "action_plan")
public class ActionPlanEntity {

    @Id
    private UUID id;

    @Column(name = "cycle_id", nullable = false, unique = true)
    private UUID cycleId;

    @Column(name = "action_description", nullable = false, columnDefinition = "TEXT")
    private String actionDescription;

    @Column(name = "frequency_description", nullable = false, columnDefinition = "TEXT")
    private String frequencyDescription;

    @Column(name = "planned_duration_days", nullable = false)
    private Integer plannedDurationDays;

    @Column(name = "compliance_threshold_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal complianceThresholdPercent;

    @Column(name = "critical_failure_rule", columnDefinition = "TEXT")
    private String criticalFailureRule;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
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

    public String getActionDescription() {
        return actionDescription;
    }

    public void setActionDescription(String actionDescription) {
        this.actionDescription = actionDescription;
    }

    public String getFrequencyDescription() {
        return frequencyDescription;
    }

    public void setFrequencyDescription(String frequencyDescription) {
        this.frequencyDescription = frequencyDescription;
    }

    public Integer getPlannedDurationDays() {
        return plannedDurationDays;
    }

    public void setPlannedDurationDays(Integer plannedDurationDays) {
        this.plannedDurationDays = plannedDurationDays;
    }

    public BigDecimal getComplianceThresholdPercent() {
        return complianceThresholdPercent;
    }

    public void setComplianceThresholdPercent(BigDecimal complianceThresholdPercent) {
        this.complianceThresholdPercent = complianceThresholdPercent;
    }

    public String getCriticalFailureRule() {
        return criticalFailureRule;
    }

    public void setCriticalFailureRule(String criticalFailureRule) {
        this.criticalFailureRule = criticalFailureRule;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
