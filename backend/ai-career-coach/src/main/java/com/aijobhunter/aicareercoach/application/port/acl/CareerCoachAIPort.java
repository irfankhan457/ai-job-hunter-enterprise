package com.aijobhunter.aicareercoach.application.port.acl;

import java.util.List;
import java.util.Optional;

/**
 * ACL port — AI Platform only.
 * Never call LLM provider SDKs from this module; use {@code AIChatGateway} in the adapter.
 */
public interface CareerCoachAIPort {

    /**
     * Enrich a deterministic coaching analysis with narrative explanation only.
     * Must not invent structural recommendations; may refine summary/explanation.
     */
    AnalysisEnrichment enrichAnalysis(String deterministicAnalysisJson);

    /**
     * Enrich a deterministic roadmap with motivation, sequencing, and milestone descriptions only.
     * Must never replace the deterministic roadmap structure.
     */
    RoadmapEnrichment enrichRoadmap(String deterministicRoadmapJson);

    /**
     * Enrich progress/coaching narrative only. Must never calculate or alter scores.
     */
    ProgressEnrichment enrichProgress(String deterministicProgressJson);

    record AnalysisEnrichment(
            Optional<String> summary,
            Optional<String> explanation,
            Double confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {

        public static AnalysisEnrichment none(String promptName, String promptVersion, String detail) {
            return new AnalysisEnrichment(
                    Optional.empty(),
                    Optional.ofNullable(detail),
                    null,
                    "none",
                    promptName,
                    promptVersion,
                    null,
                    0,
                    detail == null ? "ai.enrich.none" : detail);
        }
    }

    record RoadmapEnrichment(
            Optional<String> motivation,
            Optional<String> sequencingExplanation,
            List<String> milestoneDescriptions,
            Double confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {

        public RoadmapEnrichment {
            milestoneDescriptions =
                    milestoneDescriptions == null ? List.of() : List.copyOf(milestoneDescriptions);
        }

        public static RoadmapEnrichment none(String promptName, String promptVersion, String detail) {
            return new RoadmapEnrichment(
                    Optional.empty(),
                    Optional.empty(),
                    List.of(),
                    null,
                    "none",
                    promptName,
                    promptVersion,
                    null,
                    0,
                    detail == null ? "ai.roadmap.none" : detail);
        }
    }

    record ProgressEnrichment(
            Optional<String> narrative,
            Optional<String> motivation,
            Optional<String> encouragement,
            Optional<String> explanation,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {

        public static ProgressEnrichment none(String promptName, String promptVersion, String detail) {
            return new ProgressEnrichment(
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.ofNullable(detail),
                    "none",
                    promptName,
                    promptVersion,
                    null,
                    0,
                    detail == null ? "ai.progress.none" : detail);
        }
    }
}
