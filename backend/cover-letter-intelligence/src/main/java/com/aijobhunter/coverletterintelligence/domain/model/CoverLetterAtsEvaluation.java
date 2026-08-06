package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "ClCoverLetterAtsEvaluation")
@Table(name = "cl_ats_evaluations")
public class CoverLetterAtsEvaluation extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "version_id", nullable = false)
    private UUID versionId;

    @Column(name = "overall_ats_score", nullable = false)
    private double overallAtsScore;

    @Column(name = "keyword_density")
    private Double keywordDensity;

    @Column(name = "section_completeness")
    private Double sectionCompleteness;

    @Column(name = "formatting_quality")
    private Double formattingQuality;

    @Column(name = "readability")
    private Double readability;

    @Column(name = "length_score")
    private Double lengthScore;

    @Column(name = "action_verbs_score")
    private Double actionVerbsScore;

    @Column(name = "duplicate_wording_score")
    private Double duplicateWordingScore;

    @Column(name = "job_alignment")
    private Double jobAlignment;

    @Column(name = "company_alignment")
    private Double companyAlignment;

    @Column(name = "grammar_score")
    private Double grammarScore;

    @Column(name = "tone_score")
    private Double toneScore;

    @Column(name = "missing_keywords_json", columnDefinition = "text")
    private String missingKeywordsJson;

    @Column(name = "metrics_json", columnDefinition = "text")
    private String metricsJson;

    @Column(name = "ai_explanation", columnDefinition = "text")
    private String aiExplanation;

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

    @Column
    private Double confidence;

    protected CoverLetterAtsEvaluation() {
    }

    public CoverLetterAtsEvaluation(
            UUID id, UUID tenantId, UUID workspaceId, UUID versionId, double overallAtsScore) {
        if (tenantId == null || workspaceId == null || versionId == null) {
            throw new IllegalArgumentException("tenantId, workspaceId and versionId are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.versionId = versionId;
        this.overallAtsScore = clamp(overallAtsScore);
    }

    public void applyScores(
            Double keywordDensity,
            Double sectionCompleteness,
            Double formattingQuality,
            Double readability,
            Double lengthScore,
            Double actionVerbsScore,
            Double duplicateWordingScore,
            Double jobAlignment,
            Double companyAlignment,
            Double grammarScore,
            Double toneScore) {
        this.keywordDensity = keywordDensity;
        this.sectionCompleteness = sectionCompleteness;
        this.formattingQuality = formattingQuality;
        this.readability = readability;
        this.lengthScore = lengthScore;
        this.actionVerbsScore = actionVerbsScore;
        this.duplicateWordingScore = duplicateWordingScore;
        this.jobAlignment = jobAlignment;
        this.companyAlignment = companyAlignment;
        this.grammarScore = grammarScore;
        this.toneScore = toneScore;
    }

    public void applyPayloads(String missingKeywordsJson, String metricsJson) {
        this.missingKeywordsJson = missingKeywordsJson;
        this.metricsJson = metricsJson;
    }

    public void applyAiExplanation(
            String aiExplanation,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            Integer tokensUsed,
            Double confidence) {
        this.aiExplanation = aiExplanation;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.providerId = providerId;
        this.requestId = requestId;
        this.tokensUsed = tokensUsed;
        this.confidence = confidence;
    }

    private static double clamp(double v) {
        if (v < 0) {
            return 0;
        }
        if (v > 100) {
            return 100;
        }
        return v;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getVersionId() {
        return versionId;
    }

    public double getOverallAtsScore() {
        return overallAtsScore;
    }

    public Double getKeywordDensity() {
        return keywordDensity;
    }

    public Double getSectionCompleteness() {
        return sectionCompleteness;
    }

    public Double getFormattingQuality() {
        return formattingQuality;
    }

    public Double getReadability() {
        return readability;
    }

    public Double getLengthScore() {
        return lengthScore;
    }

    public Double getActionVerbsScore() {
        return actionVerbsScore;
    }

    public Double getDuplicateWordingScore() {
        return duplicateWordingScore;
    }

    public Double getJobAlignment() {
        return jobAlignment;
    }

    public Double getCompanyAlignment() {
        return companyAlignment;
    }

    public Double getGrammarScore() {
        return grammarScore;
    }

    public Double getToneScore() {
        return toneScore;
    }

    public String getMissingKeywordsJson() {
        return missingKeywordsJson;
    }

    public String getMetricsJson() {
        return metricsJson;
    }

    public String getAiExplanation() {
        return aiExplanation;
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

    public Double getConfidence() {
        return confidence;
    }
}
