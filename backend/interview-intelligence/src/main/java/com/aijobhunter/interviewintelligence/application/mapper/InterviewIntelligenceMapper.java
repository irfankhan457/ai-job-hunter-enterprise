package com.aijobhunter.interviewintelligence.application.mapper;

import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CompanyContextDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.InterviewMetaDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ModelAnswerResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PracticeEvaluationResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PrepWorkspaceResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PrepWorkspaceSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PreviewQuestionDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ProgressSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.QuestionEnrichmentResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.QuestionResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ReadinessStatusResponse;
import com.aijobhunter.interviewintelligence.application.pipeline.SelectedCatalogQuestion;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.ModelAnswer;
import com.aijobhunter.interviewintelligence.domain.model.PracticeAnswer;
import com.aijobhunter.interviewintelligence.domain.model.QuestionEnrichment;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class InterviewIntelligenceMapper {

    private final ObjectMapper objectMapper;

    public InterviewIntelligenceMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public PrepWorkspaceResponse toResponse(
            InterviewPrepWorkspace workspace, ProfileSnapshot profile, JobSnapshot job) {
        return new PrepWorkspaceResponse(
                workspace.getId(),
                workspace.getProfileId(),
                workspace.getJobId(),
                workspace.getApplicationId(),
                workspace.getStatus(),
                workspace.getAiStatus(),
                workspace.getReadinessScore(),
                readMap(workspace.getReadinessBreakdownJson()),
                readCompany(workspace.getCompanyContextJson()),
                readInterviewMeta(workspace.getInterviewMetaJson()),
                profile == null ? null : profile.displayName(),
                job == null ? null : job.title(),
                job == null ? null : job.company(),
                workspace.getCreatedAt(),
                workspace.getUpdatedAt());
    }

    public PrepWorkspaceSummaryResponse toSummary(InterviewPrepWorkspace workspace) {
        return new PrepWorkspaceSummaryResponse(
                workspace.getId(),
                workspace.getProfileId(),
                workspace.getJobId(),
                workspace.getApplicationId(),
                workspace.getStatus(),
                workspace.getAiStatus(),
                workspace.getReadinessScore(),
                workspace.getUpdatedAt());
    }

    public ProgressSummaryResponse toProgress(
            InterviewPrepWorkspace workspace,
            int questionCount,
            int preparedQuestionCount,
            int learningItemCount,
            int learningItemsDone,
            int mockSessionCount,
            int mocksCompleted) {
        return new ProgressSummaryResponse(
                workspace.getId(),
                workspace.getStatus(),
                workspace.getReadinessScore(),
                questionCount,
                preparedQuestionCount,
                learningItemCount,
                learningItemsDone,
                mockSessionCount,
                mocksCompleted,
                workspace.getUpdatedAt());
    }

    public ReadinessStatusResponse toReadiness(InterviewPrepWorkspace workspace) {
        return new ReadinessStatusResponse(
                workspace.getId(),
                workspace.getReadinessScore(),
                readMap(workspace.getReadinessBreakdownJson()),
                workspace.getStatus(),
                workspace.getAiStatus());
    }

    public String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("JSON serialization failed", e);
        }
    }

    public CompanyContextDto readCompany(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, CompanyContextDto.class);
        } catch (Exception e) {
            return null;
        }
    }

    public InterviewMetaDto readInterviewMeta(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, InterviewMetaDto.class);
        } catch (Exception e) {
            return null;
        }
    }

    public Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }

    public List<String> readStringList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    public QuestionResponse toQuestionResponse(InterviewQuestion q) {
        return new QuestionResponse(
                q.getId(),
                q.getWorkspaceId(),
                q.getCategory(),
                q.getDifficulty(),
                q.getBody(),
                readStringList(q.getTagsJson()),
                q.getSource(),
                q.getConfidence(),
                q.getRankOrder(),
                q.isFavoriteFlag(),
                q.isPreparedFlag(),
                q.isHiddenFlag());
    }

    public PreviewQuestionDto toPreview(SelectedCatalogQuestion q) {
        return new PreviewQuestionDto(
                q.catalogId(),
                q.category(),
                q.difficulty(),
                q.body(),
                q.tags(),
                q.matchScore(),
                q.rankOrder());
    }

    public QuestionEnrichmentResponse toEnrichmentResponse(QuestionEnrichment e, String originalBody) {
        return new QuestionEnrichmentResponse(
                e.getId(),
                e.getQuestionId(),
                e.getWorkspaceId(),
                originalBody,
                e.getImprovedWording(),
                readStringList(e.getFollowUpsJson()),
                readStringList(e.getInterviewHintsJson()),
                readStringList(e.getDiscussionTopicsJson()),
                e.getDifficultyExplanation(),
                e.getQuestionIntent(),
                e.getConfidence(),
                e.getAiProvider(),
                e.getPromptName(),
                e.getPromptVersion(),
                e.getAuditId(),
                e.getGeneratedAt());
    }

    public ModelAnswerResponse toModelAnswerResponse(ModelAnswer a, InterviewQuestion question) {
        UUID workspaceId = a.getWorkspaceId() != null
                ? a.getWorkspaceId()
                : (question == null ? null : question.getWorkspaceId());
        return new ModelAnswerResponse(
                a.getId(),
                a.getQuestionId(),
                workspaceId,
                question == null ? null : question.getBody(),
                a.getBody(),
                readStringList(a.getKeyPointsJson()),
                readStringList(a.getImportantConceptsJson()),
                readStringList(a.getCommonMistakesJson()),
                readStringList(a.getFollowUpTopicsJson()),
                a.getSuggestedDurationSec(),
                a.getConfidence(),
                a.getAiProvider(),
                a.getPromptName(),
                a.getPromptVersion(),
                a.getAuditId(),
                a.getGeneratedAt() != null ? a.getGeneratedAt() : a.getCreatedAt(),
                a.getCreatedAt(),
                a.getUpdatedAt());
    }

    public PracticeEvaluationResponse toPracticeEvaluationResponse(
            PracticeAnswer p, InterviewQuestion question) {
        UUID workspaceId = p.getWorkspaceId() != null
                ? p.getWorkspaceId()
                : (question == null ? null : question.getWorkspaceId());
        return new PracticeEvaluationResponse(
                p.getId(),
                p.getQuestionId(),
                workspaceId,
                p.getAuthorUserId(),
                p.getModelAnswerId(),
                question == null ? null : question.getBody(),
                p.getAnswerText(),
                p.getTotalScore(),
                p.getTechnicalScore(),
                p.getCompletenessScore(),
                p.getCommunicationScore(),
                p.getEvaluationSummary(),
                readStringList(p.getStrengthsJson()),
                readStringList(p.getWeaknessesJson()),
                readStringList(p.getMissingConceptsJson()),
                readStringList(p.getSuggestionsJson()),
                readStringList(p.getFollowUpPracticeJson()),
                p.getConfidence(),
                p.getAiProvider(),
                p.getPromptName(),
                p.getPromptVersion(),
                p.getAuditId(),
                p.getEvaluatedAt(),
                p.getCreatedAt(),
                p.getUpdatedAt());
    }
}
