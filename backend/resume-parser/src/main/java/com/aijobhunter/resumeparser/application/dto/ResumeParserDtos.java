package com.aijobhunter.resumeparser.application.dto;

import com.aijobhunter.resumeparser.domain.model.ParseStatus;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ResumeParserDtos {

    private ResumeParserDtos() {
    }

    public record ParseResponse(
            UUID parseId,
            UUID documentId,
            ParseStatus status,
            double confidenceScore,
            List<String> warnings,
            Map<String, Object> parsingMetadata,
            CandidateResumeDto resume,
            UUID profileId,
            Instant completedAt) {
    }

    public record CandidateResumeDto(
            String fullName,
            String email,
            String phone,
            String location,
            String linkedIn,
            String github,
            String portfolio,
            String summary,
            Set<String> skills,
            Set<String> technicalSkills,
            Set<String> softSkills,
            List<ExperienceDto> experience,
            List<EducationDto> education,
            List<String> certifications,
            List<String> languages,
            List<ProjectDto> projects,
            List<String> awards,
            List<String> publications,
            List<String> patents,
            List<String> achievements) {
    }

    public record ExperienceDto(
            String company, String designation, String startDate, String endDate, String description) {
    }

    public record EducationDto(String institution, String degree, String field, String dates) {
    }

    public record ProjectDto(String name, String description, String technologies) {
    }
}
