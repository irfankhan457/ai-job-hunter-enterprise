package com.aijobhunter.aicareercoach.application.pipeline;

import com.aijobhunter.aicareercoach.domain.model.GoalPriority;
import com.aijobhunter.aicareercoach.domain.model.RecommendationCategory;
import java.time.Instant;
import java.util.List;

/**
 * Deterministic (optionally AI-enriched) career coaching analysis output.
 * Not a JPA entity — serialized onto workspace insights and mapped to DTOs.
 */
public record CareerCoachingResult(
        String summary,
        List<String> strengths,
        List<String> weaknesses,
        List<SkillGap> skillGaps,
        List<RecommendationSeed> recommendations,
        List<NextActionSeed> nextActions,
        List<String> shortTermGoals,
        List<String> longTermGoals,
        double confidence,
        Instant generatedAt,
        String mode,
        String aiExplanation,
        String providerId,
        String promptName,
        String promptVersion,
        String requestId,
        Integer tokensUsed) {

    public CareerCoachingResult {
        strengths = strengths == null ? List.of() : List.copyOf(strengths);
        weaknesses = weaknesses == null ? List.of() : List.copyOf(weaknesses);
        skillGaps = skillGaps == null ? List.of() : List.copyOf(skillGaps);
        recommendations = recommendations == null ? List.of() : List.copyOf(recommendations);
        nextActions = nextActions == null ? List.of() : List.copyOf(nextActions);
        shortTermGoals = shortTermGoals == null ? List.of() : List.copyOf(shortTermGoals);
        longTermGoals = longTermGoals == null ? List.of() : List.copyOf(longTermGoals);
    }

    public CareerCoachingResult withAiEnrichment(
            String enrichedSummary,
            String explanation,
            Double aiConfidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
        double conf = aiConfidence != null ? clamp(aiConfidence) : Math.min(1.0, this.confidence + 0.05);
        return new CareerCoachingResult(
                enrichedSummary != null && !enrichedSummary.isBlank() ? enrichedSummary : this.summary,
                this.strengths,
                this.weaknesses,
                this.skillGaps,
                this.recommendations,
                this.nextActions,
                this.shortTermGoals,
                this.longTermGoals,
                conf,
                Instant.now(),
                "AI_ENRICHED",
                explanation,
                providerId,
                promptName,
                promptVersion,
                requestId,
                tokensUsed);
    }

    public CareerCoachingResult withFailedAi(String providerId, String promptName, String promptVersion, String detail) {
        return new CareerCoachingResult(
                this.summary,
                this.strengths,
                this.weaknesses,
                this.skillGaps,
                this.recommendations,
                this.nextActions,
                this.shortTermGoals,
                this.longTermGoals,
                this.confidence,
                this.generatedAt,
                "DETERMINISTIC",
                detail,
                providerId == null ? "none" : providerId,
                promptName,
                promptVersion,
                null,
                0);
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }

    public record SkillGap(String skill, String reason, String severity) {
    }

    public record RecommendationSeed(
            RecommendationCategory category, String title, String body, GoalPriority priority, double confidence) {
    }

    public record NextActionSeed(String title, String description, GoalPriority priority, int ordinal) {
    }
}
