package com.aijobhunter.aicareercoach.application.dto;

import com.aijobhunter.aicareercoach.domain.model.ActionItemStatus;
import com.aijobhunter.aicareercoach.domain.model.CareerHorizon;
import com.aijobhunter.aicareercoach.domain.model.CoachWorkspaceStatus;
import com.aijobhunter.aicareercoach.domain.model.GoalPriority;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import com.aijobhunter.aicareercoach.domain.model.MilestoneStatus;
import com.aijobhunter.aicareercoach.domain.model.RecommendationCategory;
import com.aijobhunter.aicareercoach.domain.model.RecommendationStatus;
import com.aijobhunter.aicareercoach.domain.model.RoadmapStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class CareerCoachDtos {

    private CareerCoachDtos() {
    }

    public record CreateCareerWorkspaceRequest(
            @NotBlank @Size(max = 300) String title,
            UUID profileId,
            CareerHorizon horizon,
            List<@Size(max = 120) String> targetRoles,
            @Size(max = 4000) String preferencesJson,
            @Valid UpdateCareerGoalRequest initialGoal,
            @Size(max = 300) String roadmapTitle) {
    }

    public record UpdateCareerGoalRequest(
            UUID goalId,
            @Size(max = 300) String title,
            @Size(max = 8000) String description,
            @Size(max = 200) String targetRole,
            LocalDate targetDate,
            GoalPriority priority,
            GoalStatus status,
            @Size(max = 8000) String successCriteriaJson) {
    }

    public record UpdateCareerWorkspaceRequest(
            @Size(max = 300) String title,
            UUID profileId,
            CareerHorizon horizon,
            List<@Size(max = 120) String> targetRoles,
            @Size(max = 4000) String preferencesJson,
            @Valid UpdateCareerGoalRequest goal,
            @Size(max = 300) String roadmapTitle,
            @Size(max = 8000) String roadmapSummary) {
    }

    public record CareerGoalDto(
            UUID id,
            UUID workspaceId,
            String title,
            String description,
            String targetRole,
            LocalDate targetDate,
            GoalPriority priority,
            GoalStatus status,
            String successCriteriaJson,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record CareerRoadmapDto(
            UUID id,
            UUID workspaceId,
            String title,
            String summary,
            RoadmapStatus status,
            int versionNumber,
            Instant generatedAt,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record CareerMilestoneDto(
            UUID id,
            UUID roadmapId,
            UUID workspaceId,
            String title,
            String description,
            int ordinal,
            MilestoneStatus status,
            LocalDate targetDate,
            Instant completedAt,
            Integer estHours) {
    }

    public record CareerRecommendationDto(
            UUID id,
            UUID workspaceId,
            RecommendationCategory category,
            String title,
            String body,
            GoalPriority priority,
            RecommendationStatus status,
            String deepLink,
            String source,
            Double confidence,
            Instant generatedAt) {
    }

    public record CareerWorkspaceResponse(
            UUID id,
            UUID profileId,
            String title,
            CoachWorkspaceStatus status,
            CareerHorizon horizon,
            List<String> targetRoles,
            String preferencesJson,
            double overallProgressPct,
            List<CareerGoalDto> goals,
            CareerRoadmapDto activeRoadmap,
            List<CareerMilestoneDto> milestones,
            List<CareerRecommendationDto> recommendations,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record CareerWorkspaceSummaryResponse(
            UUID id,
            UUID profileId,
            String title,
            CoachWorkspaceStatus status,
            CareerHorizon horizon,
            double overallProgressPct,
            int goalCount,
            Instant updatedAt) {
    }

    public record CareerProgressResponse(
            UUID workspaceId,
            double overallProgressPct,
            int totalGoals,
            int openGoals,
            int achievedGoals,
            int totalMilestones,
            int completedMilestones,
            int openRecommendations,
            int openActionItems,
            int doneActionItems,
            List<ProgressMetricDto> metrics) {
    }

    public record ProgressMetricDto(
            UUID id, String metricKey, double metricValue, String unit, Instant recordedAt) {
    }

    public record CareerDashboardResponse(
            int workspaceCount,
            int activeWorkspaceCount,
            double averageProgressPct,
            long openGoals,
            long openRecommendations,
            long openActionItems,
            Double interviewReadinessAvg,
            Double analyticsProductivityScore,
            Double analyticsSuccessRate,
            String profileDisplayName,
            String candidatePrimaryRole,
            long activeJobsInTenant,
            List<CareerWorkspaceSummaryResponse> recentWorkspaces) {
    }

    public record CareerStrengthDto(String text, String source) {
    }

    public record CareerWeaknessDto(String text, String source) {
    }

    public record CareerGapDto(String skill, String reason, String severity) {
    }

    public record CareerNextActionDto(
            String title, String description, GoalPriority priority, Integer ordinal) {
    }

    public record CareerAnalysisResponse(
            UUID workspaceId,
            String summary,
            List<CareerStrengthDto> strengths,
            List<CareerWeaknessDto> weaknesses,
            List<CareerGapDto> skillGaps,
            List<CareerRecommendationDto> recommendations,
            List<CareerNextActionDto> nextActions,
            List<String> shortTermGoals,
            List<String> longTermGoals,
            Double confidence,
            Instant generatedAt,
            String mode,
            String aiExplanation,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
    }

    public record CareerRecommendationResponse(
            UUID id,
            UUID workspaceId,
            RecommendationCategory category,
            String title,
            String body,
            GoalPriority priority,
            RecommendationStatus status,
            String deepLink,
            String source,
            Double confidence,
            Instant generatedAt) {
    }

    public record CareerMilestoneResponse(
            UUID id,
            UUID roadmapId,
            UUID workspaceId,
            String title,
            String description,
            int ordinal,
            MilestoneStatus status,
            LocalDate targetDate,
            Instant completedAt,
            Integer estHours,
            String category) {
    }

    public record CareerGoalResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String description,
            String targetRole,
            LocalDate targetDate,
            GoalPriority priority,
            GoalStatus status,
            String successCriteriaJson,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record CareerRoadmapResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String summary,
            String horizon,
            RoadmapStatus status,
            int versionNumber,
            Instant generatedAt,
            List<CareerMilestoneResponse> milestones,
            List<String> learningObjectives,
            List<String> interviewObjectives,
            List<String> projectObjectives,
            List<String> certificationSuggestions,
            List<String> successCriteria,
            Integer estimatedEffortHours,
            String aiProvider,
            String promptName,
            String promptVersion) {
    }

    public record CareerActionPlanResponse(
            UUID workspaceId,
            List<CareerRoadmapResponse> roadmaps,
            List<CareerGoalResponse> goals,
            String sequencingExplanation,
            String motivation,
            String mode,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            Instant generatedAt) {
    }

    public record CoachingTipDto(String code, String message, String severity, String category) {
    }

    public record ProgressSnapshotPoint(
            Instant recordedAt,
            double overallProgress,
            double careerHealth,
            double momentumScore,
            double consistencyScore,
            double completionPercentage,
            double interviewReadiness,
            double interviewReadinessDelta) {
    }

    public record CareerProgressHistoryResponse(
            UUID workspaceId,
            List<ProgressSnapshotPoint> snapshots,
            List<ProgressMetricDto> metrics) {
    }

    public record CareerCoachResponse(
            UUID workspaceId,
            List<CoachingTipDto> tips,
            String narrative,
            String motivation,
            String encouragement,
            String explanation,
            String mode,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Instant generatedAt,
            List<CareerRecommendationResponse> recommendations) {
    }

    public record CareerHealthResponse(
            UUID workspaceId,
            double careerHealth,
            double overallProgress,
            double completionPercentage,
            double goalCompletion,
            double milestoneCompletion,
            double roadmapCompletion,
            double interviewReadiness,
            String healthBand,
            Instant recordedAt) {
    }

    public record CareerMomentumResponse(
            UUID workspaceId,
            double momentumScore,
            double consistencyScore,
            double interviewReadinessDelta,
            double practiceScoreTrend,
            double mockInterviewTrend,
            double applicationSuccessTrend,
            double recruiterEngagementTrend,
            String momentumBand,
            Instant recordedAt) {
    }
}
