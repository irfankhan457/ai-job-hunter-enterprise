package com.aijobhunter.aicareercoach.application.pipeline;

import java.time.Instant;
import java.util.List;

/**
 * Deterministic career progress snapshot (optionally AI-enriched narratives).
 * Scores are always computed by {@link CareerProgressEngine} — never by AI.
 */
public record CareerProgressSnapshot(
        double overallProgress,
        double careerHealth,
        double momentumScore,
        double consistencyScore,
        double completionPercentage,
        double roadmapCompletion,
        double milestoneCompletion,
        double goalCompletion,
        double interviewReadiness,
        double interviewReadinessDelta,
        double practiceScoreTrend,
        double mockInterviewTrend,
        double applicationSuccessTrend,
        double recruiterEngagementTrend,
        List<CoachingTip> coachingTips,
        String narrative,
        String motivation,
        String encouragement,
        String explanation,
        String mode,
        String providerId,
        String promptName,
        String promptVersion,
        String requestId,
        Integer tokensUsed,
        Instant generatedAt) {

    public CareerProgressSnapshot {
        coachingTips = coachingTips == null ? List.of() : List.copyOf(coachingTips);
    }

    public CareerProgressSnapshot withAiNarrative(
            String narrative,
            String motivation,
            String encouragement,
            String explanation,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
        return new CareerProgressSnapshot(
                overallProgress,
                careerHealth,
                momentumScore,
                consistencyScore,
                completionPercentage,
                roadmapCompletion,
                milestoneCompletion,
                goalCompletion,
                interviewReadiness,
                interviewReadinessDelta,
                practiceScoreTrend,
                mockInterviewTrend,
                applicationSuccessTrend,
                recruiterEngagementTrend,
                coachingTips,
                narrative != null && !narrative.isBlank() ? narrative : this.narrative,
                motivation != null && !motivation.isBlank() ? motivation : this.motivation,
                encouragement != null && !encouragement.isBlank() ? encouragement : this.encouragement,
                explanation != null && !explanation.isBlank() ? explanation : this.explanation,
                "AI_ENRICHED",
                providerId,
                promptName,
                promptVersion,
                requestId,
                tokensUsed,
                Instant.now());
    }

    public CareerProgressSnapshot withFailedAi(
            String providerId, String promptName, String promptVersion, String detail) {
        return new CareerProgressSnapshot(
                overallProgress,
                careerHealth,
                momentumScore,
                consistencyScore,
                completionPercentage,
                roadmapCompletion,
                milestoneCompletion,
                goalCompletion,
                interviewReadiness,
                interviewReadinessDelta,
                practiceScoreTrend,
                mockInterviewTrend,
                applicationSuccessTrend,
                recruiterEngagementTrend,
                coachingTips,
                narrative,
                motivation,
                encouragement,
                detail == null ? explanation : detail,
                "DETERMINISTIC",
                providerId == null ? "none" : providerId,
                promptName,
                promptVersion,
                null,
                0,
                generatedAt == null ? Instant.now() : generatedAt);
    }

    public record CoachingTip(String code, String message, String severity, String category) {
    }

    /** Metric keys persisted to {@code cc_progress}. */
    public static final class Metrics {
        public static final String OVERALL_PROGRESS = "overall_progress";
        public static final String CAREER_HEALTH = "career_health";
        public static final String MOMENTUM = "momentum";
        public static final String CONSISTENCY = "consistency";
        public static final String COMPLETION_PCT = "completion_pct";
        public static final String ROADMAP_COMPLETION = "roadmap_completion";
        public static final String MILESTONE_COMPLETION = "milestone_completion";
        public static final String GOAL_COMPLETION = "goal_completion";
        public static final String INTERVIEW_READINESS = "interview_readiness";
        public static final String INTERVIEW_READINESS_DELTA = "interview_readiness_delta";
        public static final String PRACTICE_SCORE_TREND = "practice_score_trend";
        public static final String MOCK_INTERVIEW_TREND = "mock_interview_trend";
        public static final String APPLICATION_SUCCESS_TREND = "application_success_trend";
        public static final String RECRUITER_ENGAGEMENT_TREND = "recruiter_engagement_trend";
        public static final String COACH_SNAPSHOT = "coach_snapshot";

        private Metrics() {
        }
    }
}
