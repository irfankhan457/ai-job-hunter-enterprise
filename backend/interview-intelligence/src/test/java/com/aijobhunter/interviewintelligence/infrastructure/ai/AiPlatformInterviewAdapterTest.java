package com.aijobhunter.interviewintelligence.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aiplatform.application.port.AIProviderFactory;
import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.application.port.AIProviderRegistry;
import com.aijobhunter.aiplatform.application.port.PromptRegistry;
import com.aijobhunter.aiplatform.application.service.AIChatGateway;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.AIUsage;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import com.aijobhunter.aiplatform.infrastructure.prompt.InMemoryPromptRegistry;
import com.aijobhunter.aiplatform.infrastructure.prompt.SimplePromptRenderer;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.ModelAnswerCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.ModelAnswerResult;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueResult;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.QuestionEnrichmentCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.QuestionEnrichmentResult;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AiPlatformInterviewAdapterTest {

    AiPlatformInterviewAdapter adapter;
    FakeGateway gateway;

    @BeforeEach
    void setUp() {
        gateway = new FakeGateway();
        PromptRegistry registry = new InMemoryPromptRegistry();
        adapter = new AiPlatformInterviewAdapter(
                gateway, registry, new SimplePromptRenderer(), "stub", "stub");
        adapter.registerPrompts();
    }

    @Test
    void parsesStructuredSections() {
        gateway.nextContent =
                """
                IMPROVED:
                Clearer wording of the same ownership question.
                FOLLOWUPS:
                - How did you measure success?
                - What would you do differently?
                HINTS:
                - Use STAR
                TOPICS:
                - ownership
                DIFFICULTY:
                Medium due to multi-faceted judgment
                INTENT:
                Assess end-to-end ownership
                """;
        Optional<QuestionEnrichmentResult> result = adapter.enrichQuestion(new QuestionEnrichmentCommand(
                "Walk me through how you take ownership of a feature.",
                QuestionCategory.ROLE,
                Difficulty.MEDIUM,
                "Ada | Eng",
                "SWE @ Acme",
                "java,spring",
                "SENIOR"));
        assertTrue(result.isPresent());
        assertTrue(result.get().improvedWording().contains("Clearer wording"));
        assertEquals(2, result.get().followUpQuestions().size());
        assertEquals(1, result.get().interviewHints().size());
        assertEquals("Assess end-to-end ownership", result.get().questionIntent());
        assertEquals(AiPlatformInterviewAdapter.PROMPT_ENRICH, result.get().promptName());
    }

    @Test
    void fallsBackToStubChatOnFailoverFailure() {
        gateway.failFailover = true;
        gateway.nextContent = "IMPROVED:\nFallback wording\n";
        Optional<QuestionEnrichmentResult> result = adapter.enrichQuestion(new QuestionEnrichmentCommand(
                "Q", QuestionCategory.BEHAVIORAL, Difficulty.EASY, "p", "j", "java", "MID"));
        assertTrue(result.isPresent());
        assertTrue(gateway.usedChatDirectly);
        assertTrue(result.get().improvedWording().contains("Fallback"));
    }

    @Test
    void parsesModelAnswerSections() {
        gateway.nextContent =
                """
                ANSWER:
                In my last role I mediated a sprint conflict by facilitating a design review.
                KEY_POINTS:
                - Situation
                - Action
                - Result
                CONCEPTS:
                - Stakeholder alignment
                MISTAKES:
                - Blaming others without data
                FOLLOWUPS:
                - How did you measure success?
                DURATION:
                120
                """;
        Optional<ModelAnswerResult> result = adapter.generateModelAnswer(new ModelAnswerCommand(
                "Tell me about a conflict.",
                "Clearer wording of the conflict question",
                QuestionCategory.BEHAVIORAL,
                Difficulty.MEDIUM,
                "java",
                "Ada | Eng",
                "SWE @ Acme",
                "java",
                "SENIOR",
                "intent=collaboration"));
        assertTrue(result.isPresent());
        assertTrue(result.get().body().contains("design review"));
        assertEquals(3, result.get().keyDiscussionPoints().size());
        assertEquals(1, result.get().importantConcepts().size());
        assertEquals(1, result.get().commonMistakes().size());
        assertEquals(1, result.get().followUpTopics().size());
        assertEquals(120, result.get().suggestedDurationSec());
        assertEquals(AiPlatformInterviewAdapter.PROMPT_MODEL_ANSWER, result.get().promptName());
        assertEquals("1.1.0", result.get().promptVersion());
    }

    @Test
    void modelAnswerFallsBackOnFailoverFailure() {
        gateway.failFailover = true;
        gateway.nextContent = "ANSWER:\nFallback narrative body\nKEY_POINTS:\n- a\nDURATION:\n60\n";
        Optional<ModelAnswerResult> result = adapter.generateModelAnswer(new ModelAnswerCommand(
                "Q", "", QuestionCategory.ROLE, Difficulty.HARD, "spring", "p", "j", "java", "MID", ""));
        assertTrue(result.isPresent());
        assertTrue(gateway.usedChatDirectly);
        assertTrue(result.get().body().contains("Fallback narrative"));
        assertEquals(60, result.get().suggestedDurationSec());
    }

    @Test
    void parsesPracticeCritiqueSections() {
        gateway.nextContent =
                """
                OVERALL:
                78
                TECHNICAL:
                80
                COMPLETENESS:
                70
                COMMUNICATION:
                85
                SUMMARY:
                Solid structure with room to deepen technical trade-offs.
                STRENGTHS:
                - Clear STAR structure
                WEAKNESSES:
                - Limited metrics
                MISSING:
                - Scalability discussion
                SUGGESTIONS:
                - Quantify impact
                PRACTICE:
                - Rehearse with metrics
                """;
        Optional<PracticeCritiqueResult> result = adapter.critiquePracticeAnswer(new PracticeCritiqueCommand(
                "Tell me about a conflict.",
                "Clearer conflict question",
                "Model answer about mediation",
                "I facilitated a design review and resolved the conflict",
                QuestionCategory.BEHAVIORAL,
                Difficulty.MEDIUM,
                "Ada | Eng",
                "SWE @ Acme",
                "java",
                "SENIOR"));
        assertTrue(result.isPresent());
        assertEquals(78.0, result.get().overallScore());
        assertEquals(80.0, result.get().technicalAccuracy());
        assertEquals(1, result.get().strengths().size());
        assertEquals(1, result.get().missingConcepts().size());
        assertEquals(AiPlatformInterviewAdapter.PROMPT_CRITIQUE, result.get().promptName());
    }

    @Test
    void critiqueFallsBackOnFailoverFailure() {
        gateway.failFailover = true;
        gateway.nextContent = "OVERALL:\n60\nSUMMARY:\nFallback critique summary\nSTRENGTHS:\n- ok\n";
        Optional<PracticeCritiqueResult> result = adapter.critiquePracticeAnswer(new PracticeCritiqueCommand(
                "Q", "", "model", "user answer text", QuestionCategory.ROLE, Difficulty.EASY, "p", "j", "java", "MID"));
        assertTrue(result.isPresent());
        assertTrue(gateway.usedChatDirectly);
        assertEquals(60.0, result.get().overallScore());
        assertTrue(result.get().evaluationSummary().contains("Fallback"));
    }

    /** Minimal gateway stub — avoids constructing real registry/factory graph. */
    static final class FakeGateway extends AIChatGateway {
        String nextContent = "";
        boolean failFailover;
        boolean usedChatDirectly;

        FakeGateway() {
            super(new NoopRegistry(), new NoopFactory(), null);
        }

        @Override
        public AIResponse chat(AIProviderId providerId, AIRequest request) {
            usedChatDirectly = true;
            return AIResponse.of("r1", providerId, "stub-model", nextContent, AIUsage.of(10, 20));
        }

        @Override
        public AIResponse chatWithFailover(AIProviderId primary, List<AIProviderId> fallbacks, AIRequest request) {
            if (failFailover) {
                throw new IllegalStateException("primary down");
            }
            return AIResponse.of("r1", primary, "stub-model", nextContent, AIUsage.of(10, 20));
        }
    }

    static final class NoopRegistry implements AIProviderRegistry {
        @Override
        public void register(com.aijobhunter.aiplatform.domain.provider.AIProvider provider) {
        }

        @Override
        public Optional<com.aijobhunter.aiplatform.domain.provider.AIProvider> find(AIProviderId id) {
            return Optional.empty();
        }

        @Override
        public Optional<ChatProvider> findChat(AIProviderId id) {
            return Optional.empty();
        }

        @Override
        public Optional<com.aijobhunter.aiplatform.domain.provider.CompletionProvider> findCompletion(AIProviderId id) {
            return Optional.empty();
        }

        @Override
        public Optional<com.aijobhunter.aiplatform.domain.provider.EmbeddingProvider> findEmbedding(AIProviderId id) {
            return Optional.empty();
        }

        @Override
        public Optional<com.aijobhunter.aiplatform.domain.provider.StreamingProvider> findStreaming(AIProviderId id) {
            return Optional.empty();
        }

        @Override
        public java.util.Collection<com.aijobhunter.aiplatform.domain.provider.AIProvider> list() {
            return List.of();
        }

        @Override
        public java.util.Collection<com.aijobhunter.aiplatform.domain.provider.AIProvider> listAvailable() {
            return List.of();
        }
    }

    static final class NoopFactory implements AIProviderFactory {
        @Override
        public Optional<com.aijobhunter.aiplatform.domain.provider.AIProvider> create(AIProviderId id) {
            return Optional.empty();
        }

        @Override
        public Optional<ChatProvider> createChat(AIProviderId id) {
            return Optional.empty();
        }

        @Override
        public ChatProvider createChatWithFailover(AIProviderId primary, List<AIProviderId> fallbacks) {
            throw new UnsupportedOperationException();
        }
    }
}
