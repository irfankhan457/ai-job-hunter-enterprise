package com.aijobhunter.resumeoptimizer.domain.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ResumeOptimizationReport {

    private UUID optimizationId;
    private UUID profileId;
    private UUID jobId;
    private int versionNumber;
    private UUID parentOptimizationId;
    private OptimizationStatus status = OptimizationStatus.SUCCEEDED;
    private double scoreBefore;
    private double scoreAfter;
    private double keywordCoverageBefore;
    private double keywordCoverageAfter;
    private OptimizedResume originalSnapshot;
    private OptimizedResume optimizedResume;
    private ChangeReport changeReport = new ChangeReport();
    private final List<String> recommendations = new ArrayList<>();
    private final List<String> missingKeywords = new ArrayList<>();
    private String explanation;
    private String promptName;
    private String promptVersion;
    private String aiProvider;
    private ExportFormat exportFormat = ExportFormat.MARKDOWN;
    private String exportPayload;
    private final Map<String, Object> metrics = new LinkedHashMap<>();
    private final List<String> auditTrail = new ArrayList<>();
    private long durationMs;

    public UUID getOptimizationId() {
        return optimizationId;
    }

    public void setOptimizationId(UUID optimizationId) {
        this.optimizationId = optimizationId;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public void setProfileId(UUID profileId) {
        this.profileId = profileId;
    }

    public UUID getJobId() {
        return jobId;
    }

    public void setJobId(UUID jobId) {
        this.jobId = jobId;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(int versionNumber) {
        this.versionNumber = versionNumber;
    }

    public UUID getParentOptimizationId() {
        return parentOptimizationId;
    }

    public void setParentOptimizationId(UUID parentOptimizationId) {
        this.parentOptimizationId = parentOptimizationId;
    }

    public OptimizationStatus getStatus() {
        return status;
    }

    public void setStatus(OptimizationStatus status) {
        this.status = status;
    }

    public double getScoreBefore() {
        return scoreBefore;
    }

    public void setScoreBefore(double scoreBefore) {
        this.scoreBefore = scoreBefore;
    }

    public double getScoreAfter() {
        return scoreAfter;
    }

    public void setScoreAfter(double scoreAfter) {
        this.scoreAfter = scoreAfter;
    }

    public double getKeywordCoverageBefore() {
        return keywordCoverageBefore;
    }

    public void setKeywordCoverageBefore(double keywordCoverageBefore) {
        this.keywordCoverageBefore = keywordCoverageBefore;
    }

    public double getKeywordCoverageAfter() {
        return keywordCoverageAfter;
    }

    public void setKeywordCoverageAfter(double keywordCoverageAfter) {
        this.keywordCoverageAfter = keywordCoverageAfter;
    }

    public OptimizedResume getOriginalSnapshot() {
        return originalSnapshot;
    }

    public void setOriginalSnapshot(OptimizedResume originalSnapshot) {
        this.originalSnapshot = originalSnapshot;
    }

    public OptimizedResume getOptimizedResume() {
        return optimizedResume;
    }

    public void setOptimizedResume(OptimizedResume optimizedResume) {
        this.optimizedResume = optimizedResume;
    }

    public ChangeReport getChangeReport() {
        return changeReport;
    }

    public void setChangeReport(ChangeReport changeReport) {
        this.changeReport = changeReport;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public List<String> getMissingKeywords() {
        return missingKeywords;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getPromptName() {
        return promptName;
    }

    public void setPromptName(String promptName) {
        this.promptName = promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public void setPromptVersion(String promptVersion) {
        this.promptVersion = promptVersion;
    }

    public String getAiProvider() {
        return aiProvider;
    }

    public void setAiProvider(String aiProvider) {
        this.aiProvider = aiProvider;
    }

    public ExportFormat getExportFormat() {
        return exportFormat;
    }

    public void setExportFormat(ExportFormat exportFormat) {
        this.exportFormat = exportFormat;
    }

    public String getExportPayload() {
        return exportPayload;
    }

    public void setExportPayload(String exportPayload) {
        this.exportPayload = exportPayload;
    }

    public Map<String, Object> getMetrics() {
        return metrics;
    }

    public List<String> getAuditTrail() {
        return auditTrail;
    }

    public void audit(String event) {
        if (event != null && !event.isBlank()) {
            auditTrail.add(event);
        }
    }

    public long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }

    public double scoreDelta() {
        return scoreAfter - scoreBefore;
    }
}
