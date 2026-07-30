package com.aijobhunter.jobintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "JiJobMatch")
@Table(name = "ji_job_matches")
public class JobMatch extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(name = "match_score", nullable = false)
    private double matchScore;

    @Column(name = "priority_score", nullable = false)
    private double priorityScore;

    @Column(name = "interview_probability", nullable = false)
    private double interviewProbability;

    @Column(name = "rank_position", nullable = false)
    private int rankPosition;

    @Column(name = "missing_skills_json", columnDefinition = "text")
    private String missingSkillsJson;

    @Column(name = "recommended_learning_json", columnDefinition = "text")
    private String recommendedLearningJson;

    @Column(columnDefinition = "text")
    private String explanation;

    @Column(name = "explanation_ai", columnDefinition = "text")
    private String explanationAi;

    @Column(name = "breakdown_json", columnDefinition = "text")
    private String breakdownJson;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    protected JobMatch() {
    }

    public JobMatch(
            UUID id,
            UUID tenantId,
            UUID profileId,
            UUID jobId,
            double matchScore,
            double priorityScore,
            double interviewProbability,
            int rankPosition) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.profileId = profileId;
        this.jobId = jobId;
        this.matchScore = matchScore;
        this.priorityScore = priorityScore;
        this.interviewProbability = interviewProbability;
        this.rankPosition = rankPosition;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public UUID getJobId() {
        return jobId;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public double getPriorityScore() {
        return priorityScore;
    }

    public double getInterviewProbability() {
        return interviewProbability;
    }

    public int getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(int rankPosition) {
        this.rankPosition = rankPosition;
    }

    public String getMissingSkillsJson() {
        return missingSkillsJson;
    }

    public void setMissingSkillsJson(String missingSkillsJson) {
        this.missingSkillsJson = missingSkillsJson;
    }

    public String getRecommendedLearningJson() {
        return recommendedLearningJson;
    }

    public void setRecommendedLearningJson(String recommendedLearningJson) {
        this.recommendedLearningJson = recommendedLearningJson;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getExplanationAi() {
        return explanationAi;
    }

    public void setExplanationAi(String explanationAi) {
        this.explanationAi = explanationAi;
    }

    public String getBreakdownJson() {
        return breakdownJson;
    }

    public void setBreakdownJson(String breakdownJson) {
        this.breakdownJson = breakdownJson;
    }

    public String getAiProvider() {
        return aiProvider;
    }

    public void setAiProvider(String aiProvider) {
        this.aiProvider = aiProvider;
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
}
