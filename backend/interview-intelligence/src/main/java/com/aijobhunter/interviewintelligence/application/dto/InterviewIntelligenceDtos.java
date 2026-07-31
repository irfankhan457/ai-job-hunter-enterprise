package com.aijobhunter.interviewintelligence.application.dto;

import com.aijobhunter.interviewintelligence.domain.model.AiStatus;
import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.MockMode;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import com.aijobhunter.interviewintelligence.domain.model.PrepWorkspaceStatus;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import com.aijobhunter.interviewintelligence.domain.model.QuestionSource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class InterviewIntelligenceDtos {

    private InterviewIntelligenceDtos() {
    }

    public record CompanyContextDto(
            @Size(max = 300) String name,
            @Size(max = 4000) String notes) {
    }

    public record InterviewMetaDto(
            @Size(max = 32) String type,
            Instant scheduledAt) {
    }

    public record CreatePrepRequest(
            @NotNull UUID profileId,
            @NotNull UUID jobId,
            UUID applicationId,
            @Valid CompanyContextDto companyContext,
            @Valid InterviewMetaDto interviewMeta) {
    }

    public record UpdatePrepMetadataRequest(
            @Valid CompanyContextDto companyContext,
            @Valid InterviewMetaDto interviewMeta) {
    }

    public record PrepWorkspaceResponse(
            UUID id,
            UUID profileId,
            UUID jobId,
            UUID applicationId,
            PrepWorkspaceStatus status,
            AiStatus aiStatus,
            double readinessScore,
            Map<String, Object> readinessBreakdown,
            CompanyContextDto companyContext,
            InterviewMetaDto interviewMeta,
            String profileDisplayName,
            String jobTitle,
            String jobCompany,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record PrepWorkspaceSummaryResponse(
            UUID id,
            UUID profileId,
            UUID jobId,
            UUID applicationId,
            PrepWorkspaceStatus status,
            AiStatus aiStatus,
            double readinessScore,
            Instant updatedAt) {
    }

    public record ProgressSummaryResponse(
            UUID workspaceId,
            PrepWorkspaceStatus status,
            double readinessScore,
            int questionCount,
            int preparedQuestionCount,
            int learningItemCount,
            int learningItemsDone,
            int mockSessionCount,
            int mocksCompleted,
            Instant updatedAt) {
    }

    public record ReadinessStatusResponse(
            UUID workspaceId,
            double readinessScore,
            Map<String, Object> readinessBreakdown,
            PrepWorkspaceStatus status,
            AiStatus aiStatus) {
    }

    public record GenerateQuestionsRequest(
            @Min(1) @Max(50) Integer maxQuestions,
            Long seed,
            List<QuestionCategory> categories,
            List<Difficulty> difficulties,
            List<String> technologies,
            Boolean replaceExisting) {
    }

    public record PreviewQuestionsRequest(
            @NotNull UUID profileId,
            @NotNull UUID jobId,
            @Min(1) @Max(50) Integer maxQuestions,
            Long seed,
            List<QuestionCategory> categories,
            List<Difficulty> difficulties,
            List<String> technologies) {
    }

    public record QuestionResponse(
            UUID id,
            UUID workspaceId,
            QuestionCategory category,
            Difficulty difficulty,
            String body,
            List<String> tags,
            QuestionSource source,
            ConfidenceLevel confidence,
            int rankOrder,
            boolean favorite,
            boolean prepared,
            boolean hidden) {
    }

    public record GeneratedQuestionSetResponse(
            UUID workspaceId,
            int generatedCount,
            List<QuestionResponse> questions) {
    }

    public record PreviewQuestionSetResponse(
            UUID profileId,
            UUID jobId,
            int count,
            List<PreviewQuestionDto> questions) {
    }

    public record PreviewQuestionDto(
            String catalogId,
            QuestionCategory category,
            Difficulty difficulty,
            String body,
            List<String> tags,
            int matchScore,
            int rankOrder) {
    }

    public record CatalogMetadataResponse(
            List<String> categories,
            List<String> technologies,
            List<String> difficulties,
            List<String> experienceLevels) {
    }

    public record EnrichQuestionsRequest(
            @Min(1) @Max(50) Integer maxQuestions,
            Boolean force) {
    }

    public record QuestionEnrichmentResponse(
            UUID id,
            UUID questionId,
            UUID workspaceId,
            String originalBody,
            String improvedWording,
            List<String> followUpQuestions,
            List<String> interviewHints,
            List<String> discussionTopics,
            String difficultyExplanation,
            String questionIntent,
            ConfidenceLevel confidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            UUID auditId,
            Instant generatedAt) {
    }

    public record EnrichmentBatchResponse(
            UUID workspaceId,
            int requested,
            int enriched,
            int failed,
            AiStatus aiStatus,
            List<QuestionEnrichmentResponse> enrichments) {
    }

    public record GenerateModelAnswersRequest(
            @Min(1) @Max(50) Integer maxQuestions,
            Boolean force) {
    }

    public record ModelAnswerResponse(
            UUID id,
            UUID questionId,
            UUID workspaceId,
            String questionBody,
            String body,
            List<String> keyDiscussionPoints,
            List<String> importantConcepts,
            List<String> commonMistakes,
            List<String> followUpTopics,
            Integer suggestedDurationSec,
            ConfidenceLevel confidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            UUID auditId,
            Instant generatedAt,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record ModelAnswerBatchResponse(
            UUID workspaceId,
            int requested,
            int generated,
            int failed,
            AiStatus aiStatus,
            List<ModelAnswerResponse> answers) {
    }

    public record SubmitPracticeRequest(
            @NotNull @Size(min = 1, max = 8000) String answerText,
            Boolean evaluate) {
    }

    public record PracticeEvaluationResponse(
            UUID id,
            UUID questionId,
            UUID workspaceId,
            UUID authorUserId,
            UUID modelAnswerId,
            String questionBody,
            String answerText,
            Double overallScore,
            Double technicalAccuracy,
            Double completeness,
            Double communicationQuality,
            String evaluationSummary,
            List<String> strengths,
            List<String> weaknesses,
            List<String> missingConcepts,
            List<String> improvementSuggestions,
            List<String> followUpPractice,
            ConfidenceLevel confidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            UUID auditId,
            Instant evaluatedAt,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record CreateMockSessionRequest(
            @NotNull UUID prepId,
            MockMode mode,
            @Min(1) @Max(30) Integer questionCount,
            List<String> technologies,
            List<Difficulty> difficulties,
            ExperienceLevel experienceLevel,
            @Min(30) @Max(600) Integer timeLimitSec,
            Long seed,
            Boolean enrichQuestions) {
    }

    public record SubmitMockAnswerRequest(
            @NotNull UUID mockItemId,
            @NotNull @Size(min = 1, max = 8000) String answerText,
            @Min(0) @Max(3600) Integer durationSec) {
    }

    public record MockSessionSummaryDto(
            Double totalScore,
            Double averageScore,
            int questionCount,
            int answeredCount,
            double completionPercent,
            Integer totalTimeSec,
            List<String> strongestTopics,
            List<String> weakestTopics,
            String interviewSummary,
            List<MockQuestionScoreDto> perQuestionScores) {
    }

    public record MockQuestionScoreDto(
            UUID mockItemId,
            UUID questionId,
            int ordinal,
            String category,
            Double score,
            String questionSnapshot) {
    }

    public record MockQuestionItemDto(
            UUID id,
            UUID questionId,
            int ordinal,
            String questionBody,
            Integer timeLimitSec,
            boolean answered,
            Double score) {
    }

    public record MockSessionResponse(
            UUID id,
            UUID prepId,
            UUID ownerUserId,
            MockMode mode,
            MockSessionStatus status,
            Double overallScore,
            int currentOrdinal,
            int questionCount,
            int answeredCount,
            double completionPercent,
            Integer totalTimeSec,
            Integer timeLimitSec,
            Instant startedAt,
            Instant pausedAt,
            Instant completedAt,
            Instant createdAt,
            Instant updatedAt,
            List<MockQuestionItemDto> items,
            MockSessionSummaryDto summary) {
    }

    public record MockSessionSummaryResponse(
            UUID sessionId,
            UUID prepId,
            MockMode mode,
            MockSessionStatus status,
            MockSessionSummaryDto summary,
            Instant startedAt,
            Instant completedAt) {
    }

    public record SkillGapDto(
            String topic,
            String severity,
            int frequency,
            List<String> sources,
            List<String> evidence) {
    }

    public record SkillGapsResponse(
            UUID prepId,
            int gapCount,
            List<SkillGapDto> gaps,
            Instant analyzedAt) {
    }

    public record LearningPlanItemDto(
            UUID id,
            String topic,
            int priority,
            int estMinutes,
            String status,
            String recommendation,
            String rationale,
            List<UUID> relatedQuestionIds,
            int planVersion,
            Instant completedAt,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record LearningPlanResponse(
            UUID prepId,
            int planVersion,
            String roadmapSummary,
            int totalItems,
            int doneItems,
            int estimatedTotalMinutes,
            List<LearningPlanItemDto> items,
            Instant generatedAt) {
    }

    public record UpdateLearningItemRequest(
            @Size(max = 16) String status) {
    }

    public record ReadinessScoreResponse(
            UUID prepId,
            double overallScore,
            Map<String, Object> breakdown,
            String explanation,
            String formulaVersion,
            Instant generatedAt,
            UUID snapshotId) {
    }

    public record LearningProgressResponse(
            UUID prepId,
            double readinessScore,
            int questionCount,
            int preparedCount,
            int modelAnswerCount,
            int practiceCount,
            int mockCompletedCount,
            int learningItemCount,
            int learningDoneCount,
            double learningCompletionPct,
            String nextRecommendation,
            Instant lastPracticeAt,
            List<LearningProgressEventDto> recentEvents) {
    }

    public record LearningProgressEventDto(
            UUID id,
            String eventType,
            UUID learningItemId,
            String detail,
            Instant createdAt) {
    }

    public record RecommendationHistoryResponse(
            UUID prepId,
            List<LearningPlanItemDto> recommendations) {
    }
}
