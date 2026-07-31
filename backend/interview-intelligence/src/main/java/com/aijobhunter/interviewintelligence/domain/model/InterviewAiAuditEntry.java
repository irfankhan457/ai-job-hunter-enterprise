package com.aijobhunter.interviewintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "IiInterviewAiAuditEntry")
@Table(name = "ii_ai_audit")
public class InterviewAiAuditEntry {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "workspace_id")
    private UUID workspaceId;

    @Column(name = "session_id")
    private UUID sessionId;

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

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected InterviewAiAuditEntry() {
    }

    public InterviewAiAuditEntry(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            UUID sessionId,
            String action,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String detail) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.workspaceId = workspaceId;
        this.sessionId = sessionId;
        this.action = action;
        this.providerId = providerId;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.requestId = requestId;
        this.tokensUsed = tokensUsed;
        this.detail = detail;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public String getAction() {
        return action;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
