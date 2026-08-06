package com.aijobhunter.coverletterintelligence.application.pipeline;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Deterministic cover letter review / ATS evaluation result.
 * Scores are always deterministic; AI may add explanation only.
 */
public record CoverLetterReviewResult(
        AtsMetrics ats,
        List<ReviewFinding> findings,
        Map<String, Double> dimensionScores,
        String summary,
        Instant reviewedAt,
        String mode,
        String aiExplanation,
        String providerId,
        String promptName,
        String promptVersion,
        String requestId,
        Integer tokensUsed,
        Double confidence) {

    public CoverLetterReviewResult {
        findings = findings == null ? List.of() : List.copyOf(findings);
        dimensionScores = dimensionScores == null ? Map.of() : Map.copyOf(dimensionScores);
        if (reviewedAt == null) {
            reviewedAt = Instant.now();
        }
        if (mode == null || mode.isBlank()) {
            mode = "DETERMINISTIC";
        }
        if (tokensUsed == null) {
            tokensUsed = 0;
        }
    }

    public CoverLetterReviewResult withAiExplanation(
            String explanation,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            Double confidence) {
        return new CoverLetterReviewResult(
                this.ats,
                this.findings,
                this.dimensionScores,
                this.summary,
                Instant.now(),
                "AI_REVIEWED",
                explanation,
                providerId,
                promptName,
                promptVersion,
                requestId,
                tokensUsed,
                confidence);
    }

    public CoverLetterReviewResult withFailedAi(
            String providerId, String promptName, String promptVersion, String detail) {
        return new CoverLetterReviewResult(
                this.ats,
                this.findings,
                this.dimensionScores,
                this.summary,
                Instant.now(),
                "DETERMINISTIC_FALLBACK",
                detail,
                providerId == null ? "none" : providerId,
                promptName,
                promptVersion,
                null,
                0,
                null);
    }

    public record AtsMetrics(
            double overallAtsScore,
            double keywordDensity,
            double sectionCompleteness,
            double formattingQuality,
            double readability,
            double lengthScore,
            double actionVerbsScore,
            double duplicateWordingScore,
            double jobAlignment,
            double companyAlignment,
            double grammarScore,
            double toneScore,
            List<String> missingKeywords) {

        public AtsMetrics {
            missingKeywords = missingKeywords == null ? List.of() : List.copyOf(missingKeywords);
        }

        public Map<String, Double> toScoreMap() {
            return Map.ofEntries(
                    Map.entry("overallAtsScore", overallAtsScore),
                    Map.entry("keywordDensity", keywordDensity),
                    Map.entry("sectionCompleteness", sectionCompleteness),
                    Map.entry("formattingQuality", formattingQuality),
                    Map.entry("readability", readability),
                    Map.entry("lengthScore", lengthScore),
                    Map.entry("actionVerbsScore", actionVerbsScore),
                    Map.entry("duplicateWordingScore", duplicateWordingScore),
                    Map.entry("jobAlignment", jobAlignment),
                    Map.entry("companyAlignment", companyAlignment),
                    Map.entry("grammarScore", grammarScore),
                    Map.entry("toneScore", toneScore));
        }
    }

    public record ReviewFinding(String code, String category, String message, String severity) {
    }
}
