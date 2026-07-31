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
 * User practice answer + AI critique. Never mutates question, enrichment, or model answer rows.
 */
@Entity(name = "IiPracticeAnswer")
@Table(name = "ii_practice_answers")
public class PracticeAnswer extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "question_id", nullable = false)
    private UUID questionId;

    @Column(name = "workspace_id")
    private UUID workspaceId;

    @Column(name = "author_user_id", nullable = false)
    private UUID authorUserId;

    @Column(name = "model_answer_id")
    private UUID modelAnswerId;

    @Column(name = "answer_text", nullable = false, columnDefinition = "text")
    private String answerText;

    @Column(name = "total_score")
    private Double totalScore;

    @Column(name = "technical_score")
    private Double technicalScore;

    @Column(name = "completeness_score")
    private Double completenessScore;

    @Column(name = "communication_score")
    private Double communicationScore;

    @Column(name = "evaluation_summary", columnDefinition = "text")
    private String evaluationSummary;

    @Column(name = "rubric_json", columnDefinition = "text")
    private String rubricJson;

    @Column(name = "strengths_json", columnDefinition = "text")
    private String strengthsJson;

    @Column(name = "weaknesses_json", columnDefinition = "text")
    private String weaknessesJson;

    @Column(name = "missing_concepts_json", columnDefinition = "text")
    private String missingConceptsJson;

    @Column(name = "suggestions_json", columnDefinition = "text")
    private String suggestionsJson;

    @Column(name = "follow_up_practice_json", columnDefinition = "text")
    private String followUpPracticeJson;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private ConfidenceLevel confidence;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "audit_id")
    private UUID auditId;

    @Column(name = "evaluated_at")
    private Instant evaluatedAt;

    protected PracticeAnswer() {
    }

    public PracticeAnswer(
            UUID id, UUID tenantId, UUID questionId, UUID authorUserId, String answerText) {
        this(id, tenantId, questionId, null, authorUserId, answerText);
    }

    public PracticeAnswer(
            UUID id,
            UUID tenantId,
            UUID questionId,
            UUID workspaceId,
            UUID authorUserId,
            String answerText) {
        if (questionId == null || authorUserId == null || answerText == null || answerText.isBlank()) {
            throw new IllegalArgumentException("questionId, authorUserId and answerText are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.questionId = questionId;
        this.workspaceId = workspaceId;
        this.authorUserId = authorUserId;
        this.answerText = answerText.trim();
    }

    public void applyCritique(
            double totalScore,
            Double technicalScore,
            Double completenessScore,
            Double communicationScore,
            String evaluationSummary,
            String rubricJson,
            String strengthsJson,
            String weaknessesJson,
            String missingConceptsJson,
            String suggestionsJson,
            String followUpPracticeJson,
            ConfidenceLevel confidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            UUID auditId,
            UUID modelAnswerId) {
        if (totalScore < 0 || totalScore > 100) {
            throw new IllegalArgumentException("score must be 0..100");
        }
        this.totalScore = totalScore;
        this.technicalScore = technicalScore;
        this.completenessScore = completenessScore;
        this.communicationScore = communicationScore;
        this.evaluationSummary = evaluationSummary;
        this.rubricJson = rubricJson;
        this.strengthsJson = strengthsJson;
        this.weaknessesJson = weaknessesJson;
        this.missingConceptsJson = missingConceptsJson;
        this.suggestionsJson = suggestionsJson;
        this.followUpPracticeJson = followUpPracticeJson;
        this.confidence = confidence == null ? ConfidenceLevel.UNKNOWN : confidence;
        this.aiProvider = aiProvider;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.auditId = auditId;
        if (modelAnswerId != null) {
            this.modelAnswerId = modelAnswerId;
        }
        this.evaluatedAt = Instant.now();
    }

    /** Legacy simple critique entry point. */
    public void applyCritique(double totalScore, String rubricJson) {
        applyCritique(
                totalScore,
                null,
                null,
                null,
                null,
                rubricJson,
                null,
                null,
                null,
                null,
                null,
                ConfidenceLevel.UNKNOWN,
                null,
                null,
                null,
                null,
                null);
    }

    public void setWorkspaceId(UUID workspaceId) {
        this.workspaceId = workspaceId;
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

    public UUID getAuthorUserId() {
        return authorUserId;
    }

    public UUID getModelAnswerId() {
        return modelAnswerId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public Double getTotalScore() {
        return totalScore;
    }

    public Double getTechnicalScore() {
        return technicalScore;
    }

    public Double getCompletenessScore() {
        return completenessScore;
    }

    public Double getCommunicationScore() {
        return communicationScore;
    }

    public String getEvaluationSummary() {
        return evaluationSummary;
    }

    public String getRubricJson() {
        return rubricJson;
    }

    public String getStrengthsJson() {
        return strengthsJson;
    }

    public String getWeaknessesJson() {
        return weaknessesJson;
    }

    public String getMissingConceptsJson() {
        return missingConceptsJson;
    }

    public String getSuggestionsJson() {
        return suggestionsJson;
    }

    public String getFollowUpPracticeJson() {
        return followUpPracticeJson;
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

    public Instant getEvaluatedAt() {
        return evaluatedAt;
    }

    public boolean isEvaluated() {
        return totalScore != null && evaluatedAt != null;
    }
}
