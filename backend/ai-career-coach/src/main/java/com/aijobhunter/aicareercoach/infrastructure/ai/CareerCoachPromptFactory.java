package com.aijobhunter.aicareercoach.infrastructure.ai;

import com.aijobhunter.aiplatform.application.port.PromptRegistry;
import com.aijobhunter.aiplatform.application.port.PromptRenderer;
import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import jakarta.annotation.PostConstruct;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Registers and renders versioned career coach prompts (prompt catalog).
 */
@Component
public class CareerCoachPromptFactory {

    public static final String ANALYSIS_PROMPT_NAME = "career.coach.analysis";
    public static final PromptVersion ANALYSIS_PROMPT_VERSION = PromptVersion.of(1, 0, 0);

    public static final String ROADMAP_PROMPT_NAME = "career.coach.roadmap";
    public static final PromptVersion ROADMAP_PROMPT_VERSION = PromptVersion.of(1, 0, 0);

    public static final String PROGRESS_PROMPT_NAME = "career.coach.progress";
    public static final PromptVersion PROGRESS_PROMPT_VERSION = PromptVersion.of(1, 0, 0);

    private final PromptRegistry promptRegistry;
    private final PromptRenderer promptRenderer;

    public CareerCoachPromptFactory(PromptRegistry promptRegistry, PromptRenderer promptRenderer) {
        this.promptRegistry = promptRegistry;
        this.promptRenderer = promptRenderer;
    }

    @PostConstruct
    public void registerPrompts() {
        promptRegistry.register(new PromptTemplate(
                ANALYSIS_PROMPT_NAME,
                ANALYSIS_PROMPT_VERSION,
                """
                You are an AI career coach assistant. You receive a DETERMINISTIC coaching analysis JSON.
                Do NOT invent new skills, employers, or credentials.
                Only enrich narrative quality.

                Produce plain text with exactly these sections:
                SUMMARY: (3-5 sentences, professional, grounded in the analysis)
                EXPLANATION: (why the strengths, gaps, and next actions matter; keep concrete)

                Deterministic analysis:
                {{ analysis }}
                """,
                "Career coach analysis narrative enrichment v1.0.0"));

        promptRegistry.register(new PromptTemplate(
                ROADMAP_PROMPT_NAME,
                ROADMAP_PROMPT_VERSION,
                """
                You are an AI career coach. You receive a DETERMINISTIC multi-horizon roadmap JSON.
                Do NOT add, remove, or reorder milestones. Do NOT invent new certifications or employers.
                Only improve narrative quality.

                Produce plain text with exactly these sections:
                MOTIVATION: (2-4 sentences of encouragement grounded in the plan)
                SEQUENCING: (why the 30/90/180/365 day order works; keep practical)
                MILESTONE_DESCRIPTIONS: (one improved description per line as N|text where N is 1-based global milestone order)

                Deterministic roadmap:
                {{ roadmap }}
                """,
                "Career coach roadmap narrative enrichment v1.0.0"));

        promptRegistry.register(new PromptTemplate(
                PROGRESS_PROMPT_NAME,
                PROGRESS_PROMPT_VERSION,
                """
                You are an AI career coach. You receive DETERMINISTIC progress scores and coaching tips JSON.
                Do NOT recalculate, invent, or change any numeric scores or tip codes.
                Only improve narrative quality.

                Produce plain text with exactly these sections:
                NARRATIVE: (3-5 sentences summarizing progress grounded in the scores)
                MOTIVATION: (2-3 sentences)
                ENCOURAGEMENT: (1-2 supportive sentences)
                EXPLANATION: (why the top coaching tips matter; keep concrete)

                Deterministic progress:
                {{ progress }}
                """,
                "Career coach progress narrative enrichment v1.0.0"));
    }

    public String renderAnalysisPrompt(String deterministicAnalysisJson) {
        return render(ANALYSIS_PROMPT_NAME, ANALYSIS_PROMPT_VERSION, "analysis", deterministicAnalysisJson, 6000);
    }

    public String renderRoadmapPrompt(String deterministicRoadmapJson) {
        return render(ROADMAP_PROMPT_NAME, ROADMAP_PROMPT_VERSION, "roadmap", deterministicRoadmapJson, 8000);
    }

    public String renderProgressPrompt(String deterministicProgressJson) {
        return render(PROGRESS_PROMPT_NAME, PROGRESS_PROMPT_VERSION, "progress", deterministicProgressJson, 6000);
    }

    private String render(String name, PromptVersion version, String key, String payload, int maxLen) {
        PromptTemplate template = promptRegistry
                .find(name, version)
                .or(() -> promptRegistry.findLatest(name))
                .orElseThrow(() -> new IllegalStateException("Prompt not registered: " + name));
        String body = payload == null ? "{}" : payload.substring(0, Math.min(maxLen, payload.length()));
        return promptRenderer.render(template, Map.of(key, body));
    }

    public String analysisPromptName() {
        return ANALYSIS_PROMPT_NAME;
    }

    public String analysisPromptVersion() {
        return ANALYSIS_PROMPT_VERSION.toString();
    }

    public String roadmapPromptName() {
        return ROADMAP_PROMPT_NAME;
    }

    public String roadmapPromptVersion() {
        return ROADMAP_PROMPT_VERSION.toString();
    }

    public String progressPromptName() {
        return PROGRESS_PROMPT_NAME;
    }

    public String progressPromptVersion() {
        return PROGRESS_PROMPT_VERSION.toString();
    }

    /** @deprecated use {@link #analysisPromptName()} */
    public String promptName() {
        return analysisPromptName();
    }

    /** @deprecated use {@link #analysisPromptVersion()} */
    public String promptVersion() {
        return analysisPromptVersion();
    }
}
