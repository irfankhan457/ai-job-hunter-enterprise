package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Record of a single AI (or deterministic) generation attempt for a workspace.
 */
@Entity(name = "ClCoverLetterGeneration")
@Table(name = "cl_generations")
public class CoverLetterGeneration extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private GenerationStatus status;

    @Column(name = "template_id")
    private UUID templateId;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "provider_id", length = 64)
    private String providerId;

    @Column(name = "request_id", length = 64)
    private String requestId;

    @Column(name = "tokens_used")
    private Integer tokensUsed;

    @Column(name = "result_version_id")
    private UUID resultVersionId;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected CoverLetterGeneration() {
    }

    public CoverLetterGeneration(UUID id, UUID tenantId, UUID workspaceId) {
        if (tenantId == null || workspaceId == null) {
            throw new IllegalArgumentException("tenantId and workspaceId are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.status = GenerationStatus.PENDING;
        this.startedAt = Instant.now();
    }

    public void markRunning(String promptName, String promptVersion, UUID templateId) {
        this.status = GenerationStatus.RUNNING;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.templateId = templateId;
        this.startedAt = Instant.now();
    }

    public void markSucceeded(UUID resultVersionId, String providerId, String requestId, Integer tokensUsed) {
        if (resultVersionId == null) {
            throw ApiException.badRequest("resultVersionId is required");
        }
        this.status = GenerationStatus.SUCCEEDED;
        this.resultVersionId = resultVersionId;
        this.providerId = providerId;
        this.requestId = requestId;
        this.tokensUsed = tokensUsed;
        this.completedAt = Instant.now();
    }

    public void markFailed(String errorMessage, String providerId, String requestId) {
        this.status = GenerationStatus.FAILED;
        this.errorMessage = errorMessage;
        this.providerId = providerId;
        this.requestId = requestId;
        this.completedAt = Instant.now();
    }

    public void markPartial(UUID resultVersionId, String errorMessage, String providerId, String requestId) {
        this.status = GenerationStatus.PARTIAL;
        this.resultVersionId = resultVersionId;
        this.errorMessage = errorMessage;
        this.providerId = providerId;
        this.requestId = requestId;
        this.completedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public GenerationStatus getStatus() {
        return status;
    }

    public UUID getTemplateId() {
        return templateId;
    }

    public String getPromptName() {
        return promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public String getProviderId() {
        return providerId;
    }

    public String getRequestId() {
        return requestId;
    }

    public Integer getTokensUsed() {
        return tokensUsed;
    }

    public UUID getResultVersionId() {
        return resultVersionId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
