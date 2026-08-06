package com.aijobhunter.recruiterintelligence.application.mapper;

import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.AiInsightsResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CommunicationResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.FollowUpResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.NoteResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.RecruiterResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.RecruiterSummaryResponse;
import com.aijobhunter.recruiterintelligence.domain.model.CommunicationEvent;
import com.aijobhunter.recruiterintelligence.domain.model.FollowUpReminder;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterContact;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterNote;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RecruiterIntelligenceMapper {

    private final ObjectMapper objectMapper;

    public RecruiterIntelligenceMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public RecruiterResponse toResponse(RecruiterContact r, boolean favorite) {
        return new RecruiterResponse(
                r.getId(),
                r.getFullName(),
                r.getEmail(),
                r.getPhone(),
                r.getLinkedinUrl(),
                r.getTitle(),
                r.getCompanyId(),
                r.getCompanyNameSnapshot(),
                r.getStatus(),
                r.getPriority(),
                readList(r.getTagsJson()),
                r.getRelationshipScore(),
                r.getRating(),
                r.getLastContactedAt(),
                r.getNextFollowUpAt(),
                r.getNotesSummary(),
                r.getAiSummary(),
                r.getCommunicationInsights(),
                r.getAiConfidence(),
                r.getAiProvider(),
                favorite,
                r.getCreatedAt(),
                r.getUpdatedAt());
    }

    public RecruiterSummaryResponse toSummary(RecruiterContact r, boolean favorite) {
        return new RecruiterSummaryResponse(
                r.getId(),
                r.getFullName(),
                r.getEmail(),
                r.getTitle(),
                r.getCompanyId(),
                r.getCompanyNameSnapshot(),
                r.getStatus(),
                r.getPriority(),
                r.getRelationshipScore(),
                r.getRating(),
                r.getNextFollowUpAt(),
                favorite,
                r.getUpdatedAt());
    }

    public AiInsightsResponse toInsights(RecruiterContact r) {
        return new AiInsightsResponse(
                r.getId(),
                r.getAiSummary(),
                r.getCommunicationInsights(),
                r.getAiConfidence(),
                r.getAiProvider(),
                r.getPromptName(),
                r.getPromptVersion(),
                r.getAiGeneratedAt());
    }

    public NoteResponse toNote(RecruiterNote n) {
        return new NoteResponse(n.getId(), n.getRecruiterId(), n.getAuthorUserId(), n.getBody(), n.getCreatedAt());
    }

    public CommunicationResponse toCommunication(CommunicationEvent e) {
        return new CommunicationResponse(
                e.getId(),
                e.getRecruiterId(),
                e.getChannel(),
                e.getDirection(),
                e.getSubject(),
                e.getBody(),
                e.getOccurredAt(),
                e.getApplicationId(),
                e.getCreatedAt());
    }

    public FollowUpResponse toFollowUp(FollowUpReminder f) {
        return new FollowUpResponse(
                f.getId(),
                f.getRecruiterId(),
                f.getDueAt(),
                f.getReminderAt(),
                f.getMessage(),
                f.getStatus(),
                f.getCompletedAt(),
                f.getCreatedAt());
    }

    public String toJsonList(List<String> values) {
        if (values == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(values);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize tags", e);
        }
    }

    public String toContextJson(RecruiterContact r) {
        try {
            return objectMapper.writeValueAsString(toResponse(r, false));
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
