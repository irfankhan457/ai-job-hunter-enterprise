package com.aijobhunter.jobintelligence.application.mapper;

import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.JobResponse;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.MatchResponse;
import com.aijobhunter.jobintelligence.domain.model.JobMatch;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JobIntelligenceMapper {

    private final ObjectMapper objectMapper;

    public JobIntelligenceMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JobResponse toJobResponse(JobPosting job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getDescription(),
                job.getApplyUrl(),
                job.getExternalId(),
                job.getNormalizedTitle(),
                readList(job.getSkillsJson()),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getSalaryCurrency(),
                job.getExperienceYearsMin(),
                job.getExperienceYearsMax(),
                job.isRemoteAllowed(),
                job.isVisaSponsorship(),
                job.getSeniority(),
                job.getJobFamily(),
                job.getClassificationJson(),
                job.getContentHash(),
                job.getDuplicateOfJobId(),
                job.getDuplicateOfJobId() != null,
                job.getAiProvider(),
                job.getPromptName(),
                job.getPromptVersion(),
                job.getCreatedAt());
    }

    public MatchResponse toMatchResponse(JobMatch match, JobPosting job) {
        return new MatchResponse(
                match.getId(),
                match.getProfileId(),
                match.getJobId(),
                job == null ? null : job.getTitle(),
                job == null ? null : job.getCompany(),
                match.getMatchScore(),
                match.getPriorityScore(),
                match.getInterviewProbability(),
                match.getRankPosition(),
                readList(match.getMissingSkillsJson()),
                readList(match.getRecommendedLearningJson()),
                match.getExplanation(),
                match.getExplanationAi(),
                readMap(match.getBreakdownJson()),
                match.getAiProvider());
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "[]";
        }
    }

    public List<String> readList(String json) {
        try {
            if (json == null || json.isBlank()) {
                return List.of();
            }
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            return List.of();
        }
    }

    public Map<String, Double> readMap(String json) {
        try {
            if (json == null || json.isBlank()) {
                return Map.of();
            }
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            return Map.of();
        }
    }
}
