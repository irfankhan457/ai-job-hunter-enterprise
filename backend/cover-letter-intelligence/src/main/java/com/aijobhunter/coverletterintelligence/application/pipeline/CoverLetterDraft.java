package com.aijobhunter.coverletterintelligence.application.pipeline;

import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Deterministic (optionally AI-enriched) cover letter draft.
 * Structure is fixed; AI may refine wording only.
 */
public record CoverLetterDraft(
        String greeting,
        String opening,
        String experienceSummary,
        String matchingSkills,
        String achievements,
        String companyAlignment,
        String closing,
        List<String> matchedSkillList,
        double confidence,
        Instant generatedAt,
        String mode,
        Tone tone,
        Language language,
        String providerId,
        String promptName,
        String promptVersion,
        String requestId,
        Integer tokensUsed) {

    public CoverLetterDraft {
        matchedSkillList = matchedSkillList == null ? List.of() : List.copyOf(matchedSkillList);
        if (generatedAt == null) {
            generatedAt = Instant.now();
        }
        if (mode == null || mode.isBlank()) {
            mode = "DETERMINISTIC";
        }
        if (tone == null) {
            tone = Tone.PROFESSIONAL;
        }
        if (language == null) {
            language = Language.EN;
        }
        if (tokensUsed == null) {
            tokensUsed = 0;
        }
    }

    public CoverLetterDraft withAiEnrichment(
            String greeting,
            String opening,
            String experienceSummary,
            String matchingSkills,
            String achievements,
            String companyAlignment,
            String closing,
            Double aiConfidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
        double conf = aiConfidence != null ? clamp(aiConfidence) : Math.min(1.0, this.confidence + 0.05);
        return new CoverLetterDraft(
                pick(greeting, this.greeting),
                pick(opening, this.opening),
                pick(experienceSummary, this.experienceSummary),
                pick(matchingSkills, this.matchingSkills),
                pick(achievements, this.achievements),
                pick(companyAlignment, this.companyAlignment),
                pick(closing, this.closing),
                this.matchedSkillList,
                conf,
                Instant.now(),
                "AI_ENRICHED",
                this.tone,
                this.language,
                providerId,
                promptName,
                promptVersion,
                requestId,
                tokensUsed);
    }

    public CoverLetterDraft withFailedAi(
            String providerId, String promptName, String promptVersion, String detail) {
        return new CoverLetterDraft(
                this.greeting,
                this.opening,
                this.experienceSummary,
                this.matchingSkills,
                this.achievements,
                this.companyAlignment,
                this.closing,
                this.matchedSkillList,
                this.confidence,
                Instant.now(),
                "DETERMINISTIC_FALLBACK",
                this.tone,
                this.language,
                providerId == null ? "none" : providerId,
                promptName,
                promptVersion,
                null,
                0);
    }

    public String toPlainBody() {
        return String.join(
                "\n\n",
                greeting,
                opening,
                experienceSummary,
                matchingSkills,
                achievements,
                companyAlignment,
                closing);
    }

    public String toMarkdownBody() {
        return """
                %s

                %s

                %s

                %s

                %s

                %s

                %s
                """
                .formatted(
                        greeting,
                        opening,
                        experienceSummary,
                        matchingSkills,
                        achievements,
                        companyAlignment,
                        closing)
                .trim();
    }

    /** Compact JSON-like map for AI prompt input (structure only). */
    public Map<String, Object> toStructureMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("greeting", greeting);
        map.put("opening", opening);
        map.put("experienceSummary", experienceSummary);
        map.put("matchingSkills", matchingSkills);
        map.put("achievements", achievements);
        map.put("companyAlignment", companyAlignment);
        map.put("closing", closing);
        map.put("matchedSkillList", matchedSkillList);
        map.put("tone", tone.name());
        map.put("language", language.name());
        map.put("confidence", confidence);
        map.put("mode", mode);
        return map;
    }

    public String sectionSummary() {
        return List.of(
                        "greeting",
                        "opening",
                        "experienceSummary",
                        "matchingSkills",
                        "achievements",
                        "companyAlignment",
                        "closing")
                .stream()
                .collect(Collectors.joining(","));
    }

    private static String pick(String enriched, String fallback) {
        return enriched != null && !enriched.isBlank() ? enriched.trim() : fallback;
    }

    private static double clamp(double v) {
        if (v < 0) {
            return 0;
        }
        if (v > 1) {
            return 1;
        }
        return v;
    }
}
