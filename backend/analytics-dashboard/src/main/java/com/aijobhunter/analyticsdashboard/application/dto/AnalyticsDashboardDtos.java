package com.aijobhunter.analyticsdashboard.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AnalyticsDashboardDtos {

    private AnalyticsDashboardDtos() {
    }

    public record ExecutiveDashboardResponse(
            Instant generatedAt,
            ProfileBrief profile,
            FunnelResponse funnel,
            StatusBreakdownResponse statusBreakdown,
            InterviewStatsResponse interviews,
            ResumeOptimizationHistoryResponse resumeOptimization,
            List<TrendPoint> readinessTrend,
            List<TrendPoint> practiceScoreTrend,
            List<TrendPoint> mockInterviewTrend,
            LearningProgressSummary learningProgress,
            RecruiterActivityResponse recruiters,
            CompanyWatchlistSummary companies,
            AiUsageStatistics aiUsage,
            SuccessRatesResponse successRates,
            ActivitySeriesResponse monthlyActivity,
            ActivitySeriesResponse weeklyActivity,
            ProductivityResponse productivity) {
    }

    public record ProfileBrief(UUID profileId, String displayName, String headline) {
    }

    public record FunnelResponse(
            long totalApplications,
            long applied,
            long screening,
            long interview,
            long offer,
            long accepted,
            long rejected,
            long withdrawn,
            double conversionToInterview,
            double conversionToOffer) {
    }

    public record StatusBreakdownResponse(Map<String, Long> countsByStatus, long total) {
    }

    public record InterviewStatsResponse(
            long prepWorkspaces,
            long upcomingInterviewsFromApplications,
            long mockSessions,
            long mocksCompleted,
            double averageReadinessScore,
            double averageMockScore) {
    }

    public record ResumeOptimizationHistoryResponse(
            long applicationsWithOptimization,
            long applicationsWithoutOptimization,
            double optimizationCoverageRate,
            List<OptimizationLink> links) {
    }

    public record OptimizationLink(UUID applicationId, UUID resumeOptimizationId, String status, Instant updatedAt) {
    }

    public record TrendPoint(String label, double value, Instant at, UUID sourceId) {
    }

    public record LearningProgressSummary(
            int prepCount,
            int totalLearningItems,
            int learningItemsDone,
            double averageCompletionPct,
            double averageReadiness) {
    }

    public record RecruiterActivityResponse(
            long totalRecruiters,
            long activeRecruiters,
            long favorites,
            long openFollowUps,
            double averageRelationshipScore,
            long totalCommunications) {
    }

    public record CompanyWatchlistSummary(
            long totalCompanies, long watchlistCount, long withAiInsights) {
    }

    public record AiUsageStatistics(
            long companiesWithAiSummary,
            long recruitersWithAiSummary,
            long prepsWithReadiness,
            long practiceEvaluations,
            long mockSessionsScored,
            long totalAiSignals) {
    }

    public record SuccessRatesResponse(
            double successRate,
            double responseRate,
            double offerRatio,
            long offers,
            long rejections,
            long totalApplications) {
    }

    public record ActivityBucket(String periodKey, long applicationsTouched, long interviews, long communications) {
    }

    public record ActivitySeriesResponse(String granularity, List<ActivityBucket> buckets) {
    }

    public record ProductivityResponse(
            long activePipeline,
            long openFollowUps,
            long openRecruiterFollowUps,
            long upcomingInterviews,
            long watchlistSize,
            long prepWorkspaces,
            double productivityScore) {
    }

    public record CreateSnapshotRequest(String title, String snapshotType) {
    }

    public record SnapshotSummaryResponse(
            UUID id, String snapshotType, String title, Instant createdAt, Instant periodFrom, Instant periodTo) {
    }

    public record SnapshotResponse(
            UUID id,
            String snapshotType,
            String title,
            Object payload,
            Instant periodFrom,
            Instant periodTo,
            Instant createdAt) {
    }
}
