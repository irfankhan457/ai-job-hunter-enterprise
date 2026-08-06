package com.aijobhunter.coverletterintelligence.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterOptimizationEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterReviewEnrichment;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CoverLetterAIAdapterTest {

    @Mock
    AIChatGateway chatGateway;

    @Mock
    PromptRegistry promptRegistry;

    @Mock
    PromptRenderer promptRenderer;

    CoverLetterPromptFactory promptFactory;
    CoverLetterAIAdapter adapter;

    @BeforeEach
    void setUp() {
        promptFactory = new CoverLetterPromptFactory(promptRegistry, promptRenderer);
        adapter = new CoverLetterAIAdapter(chatGateway, promptFactory, "stub", "openai,stub");
    }

    @Test
    void aiModeParsesAllSections() {
        PromptTemplate template = new PromptTemplate(
                CoverLetterPromptFactory.GENERATE_PROMPT_NAME,
                CoverLetterPromptFactory.GENERATE_PROMPT_VERSION,
                "Draft: {{ draft }}",
                "test");
        when(promptRegistry.find(
                        CoverLetterPromptFactory.GENERATE_PROMPT_NAME,
                        CoverLetterPromptFactory.GENERATE_PROMPT_VERSION))
                .thenReturn(Optional.of(template));
        when(promptRenderer.render(eq(template), any())).thenReturn("rendered prompt");

        String content = """
                GREETING: Dear Acme Team,
                OPENING: Polished opening sentence.
                EXPERIENCE_SUMMARY: Six years of backend work.
                MATCHING_SKILLS: Strong Java overlap.
                ACHIEVEMENTS: Delivered reliable systems.
                COMPANY_ALIGNMENT: Excited about Acme's mission.
                CLOSING: Sincerely, Alex
                """;
        AIResponse response = AIResponse.of(
                "req-cl-1", AIProviderId.of("stub"), "stub-model", content, AIUsage.of(12, 24));
        when(chatGateway.chatWithFailover(any(), any(), any(AIRequest.class))).thenReturn(response);

        CoverLetterEnrichment enrichment = adapter.enrich("{\"greeting\":\"Dear Hiring Manager,\"}");

        assertEquals("stub", enrichment.providerId());
        assertEquals(CoverLetterPromptFactory.GENERATE_PROMPT_NAME, enrichment.promptName());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertEquals("req-cl-1", enrichment.requestId());
        assertEquals(36, enrichment.tokensUsed());
        assertTrue(enrichment.greeting().orElse("").contains("Acme Team"));
        assertTrue(enrichment.opening().orElse("").contains("Polished opening"));
        assertTrue(enrichment.experienceSummary().orElse("").contains("Six years"));
        assertTrue(enrichment.matchingSkills().orElse("").contains("Java"));
        assertTrue(enrichment.achievements().orElse("").contains("reliable"));
        assertTrue(enrichment.companyAlignment().orElse("").contains("Acme"));
        assertTrue(enrichment.closing().orElse("").contains("Alex"));
    }

    @Test
    void failoverToStubWhenPrimaryFails() {
        PromptTemplate template = new PromptTemplate(
                CoverLetterPromptFactory.GENERATE_PROMPT_NAME,
                PromptVersion.of(1, 0, 0),
                "Draft: {{ draft }}",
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
                        "GREETING: Dear Team,\nOPENING: Offline wording.\nCLOSING: Regards",
                        AIUsage.of(5, 10)));

        CoverLetterEnrichment enrichment = adapter.enrich("{}");

        assertEquals("stub", enrichment.providerId());
        assertEquals("req-fb", enrichment.requestId());
        assertTrue(enrichment.opening().orElse("").contains("Offline wording"));
    }

    @Test
    void returnsNoneWhenEnrichmentThrows() {
        when(promptRegistry.find(any(), any())).thenReturn(Optional.empty());
        when(promptRegistry.findLatest(any())).thenReturn(Optional.empty());

        CoverLetterEnrichment enrichment = adapter.enrich("{}");

        assertEquals("none", enrichment.providerId());
        assertEquals(CoverLetterPromptFactory.GENERATE_PROMPT_NAME, enrichment.promptName());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertTrue(enrichment.auditDetail().contains("ai.cover.letter.failed"));
    }

    @Test
    void extractSectionFindsBodyBetweenHeaders() {
        String content = "GREETING: Hello\nOPENING: Start here.\nCLOSING: Bye";
        assertEquals("Hello", CoverLetterAIAdapter.extractSection(content, "GREETING:").orElse(""));
        assertEquals("Start here.", CoverLetterAIAdapter.extractSection(content, "OPENING:").orElse(""));
        assertEquals("Bye", CoverLetterAIAdapter.extractSection(content, "CLOSING:").orElse(""));
    }

    @Test
    void optimizeParsesOptimizedBodyAndPromptVersion() {
        PromptTemplate template = new PromptTemplate(
                CoverLetterPromptFactory.OPTIMIZE_PROMPT_NAME,
                CoverLetterPromptFactory.OPTIMIZE_PROMPT_VERSION,
                "Context: {{ context }}",
                "test");
        when(promptRegistry.find(
                        CoverLetterPromptFactory.OPTIMIZE_PROMPT_NAME,
                        CoverLetterPromptFactory.OPTIMIZE_PROMPT_VERSION))
                .thenReturn(Optional.of(template));
        when(promptRenderer.render(eq(template), any())).thenReturn("optimize prompt");

        AIResponse response = AIResponse.of(
                "req-opt-1",
                AIProviderId.of("stub"),
                "stub-model",
                "OPTIMIZED_BODY: Dear Team,\nPolished letter body.\nSincerely, Alex",
                AIUsage.of(8, 16));
        when(chatGateway.chatWithFailover(any(), any(), any(AIRequest.class))).thenReturn(response);

        CoverLetterOptimizationEnrichment enrichment =
                adapter.optimize("{\"body\":\"Dear Hiring Manager\",\"scores\":{}}");

        assertEquals("stub", enrichment.providerId());
        assertEquals(CoverLetterPromptFactory.OPTIMIZE_PROMPT_NAME, enrichment.promptName());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertEquals("req-opt-1", enrichment.requestId());
        assertEquals(24, enrichment.tokensUsed());
        assertTrue(enrichment.optimizedBody().orElse("").contains("Polished letter body"));
    }

    @Test
    void optimizeReturnsNoneWhenPromptMissing() {
        when(promptRegistry.find(any(), any())).thenReturn(Optional.empty());
        when(promptRegistry.findLatest(any())).thenReturn(Optional.empty());

        CoverLetterOptimizationEnrichment enrichment = adapter.optimize("{}");
        assertEquals("none", enrichment.providerId());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertTrue(enrichment.auditDetail().contains("ai.cover.letter.optimize.failed"));
    }

    @Test
    void reviewParsesExplanationAndPromptVersion() {
        PromptTemplate template = new PromptTemplate(
                CoverLetterPromptFactory.REVIEW_PROMPT_NAME,
                CoverLetterPromptFactory.REVIEW_PROMPT_VERSION,
                "Context: {{ context }}",
                "test");
        when(promptRegistry.find(
                        CoverLetterPromptFactory.REVIEW_PROMPT_NAME,
                        CoverLetterPromptFactory.REVIEW_PROMPT_VERSION))
                .thenReturn(Optional.of(template));
        when(promptRenderer.render(eq(template), any())).thenReturn("review prompt");

        AIResponse response = AIResponse.of(
                "req-rev-1",
                AIProviderId.of("stub"),
                "stub-model",
                "EXPLANATION: ATS keyword density is low; strengthen Java mentions already on profile.",
                AIUsage.of(6, 12));
        when(chatGateway.chatWithFailover(any(), any(), any(AIRequest.class))).thenReturn(response);

        CoverLetterReviewEnrichment enrichment = adapter.review("{\"ats\":{\"overallAtsScore\":55}}");

        assertEquals("stub", enrichment.providerId());
        assertEquals(CoverLetterPromptFactory.REVIEW_PROMPT_NAME, enrichment.promptName());
        assertEquals("1.0.0", enrichment.promptVersion());
        assertEquals("req-rev-1", enrichment.requestId());
        assertTrue(enrichment.explanation().orElse("").contains("keyword density"));
    }
}
