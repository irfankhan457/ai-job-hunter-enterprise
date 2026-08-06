package com.aijobhunter.coverletterintelligence.application.port.acl;

import java.util.Optional;

/**
 * ACL port — AI Platform only.
 * Never call LLM provider SDKs from this module; use {@code AIChatGateway} in the adapter.
 * AI may enrich wording or explain reviews only; must never invent experience or calculate scores.
 */
public interface CoverLetterAIPort {

    CoverLetterEnrichment enrich(String deterministicDraftJson);

    CoverLetterOptimizationEnrichment optimize(String optimizationContextJson);

    /**
     * Explain a deterministic review/ATS result. Must never calculate or alter scores.
     */
    CoverLetterReviewEnrichment review(String reviewContextJson);

    record CoverLetterEnrichment(
            Optional<String> greeting,
            Optional<String> opening,
            Optional<String> experienceSummary,
            Optional<String> matchingSkills,
            Optional<String> achievements,
            Optional<String> companyAlignment,
            Optional<String> closing,
            Double confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {

        public static CoverLetterEnrichment none(String promptName, String promptVersion, String detail) {
            return new CoverLetterEnrichment(
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    null,
                    "none",
                    promptName,
                    promptVersion,
                    null,
                    0,
                    detail == null ? "ai.cover.letter.none" : detail);
        }
    }

    record CoverLetterOptimizationEnrichment(
            Optional<String> optimizedBody,
            Double confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {

        public static CoverLetterOptimizationEnrichment none(
                String promptName, String promptVersion, String detail) {
            return new CoverLetterOptimizationEnrichment(
                    Optional.empty(),
                    null,
                    "none",
                    promptName,
                    promptVersion,
                    null,
                    0,
                    detail == null ? "ai.cover.letter.optimize.none" : detail);
        }
    }

    record CoverLetterReviewEnrichment(
            Optional<String> explanation,
            Double confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {

        public static CoverLetterReviewEnrichment none(String promptName, String promptVersion, String detail) {
            return new CoverLetterReviewEnrichment(
                    Optional.empty(),
                    null,
                    "none",
                    promptName,
                    promptVersion,
                    null,
                    0,
                    detail == null ? "ai.cover.letter.review.none" : detail);
        }
    }
}
