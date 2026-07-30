package com.aijobhunter.resumeoptimizer.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "ro_optimizations")
public class ResumeOptimizationRecord extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "parent_optimization_id")
    private UUID parentOptimizationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OptimizationStatus status;

    @Column(name = "rolled_back", nullable = false)
    private boolean rolledBack;

    @Column(name = "score_before", nullable = false)
    private double scoreBefore;

    @Column(name = "score_after", nullable = false)
    private double scoreAfter;

    @Column(name = "score_delta", nullable = false)
    private double scoreDelta;

    @Column(name = "keyword_coverage_before", nullable = false)
    private double keywordCoverageBefore;

    @Column(name = "keyword_coverage_after", nullable = false)
    private double keywordCoverageAfter;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "original_snapshot_json", nullable = false, columnDefinition = "text")
    private String originalSnapshotJson;

    @Column(name = "optimized_resume_json", nullable = false, columnDefinition = "text")
    private String optimizedResumeJson;

    @Column(name = "change_report_json", nullable = false, columnDefinition = "text")
    private String changeReportJson;

    @Column(name = "recommendations_json", columnDefinition = "text")
    private String recommendationsJson;

    @Column(columnDefinition = "text")
    private String explanation;

    @Column(name = "export_format", length = 32)
    private String exportFormat;

    @Column(name = "export_payload", columnDefinition = "text")
    private String exportPayload;

    @Column(name = "metrics_json", columnDefinition = "text")
    private String metricsJson;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    protected ResumeOptimizationRecord() {
    }

    public ResumeOptimizationRecord(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            UUID profileId,
            UUID jobId,
            int versionNumber,
            UUID parentOptimizationId,
            OptimizationStatus status,
            double scoreBefore,
            double scoreAfter,
            double keywordCoverageBefore,
            double keywordCoverageAfter,
            String promptName,
            String promptVersion,
            String aiProvider,
            String originalSnapshotJson,
            String optimizedResumeJson,
            String changeReportJson,
            String recommendationsJson,
            String explanation,
            String exportFormat,
            String exportPayload,
            String metricsJson,
            long durationMs) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.profileId = profileId;
        this.jobId = jobId;
        this.versionNumber = versionNumber;
        this.parentOptimizationId = parentOptimizationId;
        this.status = status;
        this.rolledBack = false;
        this.scoreBefore = scoreBefore;
        this.scoreAfter = scoreAfter;
        this.scoreDelta = scoreAfter - scoreBefore;
        this.keywordCoverageBefore = keywordCoverageBefore;
        this.keywordCoverageAfter = keywordCoverageAfter;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.aiProvider = aiProvider;
        this.originalSnapshotJson = originalSnapshotJson;
        this.optimizedResumeJson = optimizedResumeJson;
        this.changeReportJson = changeReportJson;
        this.recommendationsJson = recommendationsJson;
        this.explanation = explanation;
        this.exportFormat = exportFormat;
        this.exportPayload = exportPayload;
        this.metricsJson = metricsJson;
        this.durationMs = durationMs;
    }

    public void markRolledBack() {
        this.rolledBack = true;
        this.status = OptimizationStatus.ROLLED_BACK;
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

    public UUID getJobId() {
        return jobId;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public UUID getParentOptimizationId() {
        return parentOptimizationId;
    }

    public OptimizationStatus getStatus() {
        return status;
    }

    public boolean isRolledBack() {
        return rolledBack;
    }

    public double getScoreBefore() {
        return scoreBefore;
    }

    public double getScoreAfter() {
        return scoreAfter;
    }

    public double getScoreDelta() {
        return scoreDelta;
    }

    public double getKeywordCoverageBefore() {
        return keywordCoverageBefore;
    }

    public double getKeywordCoverageAfter() {
        return keywordCoverageAfter;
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

    public String getOriginalSnapshotJson() {
        return originalSnapshotJson;
    }

    public String getOptimizedResumeJson() {
        return optimizedResumeJson;
    }

    public String getChangeReportJson() {
        return changeReportJson;
    }

    public String getRecommendationsJson() {
        return recommendationsJson;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getExportFormat() {
        return exportFormat;
    }

    public String getExportPayload() {
        return exportPayload;
    }

    public String getMetricsJson() {
        return metricsJson;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
