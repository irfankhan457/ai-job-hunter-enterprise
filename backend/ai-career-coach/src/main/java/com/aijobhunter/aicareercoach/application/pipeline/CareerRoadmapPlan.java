package com.aijobhunter.aicareercoach.application.pipeline;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Deterministic multi-horizon career roadmap plan (optionally AI-enriched narratives).
 */
public record CareerRoadmapPlan(
        List<HorizonPlan> horizons,
        String sequencingExplanation,
        String motivation,
        String mode,
        String providerId,
        String promptName,
        String promptVersion,
        String requestId,
        Integer tokensUsed,
        Instant generatedAt) {

    public CareerRoadmapPlan {
        horizons = horizons == null ? List.of() : List.copyOf(horizons);
    }

    public CareerRoadmapPlan withAiEnrichment(
            String motivation,
            String sequencingExplanation,
            List<String> milestoneDescriptionOverrides,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
        List<HorizonPlan> enriched = new ArrayList<>();
        int globalOrdinal = 0;
        for (HorizonPlan h : horizons) {
            List<MilestoneSeed> ms = new ArrayList<>();
            for (MilestoneSeed m : h.milestones()) {
                String desc = m.description();
                if (milestoneDescriptionOverrides != null
                        && globalOrdinal < milestoneDescriptionOverrides.size()
                        && milestoneDescriptionOverrides.get(globalOrdinal) != null
                        && !milestoneDescriptionOverrides.get(globalOrdinal).isBlank()) {
                    desc = milestoneDescriptionOverrides.get(globalOrdinal);
                }
                ms.add(new MilestoneSeed(
                        m.title(), desc, m.ordinal(), m.daysFromStart(), m.estHours(), m.category()));
                globalOrdinal++;
            }
            enriched.add(new HorizonPlan(
                    h.horizon(),
                    h.title(),
                    h.summary(),
                    ms,
                    h.learningObjectives(),
                    h.interviewObjectives(),
                    h.projectObjectives(),
                    h.certificationSuggestions(),
                    h.successCriteria(),
                    h.estimatedEffortHours()));
        }
        return new CareerRoadmapPlan(
                enriched,
                sequencingExplanation != null && !sequencingExplanation.isBlank()
                        ? sequencingExplanation
                        : this.sequencingExplanation,
                motivation != null && !motivation.isBlank() ? motivation : this.motivation,
                "AI_ENRICHED",
                providerId,
                promptName,
                promptVersion,
                requestId,
                tokensUsed,
                Instant.now());
    }

    public CareerRoadmapPlan withFailedAi(
            String providerId, String promptName, String promptVersion, String detail) {
        return new CareerRoadmapPlan(
                horizons,
                sequencingExplanation,
                motivation == null ? detail : motivation,
                "DETERMINISTIC",
                providerId == null ? "none" : providerId,
                promptName,
                promptVersion,
                null,
                0,
                generatedAt == null ? Instant.now() : generatedAt);
    }

    public record HorizonPlan(
            RoadmapHorizon horizon,
            String title,
            String summary,
            List<MilestoneSeed> milestones,
            List<String> learningObjectives,
            List<String> interviewObjectives,
            List<String> projectObjectives,
            List<String> certificationSuggestions,
            List<String> successCriteria,
            int estimatedEffortHours) {

        public HorizonPlan {
            milestones = milestones == null ? List.of() : List.copyOf(milestones);
            learningObjectives = learningObjectives == null ? List.of() : List.copyOf(learningObjectives);
            interviewObjectives = interviewObjectives == null ? List.of() : List.copyOf(interviewObjectives);
            projectObjectives = projectObjectives == null ? List.of() : List.copyOf(projectObjectives);
            certificationSuggestions =
                    certificationSuggestions == null ? List.of() : List.copyOf(certificationSuggestions);
            successCriteria = successCriteria == null ? List.of() : List.copyOf(successCriteria);
        }
    }

    public record MilestoneSeed(
            String title,
            String description,
            int ordinal,
            int daysFromStart,
            int estHours,
            String category) {
    }

    public record RoadmapPayload(
            String horizon,
            String humanSummary,
            List<String> learningObjectives,
            List<String> interviewObjectives,
            List<String> projectObjectives,
            List<String> certificationSuggestions,
            List<String> successCriteria,
            int estimatedEffortHours,
            String sequencingExplanation,
            String motivation,
            String mode) {

        public static RoadmapPayload from(HorizonPlan plan, CareerRoadmapPlan root) {
            return new RoadmapPayload(
                    plan.horizon().name(),
                    plan.summary(),
                    plan.learningObjectives(),
                    plan.interviewObjectives(),
                    plan.projectObjectives(),
                    plan.certificationSuggestions(),
                    plan.successCriteria(),
                    plan.estimatedEffortHours(),
                    root.sequencingExplanation(),
                    root.motivation(),
                    root.mode());
        }
    }

    public static String categoryLabel(String category) {
        if (category == null) {
            return "general";
        }
        return category.toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
