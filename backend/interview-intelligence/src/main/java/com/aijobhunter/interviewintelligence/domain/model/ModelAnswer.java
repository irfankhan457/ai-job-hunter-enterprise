package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * AI model answer layered on a deterministic interview question.
 * Does not replace {@link InterviewQuestion#getBody()} or enrichment rows.
 */
@Entity(name = "IiModelAnswer")
@Table(name = "ii_model_answers")
public class ModelAnswer extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "question_id", nullable = false, unique = true)
    private UUID questionId;

    @Column(name = "workspace_id")
    private UUID workspaceId;

    /** Key discussion points (JSON array). Stored in outline_json for V10 compatibility. */
    @Column(name = "outline_json", columnDefinition = "text")
    private String keyPointsJson;

    @Column(nullable = false, columnDefinition = "text")
    private String body;

    @Column(name = "why_good_json", columnDefinition = "text")
    private String whyGoodJson;

    @Column(name = "important_concepts_json", columnDefinition = "text")
    private String importantConceptsJson;

    @Column(name = "common_mistakes_json", columnDefinition = "text")
    private String commonMistakesJson;

    @Column(name = "follow_up_topics_json", columnDefinition = "text")
    private String followUpTopicsJson;

    @Column(name = "suggested_duration_sec")
    private Integer suggestedDurationSec;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ConfidenceLevel confidence;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "audit_id")
    private UUID auditId;

    @Column(name = "generated_at")
    private Instant generatedAt;

    protected ModelAnswer() {
    }

    public ModelAnswer(
            UUID id,
            UUID tenantId,
            UUID questionId,
            String body,
            ConfidenceLevel confidence) {
        this(id, tenantId, questionId, null, body, confidence);
    }

    public ModelAnswer(
            UUID id,
            UUID tenantId,
            UUID questionId,
            UUID workspaceId,
            String body,
            ConfidenceLevel confidence) {
        if (questionId == null || body == null || body.isBlank()) {
            throw new IllegalArgumentException("questionId and body are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.questionId = questionId;
        this.workspaceId = workspaceId;
        this.body = body.trim();
        this.confidence = confidence == null ? ConfidenceLevel.UNKNOWN : confidence;
        this.generatedAt = Instant.now();
    }

    /**
     * Replace model-answer content in place (regeneration). Question linkage is immutable.
     */
    public void applyModelAnswer(
            String body,
            String keyPointsJson,
            String importantConceptsJson,
            String commonMistakesJson,
            String followUpTopicsJson,
            Integer suggestedDurationSec,
            ConfidenceLevel confidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            UUID auditId) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("body is required");
        }
        this.body = body.trim();
        this.keyPointsJson = keyPointsJson;
        this.importantConceptsJson = importantConceptsJson;
        this.commonMistakesJson = commonMistakesJson;
        this.followUpTopicsJson = followUpTopicsJson;
        this.suggestedDurationSec = suggestedDurationSec;
        if (confidence != null) {
            this.confidence = confidence;
        }
        this.aiProvider = aiProvider;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.auditId = auditId;
        this.generatedAt = Instant.now();
    }

    public void setWorkspaceId(UUID workspaceId) {
        this.workspaceId = workspaceId;
    }

    /** @deprecated use {@link #applyModelAnswer} */
    @Deprecated
    public void setOutlineJson(String outlineJson) {
        this.keyPointsJson = outlineJson;
    }

    /** @deprecated use {@link #applyModelAnswer} */
    @Deprecated
    public void setWhyGoodJson(String whyGoodJson) {
        this.whyGoodJson = whyGoodJson;
    }

    public void setAiMetadata(String provider, String promptName, String promptVersion) {
        this.aiProvider = provider;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
    }

    public UUID getId() {
        return id;
    }

    public UUID getQuestionId() {
        return questionId;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getKeyPointsJson() {
        return keyPointsJson;
    }

    /** Backward-compatible alias for key discussion points. */
    public String getOutlineJson() {
        return keyPointsJson;
    }

    public String getBody() {
        return body;
    }

    public String getWhyGoodJson() {
        return whyGoodJson;
    }

    public String getImportantConceptsJson() {
        return importantConceptsJson;
    }

    public String getCommonMistakesJson() {
        return commonMistakesJson;
    }

    public String getFollowUpTopicsJson() {
        return followUpTopicsJson;
    }

    public Integer getSuggestedDurationSec() {
        return suggestedDurationSec;
    }

    public ConfidenceLevel getConfidence() {
        return confidence;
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
