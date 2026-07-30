package com.aijobhunter.resumeoptimizer.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ro_ai_audit")
public class OptimizationAiAuditEntry {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "optimization_id", nullable = false)
    private UUID optimizationId;

    @Column(nullable = false, length = 64)
    private String action;

    @Column(name = "provider_id", length = 64)
    private String providerId;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "request_id", length = 64)
    private String requestId;

    @Column(name = "tokens_used")
    private Integer tokensUsed;

    @Column(columnDefinition = "text")
    private String detail;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OptimizationAiAuditEntry() {
    }

    public OptimizationAiAuditEntry(
            UUID id,
            UUID tenantId,
            UUID optimizationId,
            String action,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String detail) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.optimizationId = optimizationId;
        this.action = action;
        this.providerId = providerId;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.requestId = requestId;
        this.tokensUsed = tokensUsed;
        this.detail = detail;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOptimizationId() {
        return optimizationId;
    }

    public String getAction() {
        return action;
    }
}
