package com.aijobhunter.coverletterintelligence.infrastructure.ai;

import com.aijobhunter.aiplatform.application.port.PromptRegistry;
import com.aijobhunter.aiplatform.application.port.PromptRenderer;
import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import jakarta.annotation.PostConstruct;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Registers and renders cover letter generation, optimization, and review prompts.
 */
@Component
public class CoverLetterPromptFactory {

    public static final String GENERATE_PROMPT_NAME = "cover.letter.generate";
    public static final PromptVersion GENERATE_PROMPT_VERSION = PromptVersion.of(1, 0, 0);

    public static final String OPTIMIZE_PROMPT_NAME = "cover.letter.optimize";
    public static final PromptVersion OPTIMIZE_PROMPT_VERSION = PromptVersion.of(1, 0, 0);

    public static final String REVIEW_PROMPT_NAME = "cover.letter.review";
    public static final PromptVersion REVIEW_PROMPT_VERSION = PromptVersion.of(1, 0, 0);

    private final PromptRegistry promptRegistry;
    private final PromptRenderer promptRenderer;

    public CoverLetterPromptFactory(PromptRegistry promptRegistry, PromptRenderer promptRenderer) {
        this.promptRegistry = promptRegistry;
        this.promptRenderer = promptRenderer;
    }

    @PostConstruct
    public void registerPrompts() {
        promptRegistry.register(new PromptTemplate(
                GENERATE_PROMPT_NAME,
                GENERATE_PROMPT_VERSION,
                """
                You are an AI cover letter writing assistant. You receive a DETERMINISTIC cover letter draft JSON.
                Do NOT invent experience, employers, credentials, metrics, or skills not present in the draft.
                Do NOT add or remove structural sections. Only improve wording quality and flow.

                Produce plain text with exactly these sections (headers required):
                GREETING: (single greeting line)
                OPENING: (1-3 sentences)
                EXPERIENCE_SUMMARY: (1-3 sentences grounded in the draft)
                MATCHING_SKILLS: (1-3 sentences; only skills already listed)
                ACHIEVEMENTS: (1-3 sentences; no invented metrics)
                COMPANY_ALIGNMENT: (1-3 sentences)
                CLOSING: (closing + sign-off; keep the candidate name if present)

                Deterministic draft:
                {{ draft }}
                """,
                "Cover letter wording enrichment v1.0.0"));

        promptRegistry.register(new PromptTemplate(
                OPTIMIZE_PROMPT_NAME,
                OPTIMIZE_PROMPT_VERSION,
                """
                You are an AI cover letter optimization assistant. You receive DETERMINISTIC quality scores,
                suggestions, and the CURRENT cover letter body.
                Do NOT invent experience, employers, credentials, metrics, or skills not already present.
                Do NOT recalculate or invent quality scores. Only improve wording to address the suggestions.

                Produce plain text with exactly this section:
                OPTIMIZED_BODY: (full improved letter body; keep structure; polish only)

                Optimization context:
                {{ context }}
                """,
                "Cover letter wording optimization v1.0.0"));

        promptRegistry.register(new PromptTemplate(
                REVIEW_PROMPT_NAME,
                REVIEW_PROMPT_VERSION,
                """
                You are an AI cover letter review assistant. You receive DETERMINISTIC ATS scores and findings.
                Do NOT recalculate, invent, or change any numeric scores.
                Do NOT invent experience. Only explain the deterministic findings in clear professional language.

                Produce plain text with exactly this section:
                EXPLANATION: (3-6 sentences explaining the deterministic review results and practical next steps)

                Review context:
                {{ context }}
                """,
                "Cover letter review explanation v1.0.0"));
    }

    public String renderGeneratePrompt(String deterministicDraftJson) {
        return render(GENERATE_PROMPT_NAME, GENERATE_PROMPT_VERSION, "draft", deterministicDraftJson, 8000);
    }

    public String renderOptimizePrompt(String optimizationContextJson) {
        return render(OPTIMIZE_PROMPT_NAME, OPTIMIZE_PROMPT_VERSION, "context", optimizationContextJson, 10000);
    }

    public String renderReviewPrompt(String reviewContextJson) {
        return render(REVIEW_PROMPT_NAME, REVIEW_PROMPT_VERSION, "context", reviewContextJson, 10000);
    }

    private String render(String name, PromptVersion version, String key, String payload, int maxLen) {
        PromptTemplate template = promptRegistry
                .find(name, version)
                .or(() -> promptRegistry.findLatest(name))
                .orElseThrow(() -> new IllegalStateException("Prompt not registered: " + name));
        String body = payload == null ? "{}" : payload.substring(0, Math.min(maxLen, payload.length()));
        return promptRenderer.render(template, Map.of(key, body));
    }

    public String generatePromptName() {
        return GENERATE_PROMPT_NAME;
    }

    public String generatePromptVersion() {
        return GENERATE_PROMPT_VERSION.toString();
    }

    public String optimizePromptName() {
        return OPTIMIZE_PROMPT_NAME;
    }

    public String optimizePromptVersion() {
        return OPTIMIZE_PROMPT_VERSION.toString();
    }

    public String reviewPromptName() {
        return REVIEW_PROMPT_NAME;
    }

    public String reviewPromptVersion() {
        return REVIEW_PROMPT_VERSION.toString();
    }
}
