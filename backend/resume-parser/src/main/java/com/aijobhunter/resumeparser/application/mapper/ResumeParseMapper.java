package com.aijobhunter.resumeparser.application.mapper;

import com.aijobhunter.resumeparser.application.dto.ResumeParserDtos.CandidateResumeDto;
import com.aijobhunter.resumeparser.application.dto.ResumeParserDtos.EducationDto;
import com.aijobhunter.resumeparser.application.dto.ResumeParserDtos.ExperienceDto;
import com.aijobhunter.resumeparser.application.dto.ResumeParserDtos.ParseResponse;
import com.aijobhunter.resumeparser.application.dto.ResumeParserDtos.ProjectDto;
import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel;
import com.aijobhunter.resumeparser.domain.model.ResumeParseResult;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ResumeParseMapper {

    private final ObjectMapper objectMapper;

    public ResumeParseMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ParseResponse toResponse(ResumeParseResult result, UUID profileId) {
        return new ParseResponse(
                result.parseId(),
                result.documentId(),
                result.status(),
                result.confidenceScore(),
                result.warnings(),
                result.parsingMetadata(),
                toDto(result.resume()),
                profileId,
                result.completedAt());
    }

    public CandidateResumeDto toDto(CandidateResumeModel m) {
        return new CandidateResumeDto(
                m.getFullName(),
                m.getEmail(),
                m.getPhone(),
                m.getLocation(),
                m.getLinkedIn(),
                m.getGithub(),
                m.getPortfolio(),
                m.getSummary(),
                m.getSkills(),
                m.getTechnicalSkills(),
                m.getSoftSkills(),
                m.getExperience().stream()
                        .map(e -> new ExperienceDto(
                                e.company(), e.designation(), e.startDate(), e.endDate(), e.description()))
                        .toList(),
                m.getEducation().stream()
                        .map(e -> new EducationDto(e.institution(), e.degree(), e.field(), e.dates()))
                        .toList(),
                m.getCertifications(),
                m.getLanguages(),
                m.getProjects().stream()
                        .map(p -> new ProjectDto(p.name(), p.description(), p.technologies()))
                        .toList(),
                m.getAwards(),
                m.getPublications(),
                m.getPatents(),
                m.getAchievements());
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "{}";
        }
    }

    public List<String> warningsFromJson(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            return List.of();
        }
    }

    public Map<String, Object> mapFromJson(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            return Map.of();
        }
    }

    public CandidateResumeDto resumeFromJson(String json) {
        try {
            return objectMapper.readValue(json, CandidateResumeDto.class);
        } catch (Exception e) {
            return toDto(new CandidateResumeModel());
        }
    }
}
