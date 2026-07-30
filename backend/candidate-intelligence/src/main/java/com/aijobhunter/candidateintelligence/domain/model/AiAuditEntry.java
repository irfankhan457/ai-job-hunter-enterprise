package com.aijobhunter.candidateintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ci_ai_audit")
public class AiAuditEntry {

    @Id
    private UUID id;

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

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

    protected AiAuditEntry() {
    }

    public AiAuditEntry(
            UUID id,
            UUID analysisId,
            UUID tenantId,
            String action,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String detail) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.analysisId = analysisId;
        this.tenantId = tenantId;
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

    public UUID getAnalysisId() {
        return analysisId;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getAction() {
        return action;
    }

    public String getProviderId() {
        return providerId;
    }

    public String getPromptName() {
        return promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public String getRequestId() {
        return requestId;
    }

    public Integer getTokensUsed() {
        return tokensUsed;
    }

    public String getDetail() {
        return detail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
