package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "IiReadinessSnapshot")
@Table(name = "ii_readiness_snapshots")
public class ReadinessSnapshot extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "overall_score", nullable = false)
    private double overallScore;

    @Column(name = "breakdown_json", nullable = false, columnDefinition = "text")
    private String breakdownJson;

    @Column(columnDefinition = "text")
    private String explanation;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "audit_id")
    private UUID auditId;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    protected ReadinessSnapshot() {
    }

    public ReadinessSnapshot(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            double overallScore,
            String breakdownJson) {
        if (workspaceId == null || breakdownJson == null || breakdownJson.isBlank()) {
            throw new IllegalArgumentException("workspaceId and breakdownJson are required");
        }
        if (overallScore < 0 || overallScore > 100) {
            throw new IllegalArgumentException("overallScore must be 0..100");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.overallScore = overallScore;
        this.breakdownJson = breakdownJson;
        this.generatedAt = Instant.now();
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public void setAiMetadata(String provider, String promptName, String promptVersion, UUID auditId) {
        this.aiProvider = provider;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.auditId = auditId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public double getOverallScore() {
        return overallScore;
    }

    public String getBreakdownJson() {
        return breakdownJson;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getAiProvider() {
        return aiProvider;
    }

    public String getPromptName() {
        return promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public UUID getAuditId() {
        return auditId;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
