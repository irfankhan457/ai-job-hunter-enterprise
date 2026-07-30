package com.aijobhunter.aiplatform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aiplatform.application.port.AIProviderFactory;
import com.aijobhunter.aiplatform.application.port.AIProviderHealth;
import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.application.port.AIProviderRegistry;
import com.aijobhunter.aiplatform.application.port.PromptRegistry;
import com.aijobhunter.aiplatform.application.port.PromptRenderer;
import com.aijobhunter.aiplatform.application.service.AIChatGateway;
import com.aijobhunter.aiplatform.config.AIPlatformConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = AIPlatformIntegrationTest.TestApp.class)
@TestPropertySource(
        properties = {
            "app.ai-platform.providers=stub,openai,gemini,claude,ollama",
            "app.ai-platform.default-provider=stub"
        })
class AIPlatformIntegrationTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(AIPlatformConfiguration.class)
    static class TestApp {
    }

    @Autowired
    AIProviderRegistry registry;

    @Autowired
    AIProviderFactory factory;

    @Autowired
    AIChatGateway gateway;

    @Autowired
    AIProviderHealth health;

    @Autowired
    AIProviderMetrics metrics;

    @Autowired
    PromptRegistry promptRegistry;

    @Autowired
    PromptRenderer promptRenderer;

    @Test
    void registersBuiltInsAndChatsViaStub() {
        assertTrue(registry.find(AIProviderId.of("stub")).isPresent());
        assertTrue(registry.find(AIProviderId.of("openai")).isPresent());
        assertTrue(registry.find(AIProviderId.of("gemini")).isPresent());
        assertTrue(registry.find(AIProviderId.of("claude")).isPresent());
        assertTrue(registry.find(AIProviderId.of("ollama")).isPresent());

        // Without env keys, cloud providers unavailable; stub is available
        assertTrue(registry.find(AIProviderId.of("stub")).orElseThrow().isAvailable());
        assertFalse(registry.find(AIProviderId.of("openai")).orElseThrow().isAvailable());

        var response = gateway.chat(
                AIProviderId.of("stub"), AIRequest.builder().userPrompt("hello").build());
        assertEquals("stub:hello", response.content());
        assertTrue(metrics.counter("ai.request.stub.true") >= 1);

        assertEquals(
                AIProviderHealth.Status.UP, health.check(AIProviderId.of("stub")).status());
        assertEquals(
                AIProviderHealth.Status.DEGRADED,
                health.check(AIProviderId.of("openai")).status());
    }

    @Test
    void failoverEndsOnStub() {
        var chat = factory.createChatWithFailover(
                AIProviderId.of("openai"),
                List.of(AIProviderId.of("gemini"), AIProviderId.of("stub")));
        var response = chat.chat(AIRequest.builder().userPrompt("world").build());
        assertEquals("stub:world", response.content());
    }

    @Test
    void promptVersioning() {
        promptRegistry.register(new PromptTemplate(
                "generic.echo", PromptVersion.of(1, 0, 0), "Say: {{ value }}", "generic template"));
        var tpl = promptRegistry.findLatest("generic.echo").orElseThrow();
        assertEquals("Say: 42", promptRenderer.render(tpl, Map.of("value", "42")));
    }
}
