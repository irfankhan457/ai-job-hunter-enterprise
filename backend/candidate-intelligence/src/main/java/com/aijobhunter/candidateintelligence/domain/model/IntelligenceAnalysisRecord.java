package com.aijobhunter.candidateintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "ci_analyses")
public class IntelligenceAnalysisRecord extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AnalysisStatus status;

    @Column(name = "primary_domain", length = 80)
    private String primaryDomain;

    @Column(name = "primary_role", length = 120)
    private String primaryRole;

    @Column(length = 32)
    private String seniority;

    @Column(length = 120)
    private String specialization;

    @Column(name = "career_strength_score", nullable = false)
    private double careerStrengthScore;

    @Column(name = "profile_quality_score", nullable = false)
    private double profileQualityScore;

    @Column(name = "resume_completeness", nullable = false)
    private double resumeCompleteness;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "report_json", nullable = false, columnDefinition = "text")
    private String reportJson;

    @Column(columnDefinition = "text")
    private String explanation;

    @Column(name = "audit_json", columnDefinition = "text")
    private String auditJson;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    protected IntelligenceAnalysisRecord() {
    }

    public IntelligenceAnalysisRecord(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            UUID profileId,
            AnalysisStatus status,
            String primaryDomain,
            String primaryRole,
            String seniority,
            String specialization,
            double careerStrengthScore,
            double profileQualityScore,
            double resumeCompleteness,
            String promptName,
            String promptVersion,
            String aiProvider,
            String reportJson,
            String explanation,
            String auditJson,
            long durationMs) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.profileId = profileId;
        this.status = status;
        this.primaryDomain = primaryDomain;
        this.primaryRole = primaryRole;
        this.seniority = seniority;
        this.specialization = specialization;
        this.careerStrengthScore = careerStrengthScore;
        this.profileQualityScore = profileQualityScore;
        this.resumeCompleteness = resumeCompleteness;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.aiProvider = aiProvider;
        this.reportJson = reportJson;
        this.explanation = explanation;
        this.auditJson = auditJson;
        this.durationMs = durationMs;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public String getPrimaryDomain() {
        return primaryDomain;
    }

    public String getPrimaryRole() {
        return primaryRole;
    }

    public String getSeniority() {
        return seniority;
    }

    public String getSpecialization() {
        return specialization;
    }

    public double getCareerStrengthScore() {
        return careerStrengthScore;
    }

    public double getProfileQualityScore() {
        return profileQualityScore;
    }

    public double getResumeCompleteness() {
        return resumeCompleteness;
    }

    public String getPromptName() {
        return promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public String getAiProvider() {
        return aiProvider;
    }

    public String getReportJson() {
        return reportJson;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getAuditJson() {
        return auditJson;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
