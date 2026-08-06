package com.aijobhunter.aicareercoach.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aijobhunter.aiplatform.application.port.PromptRegistry;
import com.aijobhunter.aiplatform.application.port.PromptRenderer;
import com.aijobhunter.aiplatform.application.service.AIChatGateway;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.AIUsage;
import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import com.aijobhunter.aicareercoach.application.port.acl.CareerCoachAIPort.AnalysisEnrichment;
import com.aijobhunter.aicareercoach.application.port.acl.CareerCoachAIPort.ProgressEnrichment;
import com.aijobhunter.aicareercoach.application.port.acl.CareerCoachAIPort.RoadmapEnrichment;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CareerCoachAIAdapterTest {

    @Mock
    AIChatGateway chatGateway;

    @Mock
    PromptRegistry promptRegistry;

    @Mock
    PromptRenderer promptRenderer;

    CareerCoachPromptFactory promptFactory;
    CareerCoachAIAdapter adapter;

    @BeforeEach
    void setUp() {
        promptFactory = new CareerCoachPromptFactory(promptRegistry, promptRenderer);
        adapter = new CareerCoachAIAdapter(chatGateway, promptFactory, "stub", "openai,stub");
    }

    @Test
    void aiModeParsesSummaryAndExplanation() {
        PromptTemplate template = new PromptTemplate(
                CareerCoachPromptFactory.ANALYSIS_PROMPT_NAME,
                CareerCoachPromptFactory.ANALYSIS_PROMPT_VERSION,
                "Analysis: {{ analysis }}",
                "test");
        when(promptRegistry.find(
                        CareerCoachPromptFactory.ANALYSIS_PROMPT_NAME,
                        CareerCoachPromptFactory.ANALYSIS_PROMPT_VERSION))
                .thenReturn(Optional.of(template));
        when(promptRenderer.render(eq(template), any())).thenReturn("rendered prompt");

        AIResponse response = AIResponse.of(
                "req-1",
                AIProviderId.of("stub"),
                "stub-model",
                "SUMMARY: Enriched summary.\nEXPLANATION: Because gaps matter.",
                AIUsage.of(10, 20));
        when(chatGateway.chatWithFailover(any(), any(), any(AIRequest.class))).thenReturn(response);

        AnalysisEnrichment enrichment = adapter.enrichAnalysis("{\"summary\":\"det\"}");

        assertEquals("stub", enrichment.providerId());
        assertEquals(CareerCoachPromptFactory.ANALYSIS_PROMPT_NAME, enrichment.promptName());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertEquals("req-1", enrichment.requestId());
        assertEquals(30, enrichment.tokensUsed());
        assertTrue(enrichment.summary().orElse("").contains("Enriched summary"));
        assertTrue(enrichment.explanation().orElse("").contains("gaps matter"));
    }

    @Test
    void failoverToStubWhenPrimaryFails() {
        PromptTemplate template = new PromptTemplate(
                CareerCoachPromptFactory.ANALYSIS_PROMPT_NAME,
                PromptVersion.of(1, 0, 0),
                "Analysis: {{ analysis }}",
                "test");
        when(promptRegistry.find(any(), any())).thenReturn(Optional.of(template));
        when(promptRenderer.render(any(PromptTemplate.class), any())).thenReturn("prompt");

        when(chatGateway.chatWithFailover(any(), any(), any()))
                .thenThrow(new RuntimeException("provider down"));
        when(chatGateway.chat(eq(AIProviderId.of("stub")), any(AIRequest.class)))
                .thenReturn(AIResponse.of(
                        "req-fb",
                        AIProviderId.of("stub"),
                        "stub",
                        "SUMMARY: Fallback summary.\nEXPLANATION: Offline mode.",
                        AIUsage.empty()));

        AnalysisEnrichment enrichment = adapter.enrichAnalysis("{}");
        assertEquals("stub", enrichment.providerId());
        assertEquals("req-fb", enrichment.requestId());
        assertTrue(enrichment.summary().isPresent());
    }

    @Test
    void returnsNoneOnTotalFailure() {
        when(promptRegistry.find(any(), any())).thenReturn(Optional.empty());
        when(promptRegistry.findLatest(any())).thenReturn(Optional.empty());

        AnalysisEnrichment enrichment = adapter.enrichAnalysis("{}");
        assertEquals("none", enrichment.providerId());
        assertTrue(enrichment.auditDetail().contains("ai.enrich.failed"));
    }

    @Test
    void extractSectionFindsHeaders() {
        Optional<String> summary = CareerCoachAIAdapter.extractSection(
                "SUMMARY: Hello\nEXPLANATION: World", "SUMMARY:");
        Optional<String> explanation = CareerCoachAIAdapter.extractSection(
                "SUMMARY: Hello\nEXPLANATION: World", "EXPLANATION:");
        assertEquals("Hello", summary.orElse(""));
        assertEquals("World", explanation.orElse(""));
    }

    @Test
    void roadmapEnrichmentParsesMotivationSequencingAndMilestones() {
        PromptTemplate template = new PromptTemplate(
                CareerCoachPromptFactory.ROADMAP_PROMPT_NAME,
                CareerCoachPromptFactory.ROADMAP_PROMPT_VERSION,
                "Roadmap: {{ roadmap }}",
                "test");
        when(promptRegistry.find(
                        CareerCoachPromptFactory.ROADMAP_PROMPT_NAME,
                        CareerCoachPromptFactory.ROADMAP_PROMPT_VERSION))
                .thenReturn(Optional.of(template));
        when(promptRenderer.render(eq(template), any())).thenReturn("rendered roadmap prompt");
        when(chatGateway.chatWithFailover(any(), any(), any(AIRequest.class)))
                .thenReturn(AIResponse.of(
                        "rm-1",
                        AIProviderId.of("stub"),
                        "stub",
                        """
                        MOTIVATION: Stay consistent.
                        SEQUENCING: Foundations before scale.
                        MILESTONE_DESCRIPTIONS:
                        1|First enriched
                        2|Second enriched
                        """,
                        AIUsage.of(5, 10)));

        RoadmapEnrichment enrichment = adapter.enrichRoadmap("{\"horizons\":[]}");
        assertEquals("stub", enrichment.providerId());
        assertEquals(CareerCoachPromptFactory.ROADMAP_PROMPT_NAME, enrichment.promptName());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertTrue(enrichment.motivation().orElse("").contains("Stay consistent"));
        assertTrue(enrichment.sequencingExplanation().orElse("").contains("Foundations"));
        assertEquals(2, enrichment.milestoneDescriptions().size());
        assertEquals("First enriched", enrichment.milestoneDescriptions().get(0));
    }

    @Test
    void progressEnrichmentParsesNarrativeSections() {
        PromptTemplate template = new PromptTemplate(
                CareerCoachPromptFactory.PROGRESS_PROMPT_NAME,
                CareerCoachPromptFactory.PROGRESS_PROMPT_VERSION,
                "Progress: {{ progress }}",
                "test");
        when(promptRegistry.find(
                        CareerCoachPromptFactory.PROGRESS_PROMPT_NAME,
                        CareerCoachPromptFactory.PROGRESS_PROMPT_VERSION))
                .thenReturn(Optional.of(template));
        when(promptRenderer.render(eq(template), any())).thenReturn("rendered progress prompt");
        when(chatGateway.chatWithFailover(any(), any(), any(AIRequest.class)))
                .thenReturn(AIResponse.of(
                        "pg-1",
                        AIProviderId.of("stub"),
                        "stub",
                        """
                        NARRATIVE: Steady climb.
                        MOTIVATION: Keep going.
                        ENCOURAGEMENT: You got this.
                        EXPLANATION: Tips matter because consistency compounds.
                        """,
                        AIUsage.of(4, 8)));

        ProgressEnrichment enrichment = adapter.enrichProgress("{\"overallProgress\":40}");
        assertEquals("stub", enrichment.providerId());
        assertEquals(CareerCoachPromptFactory.PROGRESS_PROMPT_NAME, enrichment.promptName());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertTrue(enrichment.narrative().orElse("").contains("Steady climb"));
        assertTrue(enrichment.motivation().orElse("").contains("Keep going"));
        assertTrue(enrichment.encouragement().orElse("").contains("You got this"));
        assertTrue(enrichment.explanation().orElse("").contains("consistency"));
    }
}
