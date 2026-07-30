package com.aijobhunter.candidateintelligence.application.mapper;

import com.aijobhunter.candidateintelligence.application.dto.CandidateIntelligenceDtos.AnalysisResponse;
import com.aijobhunter.candidateintelligence.application.dto.CandidateIntelligenceDtos.TimelineDto;
import com.aijobhunter.candidateintelligence.domain.model.CandidateIntelligenceReport;
import com.aijobhunter.candidateintelligence.domain.model.IntelligenceAnalysisRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class IntelligenceReportMapper {

    private final ObjectMapper objectMapper;

    public IntelligenceReportMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public AnalysisResponse toResponse(CandidateIntelligenceReport r, long durationMs, Instant createdAt) {
        return new AnalysisResponse(
                r.getAnalysisId(),
                r.getProfileId(),
                r.getStatus(),
                r.getPrimaryDomain(),
                r.getPrimaryRole(),
                r.getSeniority(),
                r.getSpecialization(),
                List.copyOf(r.getNormalizedSkills()),
                List.copyOf(r.getDuplicateSkillsRemoved()),
                mapCopy(r.getTechnologyTaxonomy()),
                mapCopy(r.getTechnicalStackGroups()),
                List.copyOf(r.getMissingSkills()),
                r.getCandidateSummary(),
                r.getCareerTimeline().stream()
                        .map(t -> new TimelineDto(t.title(), t.organization(), t.period(), t.detail()))
                        .toList(),
                r.getCareerStrengthScore(),
                r.getProfileQualityScore(),
                r.getResumeCompletenessScore(),
                List.copyOf(r.getWeaknesses()),
                List.copyOf(r.getRecommendedLearning()),
                List.copyOf(r.getAtsKeywords()),
                r.getAiExplanation(),
                r.getPromptName(),
                r.getPromptVersion(),
                r.getAiProvider(),
                List.copyOf(r.getAuditTrail()),
                durationMs,
                createdAt);
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "{}";
        }
    }

    public AnalysisResponse fromRecord(IntelligenceAnalysisRecord record) {
        try {
            AnalysisResponse stored = objectMapper.readValue(record.getReportJson(), AnalysisResponse.class);
            return new AnalysisResponse(
                    record.getId(),
                    record.getProfileId(),
                    record.getStatus(),
                    stored.primaryDomain(),
                    stored.primaryRole(),
                    stored.seniority(),
                    stored.specialization(),
                    stored.normalizedSkills(),
                    stored.duplicateSkillsRemoved(),
                    stored.technologyTaxonomy(),
                    stored.technicalStackGroups(),
                    stored.missingSkills(),
                    stored.candidateSummary(),
                    stored.careerTimeline(),
                    record.getCareerStrengthScore(),
                    record.getProfileQualityScore(),
                    record.getResumeCompleteness(),
                    stored.weaknesses(),
                    stored.recommendedLearning(),
                    stored.atsKeywords(),
                    record.getExplanation() != null ? record.getExplanation() : stored.aiExplanation(),
                    record.getPromptName(),
                    record.getPromptVersion(),
                    record.getAiProvider(),
                    stored.auditTrail(),
                    record.getDurationMs(),
                    record.getCreatedAt());
        } catch (Exception e) {
            throw new IllegalStateException("Corrupt analysis payload: " + record.getId(), e);
        }
    }

    private static java.util.Map<String, List<String>> mapCopy(java.util.Map<String, List<String>> in) {
        java.util.Map<String, List<String>> out = new java.util.LinkedHashMap<>();
        if (in != null) {
            in.forEach((k, v) -> out.put(k, List.copyOf(v)));
        }
        return out;
    }
}
