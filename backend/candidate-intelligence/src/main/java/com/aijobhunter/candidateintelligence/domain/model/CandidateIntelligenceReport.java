package com.aijobhunter.candidateintelligence.domain.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Full intelligent career understanding report for a candidate profile.
 */
public final class CandidateIntelligenceReport {

    private UUID analysisId;
    private UUID profileId;
    private AnalysisStatus status = AnalysisStatus.SUCCEEDED;

    // Skill intelligence
    private final List<String> normalizedSkills = new ArrayList<>();
    private final List<String> duplicateSkillsRemoved = new ArrayList<>();
    private final Map<String, List<String>> technologyTaxonomy = new LinkedHashMap<>();
    private final Map<String, List<String>> technicalStackGroups = new LinkedHashMap<>();
    private final List<String> missingSkills = new ArrayList<>();

    // Classification
    private CareerDomain primaryDomain = CareerDomain.GENERAL;
    private RoleFamily primaryRole = RoleFamily.OTHER;
    private SeniorityBand seniority = SeniorityBand.MID;
    private String specialization;

    // Narrative
    private String candidateSummary;
    private final List<TimelineEntry> careerTimeline = new ArrayList<>();

    // Scores & analysis
    private double careerStrengthScore;
    private double profileQualityScore;
    private double resumeCompletenessScore;
    private final List<String> weaknesses = new ArrayList<>();
    private final List<String> recommendedLearning = new ArrayList<>();
    private final List<String> atsKeywords = new ArrayList<>();

    // AI
    private String aiExplanation;
    private String promptName;
    private String promptVersion;
    private String aiProvider;
    private final List<String> auditTrail = new ArrayList<>();

    public record TimelineEntry(String title, String organization, String period, String detail) {
    }

    public UUID getAnalysisId() {
        return analysisId;
    }

    public void setAnalysisId(UUID analysisId) {
        this.analysisId = analysisId;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public void setProfileId(UUID profileId) {
        this.profileId = profileId;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public void setStatus(AnalysisStatus status) {
        this.status = status;
    }

    public List<String> getNormalizedSkills() {
        return normalizedSkills;
    }

    public List<String> getDuplicateSkillsRemoved() {
        return duplicateSkillsRemoved;
    }

    public Map<String, List<String>> getTechnologyTaxonomy() {
        return technologyTaxonomy;
    }

    public Map<String, List<String>> getTechnicalStackGroups() {
        return technicalStackGroups;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public CareerDomain getPrimaryDomain() {
        return primaryDomain;
    }

    public void setPrimaryDomain(CareerDomain primaryDomain) {
        this.primaryDomain = primaryDomain;
    }

    public RoleFamily getPrimaryRole() {
        return primaryRole;
    }

    public void setPrimaryRole(RoleFamily primaryRole) {
        this.primaryRole = primaryRole;
    }

    public SeniorityBand getSeniority() {
        return seniority;
    }

    public void setSeniority(SeniorityBand seniority) {
        this.seniority = seniority;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getCandidateSummary() {
        return candidateSummary;
    }

    public void setCandidateSummary(String candidateSummary) {
        this.candidateSummary = candidateSummary;
    }

    public List<TimelineEntry> getCareerTimeline() {
        return careerTimeline;
    }

    public double getCareerStrengthScore() {
        return careerStrengthScore;
    }

    public void setCareerStrengthScore(double careerStrengthScore) {
        this.careerStrengthScore = careerStrengthScore;
    }

    public double getProfileQualityScore() {
        return profileQualityScore;
    }

    public void setProfileQualityScore(double profileQualityScore) {
        this.profileQualityScore = profileQualityScore;
    }

    public double getResumeCompletenessScore() {
        return resumeCompletenessScore;
    }

    public void setResumeCompletenessScore(double resumeCompletenessScore) {
        this.resumeCompletenessScore = resumeCompletenessScore;
    }

    public List<String> getWeaknesses() {
        return weaknesses;
    }

    public List<String> getRecommendedLearning() {
        return recommendedLearning;
    }

    public List<String> getAtsKeywords() {
        return atsKeywords;
    }

    public String getAiExplanation() {
        return aiExplanation;
    }

    public void setAiExplanation(String aiExplanation) {
        this.aiExplanation = aiExplanation;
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

    public List<String> getAuditTrail() {
        return auditTrail;
    }

    public void audit(String event) {
        if (event != null && !event.isBlank()) {
            auditTrail.add(event);
        }
    }
}
