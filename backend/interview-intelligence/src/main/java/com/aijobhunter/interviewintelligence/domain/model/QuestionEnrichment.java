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
 * AI enrichment layered on a deterministic question. Does not replace {@link InterviewQuestion#getBody()}.
 */
@Entity(name = "IiQuestionEnrichment")
@Table(name = "ii_question_enrichments")
public class QuestionEnrichment extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "question_id", nullable = false, unique = true)
    private UUID questionId;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "improved_wording", columnDefinition = "text")
    private String improvedWording;

    @Column(name = "follow_ups_json", columnDefinition = "text")
    private String followUpsJson;

    @Column(name = "interview_hints_json", columnDefinition = "text")
    private String interviewHintsJson;

    @Column(name = "discussion_topics_json", columnDefinition = "text")
    private String discussionTopicsJson;

    @Column(name = "difficulty_explanation", columnDefinition = "text")
    private String difficultyExplanation;

    @Column(name = "question_intent", columnDefinition = "text")
    private String questionIntent;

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

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    protected QuestionEnrichment() {
    }

    public QuestionEnrichment(
            UUID id,
            UUID tenantId,
            UUID questionId,
            UUID workspaceId,
            ConfidenceLevel confidence) {
        if (questionId == null || workspaceId == null) {
            throw new IllegalArgumentException("questionId and workspaceId are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.questionId = questionId;
        this.workspaceId = workspaceId;
        this.confidence = confidence == null ? ConfidenceLevel.UNKNOWN : confidence;
        this.generatedAt = Instant.now();
    }

    public void applyEnrichment(
            String improvedWording,
            String followUpsJson,
            String interviewHintsJson,
            String discussionTopicsJson,
            String difficultyExplanation,
            String questionIntent,
            ConfidenceLevel confidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            UUID auditId) {
        this.improvedWording = improvedWording;
        this.followUpsJson = followUpsJson;
        this.interviewHintsJson = interviewHintsJson;
        this.discussionTopicsJson = discussionTopicsJson;
        this.difficultyExplanation = difficultyExplanation;
        this.questionIntent = questionIntent;
        if (confidence != null) {
            this.confidence = confidence;
        }
        this.aiProvider = aiProvider;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.auditId = auditId;
        this.generatedAt = Instant.now();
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

    public String getImprovedWording() {
        return improvedWording;
    }

    public String getFollowUpsJson() {
        return followUpsJson;
    }

    public String getInterviewHintsJson() {
        return interviewHintsJson;
    }

    public String getDiscussionTopicsJson() {
        return discussionTopicsJson;
    }

    public String getDifficultyExplanation() {
        return difficultyExplanation;
    }

    public String getQuestionIntent() {
        return questionIntent;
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
