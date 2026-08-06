package com.aijobhunter.coverletterintelligence.application.pipeline;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Deterministic (optionally AI-wording-optimized) cover letter optimization result.
 * Metrics are always deterministic; AI may refine body wording only.
 */
public record CoverLetterOptimizationResult(
        QualityScores scores,
        List<OptimizationSuggestion> suggestions,
        VersionComparison comparison,
        String optimizedBody,
        String optimizedBodyMarkdown,
        Instant analyzedAt,
        String mode,
        String providerId,
        String promptName,
        String promptVersion,
        String requestId,
        Integer tokensUsed,
        Double confidence) {

    public CoverLetterOptimizationResult {
        suggestions = suggestions == null ? List.of() : List.copyOf(suggestions);
        if (analyzedAt == null) {
            analyzedAt = Instant.now();
        }
        if (mode == null || mode.isBlank()) {
            mode = "DETERMINISTIC";
        }
        if (tokensUsed == null) {
            tokensUsed = 0;
        }
    }

    public CoverLetterOptimizationResult withAiWording(
            String optimizedBody,
            String optimizedBodyMarkdown,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            Double confidence) {
        return new CoverLetterOptimizationResult(
                this.scores,
                this.suggestions,
                this.comparison,
                optimizedBody != null && !optimizedBody.isBlank() ? optimizedBody : this.optimizedBody,
                optimizedBodyMarkdown != null && !optimizedBodyMarkdown.isBlank()
                        ? optimizedBodyMarkdown
                        : this.optimizedBodyMarkdown,
                Instant.now(),
                "AI_OPTIMIZED",
                providerId,
                promptName,
                promptVersion,
                requestId,
                tokensUsed,
                confidence);
    }

    public CoverLetterOptimizationResult withFailedAi(
            String providerId, String promptName, String promptVersion, String detail) {
        return new CoverLetterOptimizationResult(
                this.scores,
                this.suggestions,
                this.comparison,
                this.optimizedBody,
                this.optimizedBodyMarkdown,
                Instant.now(),
                "DETERMINISTIC_FALLBACK",
                providerId == null ? "none" : providerId,
                promptName,
                promptVersion,
                null,
                0,
                null);
    }

    public CoverLetterOptimizationResult withRescored(QualityScores newScores, VersionComparison comparison) {
        return new CoverLetterOptimizationResult(
                newScores,
                this.suggestions,
                comparison != null ? comparison : this.comparison,
                this.optimizedBody,
                this.optimizedBodyMarkdown,
                Instant.now(),
                this.mode,
                this.providerId,
                this.promptName,
                this.promptVersion,
                this.requestId,
                this.tokensUsed,
                this.confidence);
    }

    public record QualityScores(
            double overallQuality,
            double jobAlignment,
            double companyAlignment,
            double skillCoverage,
            double keywordCoverage,
            double atsCompatibility,
            double readability,
            double professionalTone,
            double lengthScore,
            double grammarConfidence) {

        public Map<String, Double> toMap() {
            return Map.of(
                    "overallQuality", overallQuality,
                    "jobAlignment", jobAlignment,
                    "companyAlignment", companyAlignment,
                    "skillCoverage", skillCoverage,
                    "keywordCoverage", keywordCoverage,
                    "atsCompatibility", atsCompatibility,
                    "readability", readability,
                    "professionalTone", professionalTone,
                    "lengthScore", lengthScore,
                    "grammarConfidence", grammarConfidence);
        }
    }

    public record OptimizationSuggestion(
            String code, String category, String message, String severity, int priority) {
    }

    public record VersionComparison(
            String baseLabel,
            String targetLabel,
            String baseSource,
            String targetSource,
            List<String> addedSections,
            List<String> removedSections,
            List<String> changedParagraphs,
            double improvementScore,
            double qualityDelta) {

        public VersionComparison {
            addedSections = addedSections == null ? List.of() : List.copyOf(addedSections);
            removedSections = removedSections == null ? List.of() : List.copyOf(removedSections);
            changedParagraphs = changedParagraphs == null ? List.of() : List.copyOf(changedParagraphs);
        }
    }
}
