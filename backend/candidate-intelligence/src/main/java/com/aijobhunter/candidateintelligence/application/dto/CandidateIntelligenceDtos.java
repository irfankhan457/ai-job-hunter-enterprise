package com.aijobhunter.candidateintelligence.application.dto;

import com.aijobhunter.candidateintelligence.domain.model.AnalysisStatus;
import com.aijobhunter.candidateintelligence.domain.model.CareerDomain;
import com.aijobhunter.candidateintelligence.domain.model.RoleFamily;
import com.aijobhunter.candidateintelligence.domain.model.SeniorityBand;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CandidateIntelligenceDtos {

    private CandidateIntelligenceDtos() {
    }

    public record AnalysisResponse(
            UUID analysisId,
            UUID profileId,
            AnalysisStatus status,
            CareerDomain primaryDomain,
            RoleFamily primaryRole,
            SeniorityBand seniority,
            String specialization,
            List<String> normalizedSkills,
            List<String> duplicateSkillsRemoved,
            Map<String, List<String>> technologyTaxonomy,
            Map<String, List<String>> technicalStackGroups,
            List<String> missingSkills,
            String candidateSummary,
            List<TimelineDto> careerTimeline,
            double careerStrengthScore,
            double profileQualityScore,
            double resumeCompletenessScore,
            List<String> weaknesses,
            List<String> recommendedLearning,
            List<String> atsKeywords,
            String aiExplanation,
            String promptName,
            String promptVersion,
            String aiProvider,
            List<String> auditTrail,
            long durationMs,
            Instant createdAt) {
    }

    public record TimelineDto(String title, String organization, String period, String detail) {
    }
}
