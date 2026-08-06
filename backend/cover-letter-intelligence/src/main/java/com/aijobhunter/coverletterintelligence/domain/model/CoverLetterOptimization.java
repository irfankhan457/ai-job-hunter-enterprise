package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/**
 * Persisted optimization / quality-scoring run for a cover letter workspace.
 */
@Entity(name = "ClCoverLetterOptimization")
@Table(name = "cl_optimizations")
public class CoverLetterOptimization extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "source_version_id", nullable = false)
    private UUID sourceVersionId;

    @Column(name = "result_version_id")
    private UUID resultVersionId;

    @Column(name = "compare_version_id")
    private UUID compareVersionId;

    @Column(name = "overall_quality", nullable = false)
    private double overallQuality;

    @Column(name = "job_alignment")
    private Double jobAlignment;

    @Column(name = "company_alignment")
    private Double companyAlignment;

    @Column(name = "skill_coverage")
    private Double skillCoverage;

    @Column(name = "keyword_coverage")
    private Double keywordCoverage;

    @Column(name = "ats_compatibility")
    private Double atsCompatibility;

    @Column(name = "readability")
    private Double readability;

    @Column(name = "professional_tone")
    private Double professionalTone;

    @Column(name = "length_score")
    private Double lengthScore;

    @Column(name = "grammar_confidence")
    private Double grammarConfidence;

    @Column(name = "improvement_score")
    private Double improvementScore;

    @Column(name = "quality_delta")
    private Double qualityDelta;

    @Column(name = "suggestions_json", columnDefinition = "text")
    private String suggestionsJson;

    @Column(name = "comparison_json", columnDefinition = "text")
    private String comparisonJson;

    @Column(name = "quality_scores_json", columnDefinition = "text")
    private String qualityScoresJson;

    @Column(length = 32)
    private String mode;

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

    protected CoverLetterOptimization() {
    }

    public CoverLetterOptimization(
            UUID id, UUID tenantId, UUID workspaceId, UUID sourceVersionId, double overallQuality) {
        if (tenantId == null || workspaceId == null || sourceVersionId == null) {
            throw new IllegalArgumentException("tenantId, workspaceId and sourceVersionId are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.sourceVersionId = sourceVersionId;
        this.overallQuality = clamp(overallQuality);
    }

    public void applyScores(
            Double jobAlignment,
            Double companyAlignment,
            Double skillCoverage,
            Double keywordCoverage,
            Double atsCompatibility,
            Double readability,
            Double professionalTone,
            Double lengthScore,
            Double grammarConfidence) {
        this.jobAlignment = jobAlignment;
        this.companyAlignment = companyAlignment;
        this.skillCoverage = skillCoverage;
        this.keywordCoverage = keywordCoverage;
        this.atsCompatibility = atsCompatibility;
        this.readability = readability;
        this.professionalTone = professionalTone;
        this.lengthScore = lengthScore;
        this.grammarConfidence = grammarConfidence;
    }

    public void applyComparison(UUID compareVersionId, Double improvementScore, Double qualityDelta) {
        this.compareVersionId = compareVersionId;
        this.improvementScore = improvementScore;
        this.qualityDelta = qualityDelta;
    }

    public void applyPayloads(String suggestionsJson, String comparisonJson, String qualityScoresJson) {
        this.suggestionsJson = suggestionsJson;
        this.comparisonJson = comparisonJson;
        this.qualityScoresJson = qualityScoresJson;
    }

    public void applyAiMetadata(
            String mode,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            Integer tokensUsed,
            Double confidence) {
        this.mode = mode;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.providerId = providerId;
        this.requestId = requestId;
        this.tokensUsed = tokensUsed;
        this.confidence = confidence;
    }

    public void linkResultVersion(UUID resultVersionId) {
        this.resultVersionId = resultVersionId;
    }

    public void setOverallQuality(double overallQuality) {
        this.overallQuality = clamp(overallQuality);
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

    public UUID getSourceVersionId() {
        return sourceVersionId;
    }

    public UUID getResultVersionId() {
        return resultVersionId;
    }

    public UUID getCompareVersionId() {
        return compareVersionId;
    }

    public double getOverallQuality() {
        return overallQuality;
    }

    public Double getJobAlignment() {
        return jobAlignment;
    }

    public Double getCompanyAlignment() {
        return companyAlignment;
    }

    public Double getSkillCoverage() {
        return skillCoverage;
    }

    public Double getKeywordCoverage() {
        return keywordCoverage;
    }

    public Double getAtsCompatibility() {
        return atsCompatibility;
    }

    public Double getReadability() {
        return readability;
    }

    public Double getProfessionalTone() {
        return professionalTone;
    }

    public Double getLengthScore() {
        return lengthScore;
    }

    public Double getGrammarConfidence() {
        return grammarConfidence;
    }

    public Double getImprovementScore() {
        return improvementScore;
    }

    public Double getQualityDelta() {
        return qualityDelta;
    }

    public String getSuggestionsJson() {
        return suggestionsJson;
    }

    public String getComparisonJson() {
        return comparisonJson;
    }

    public String getQualityScoresJson() {
        return qualityScoresJson;
    }

    public String getMode() {
        return mode;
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
