package com.aijobhunter.aicareercoach.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "CcCareerProgress")
@Table(name = "cc_progress")
public class CareerProgress extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "metric_key", nullable = false, length = 120)
    private String metricKey;

    @Column(name = "metric_value", nullable = false)
    private double metricValue;

    @Column(length = 32)
    private String unit;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    protected CareerProgress() {
    }

    public CareerProgress(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            String metricKey,
            double metricValue,
            String unit,
            Instant recordedAt) {
        if (tenantId == null || workspaceId == null) {
            throw new IllegalArgumentException("tenantId and workspaceId are required");
        }
        if (metricKey == null || metricKey.isBlank()) {
            throw ApiException.badRequest("metricKey is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.metricKey = metricKey.trim();
        this.metricValue = metricValue;
        this.unit = unit;
        this.recordedAt = recordedAt == null ? Instant.now() : recordedAt;
    }

    public void updateValue(double metricValue, String notes) {
        this.metricValue = metricValue;
        if (notes != null) {
            this.notes = notes;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getMetricKey() {
        return metricKey;
    }

    public double getMetricValue() {
        return metricValue;
    }

    public String getUnit() {
        return unit;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
