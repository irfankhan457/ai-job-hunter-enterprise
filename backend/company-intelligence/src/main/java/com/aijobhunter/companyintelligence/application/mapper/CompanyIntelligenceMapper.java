package com.aijobhunter.companyintelligence.application.mapper;

import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.AiInsightsResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CompanyResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CompanySummaryResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.NoteResponse;
import com.aijobhunter.companyintelligence.domain.model.CompanyNote;
import com.aijobhunter.companyintelligence.domain.model.CompanyProfile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CompanyIntelligenceMapper {

    private final ObjectMapper objectMapper;

    public CompanyIntelligenceMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public CompanyResponse toResponse(CompanyProfile c, boolean onWatchlist) {
        return new CompanyResponse(
                c.getId(),
                c.getName(),
                c.getDomain(),
                c.getIndustry(),
                c.getCompanySize(),
                c.getHeadquarters(),
                readList(c.getOfficeLocationsJson()),
                readList(c.getTechnologyStackJson()),
                readList(c.getHiringTrendsJson()),
                c.getHiringStatus(),
                c.getSalaryMin(),
                c.getSalaryMax(),
                c.getSalaryCurrency(),
                readList(c.getBenefitsJson()),
                c.getWorkModel(),
                c.isVisaSponsorship(),
                c.getInterviewDifficulty(),
                readList(c.getInterviewProcessJson()),
                c.getCultureNotes(),
                readList(c.getCultureThemesJson()),
                c.getWebsiteUrl(),
                c.getDescription(),
                c.getUserNotesSummary(),
                c.getAiSummary(),
                c.getAiRiskAssessment(),
                c.getAiHiringInsights(),
                c.getAiConfidence(),
                c.getAiProvider(),
                c.getPromptName(),
                c.getPromptVersion(),
                c.getAiGeneratedAt(),
                onWatchlist,
                c.getCreatedAt(),
                c.getUpdatedAt());
    }

    public CompanySummaryResponse toSummary(CompanyProfile c, boolean onWatchlist) {
        return new CompanySummaryResponse(
                c.getId(),
                c.getName(),
                c.getDomain(),
                c.getIndustry(),
                c.getCompanySize(),
                c.getHiringStatus(),
                c.getWorkModel(),
                onWatchlist,
                c.getUpdatedAt());
    }

    public AiInsightsResponse toInsights(CompanyProfile c) {
        return new AiInsightsResponse(
                c.getId(),
                c.getAiSummary(),
                c.getAiRiskAssessment(),
                c.getAiHiringInsights(),
                c.getAiConfidence(),
                c.getAiProvider(),
                c.getPromptName(),
                c.getPromptVersion(),
                c.getAiGeneratedAt());
    }

    public NoteResponse toNote(CompanyNote n) {
        return new NoteResponse(
                n.getId(), n.getCompanyId(), n.getAuthorUserId(), n.getBody(), n.getCreatedAt(), n.getUpdatedAt());
    }

    public String toJsonList(List<String> values) {
        if (values == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(values);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize list", e);
        }
    }

    public String toContextJson(CompanyProfile c) {
        try {
            return objectMapper.writeValueAsString(toResponse(c, false));
        } catch (Exception e) {
            return "{}";
        }
    }

    private List<String> readList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<String> list = objectMapper.readValue(json, new TypeReference<>() {});
            return list == null ? List.of() : Collections.unmodifiableList(list);
        } catch (Exception e) {
            return List.of();
        }
    }
}
