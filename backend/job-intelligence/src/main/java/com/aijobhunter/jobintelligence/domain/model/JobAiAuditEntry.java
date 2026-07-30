package com.aijobhunter.jobintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "JiJobAiAuditEntry")
@Table(name = "ji_ai_audit")
public class JobAiAuditEntry {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "job_id")
    private UUID jobId;

    @Column(name = "match_id")
    private UUID matchId;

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

    protected JobAiAuditEntry() {
    }

    public JobAiAuditEntry(
            UUID id,
            UUID tenantId,
            UUID jobId,
            UUID matchId,
            String action,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String detail) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.jobId = jobId;
        this.matchId = matchId;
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

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getJobId() {
        return jobId;
    }

    public UUID getMatchId() {
        return matchId;
    }

    public String getAction() {
        return action;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
