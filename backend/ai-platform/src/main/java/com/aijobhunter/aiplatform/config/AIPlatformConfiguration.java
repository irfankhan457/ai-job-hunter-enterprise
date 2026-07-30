package com.aijobhunter.aiplatform.config;

import com.aijobhunter.aiplatform.application.port.AIProviderFactory;
import com.aijobhunter.aiplatform.application.port.AIProviderHealth;
import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.application.port.AIProviderRegistry;
import com.aijobhunter.aiplatform.application.port.CostCalculator;
import com.aijobhunter.aiplatform.application.port.PromptRegistry;
import com.aijobhunter.aiplatform.application.port.PromptRenderer;
import com.aijobhunter.aiplatform.application.port.TokenCounter;
import com.aijobhunter.aiplatform.application.service.AIChatGateway;
import com.aijobhunter.aiplatform.infrastructure.adapter.ClaudeChatAdapter;
import com.aijobhunter.aiplatform.infrastructure.adapter.GeminiChatAdapter;
import com.aijobhunter.aiplatform.infrastructure.adapter.OllamaChatAdapter;
import com.aijobhunter.aiplatform.infrastructure.adapter.OpenAiChatAdapter;
import com.aijobhunter.aiplatform.infrastructure.adapter.OpenAiEmbeddingAdapter;
import com.aijobhunter.aiplatform.infrastructure.adapter.StubChatAdapter;
import com.aijobhunter.aiplatform.infrastructure.cost.SimpleCostCalculator;
import com.aijobhunter.aiplatform.infrastructure.factory.DefaultAIProviderFactory;
import com.aijobhunter.aiplatform.infrastructure.health.DefaultAIProviderHealth;
import com.aijobhunter.aiplatform.infrastructure.http.HttpTransport;
import com.aijobhunter.aiplatform.infrastructure.metrics.InMemoryAIProviderMetrics;
import com.aijobhunter.aiplatform.infrastructure.prompt.InMemoryPromptRegistry;
import com.aijobhunter.aiplatform.infrastructure.prompt.SimplePromptRenderer;
import com.aijobhunter.aiplatform.infrastructure.registry.DefaultAIProviderRegistry;
import com.aijobhunter.aiplatform.infrastructure.token.SimpleTokenCounter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.util.Locale;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the AI platform. No business prompts or feature logic.
 */
@Configuration
@EnableConfigurationProperties(AIPlatformProperties.class)
public class AIPlatformConfiguration {

    @Bean
    @ConditionalOnMissingBean
    ObjectMapper aiPlatformObjectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Bean
    @ConditionalOnMissingBean
    HttpTransport httpTransport() {
        return new HttpTransport.JdkHttpTransport();
    }

    @Bean
    @ConditionalOnMissingBean
    TokenCounter tokenCounter() {
        return new SimpleTokenCounter();
    }

    @Bean
    @ConditionalOnMissingBean
    CostCalculator costCalculator() {
        return new SimpleCostCalculator();
    }

    @Bean
    @ConditionalOnMissingBean
    PromptRegistry promptRegistry() {
        return new InMemoryPromptRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    PromptRenderer promptRenderer() {
        return new SimplePromptRenderer();
    }

    @Bean
    @ConditionalOnMissingBean
    AIProviderMetrics aiProviderMetrics() {
        return new InMemoryAIProviderMetrics();
    }

    @Bean
    @ConditionalOnMissingBean
    AIProviderRegistry aiProviderRegistry() {
        return new DefaultAIProviderRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    AIProviderFactory aiProviderFactory(AIProviderRegistry registry, AIProviderMetrics metrics) {
        return new DefaultAIProviderFactory(registry, metrics);
    }

    @Bean
    @ConditionalOnMissingBean
    AIProviderHealth aiProviderHealth(AIProviderRegistry registry) {
        return new DefaultAIProviderHealth(registry);
    }

    @Bean
    @ConditionalOnMissingBean
    AIChatGateway aiChatGateway(
            AIProviderRegistry registry, AIProviderFactory factory, AIProviderMetrics metrics) {
        return new AIChatGateway(registry, factory, metrics);
    }

    @Bean
    AIPlatformBootstrap aiPlatformBootstrap(
            AIPlatformProperties properties,
            AIProviderRegistry registry,
            HttpTransport transport,
            ObjectMapper aiPlatformObjectMapper,
            TokenCounter tokenCounter,
            CostCalculator costCalculator) {
        return new AIPlatformBootstrap(
                properties, registry, transport, aiPlatformObjectMapper, tokenCounter, costCalculator);
    }

    public static final class AIPlatformBootstrap {
        private final AIPlatformProperties properties;
        private final AIProviderRegistry registry;
        private final HttpTransport transport;
        private final ObjectMapper mapper;
        private final TokenCounter tokenCounter;
        private final CostCalculator costCalculator;

        public AIPlatformBootstrap(
                AIPlatformProperties properties,
                AIProviderRegistry registry,
                HttpTransport transport,
                ObjectMapper mapper,
                TokenCounter tokenCounter,
                CostCalculator costCalculator) {
            this.properties = properties;
            this.registry = registry;
            this.transport = transport;
            this.mapper = mapper;
            this.tokenCounter = tokenCounter;
            this.costCalculator = costCalculator;
        }

        @PostConstruct
        public void registerBuiltIns() {
            for (String raw : properties.getProviders()) {
                if (raw == null || raw.isBlank()) {
                    continue;
                }
                switch (raw.trim().toLowerCase(Locale.ROOT)) {
                    case "openai" -> {
                        registry.register(new OpenAiChatAdapter(
                                OpenAiChatAdapter.defaultConfig(), transport, mapper, tokenCounter, costCalculator));
                        registry.register(new OpenAiEmbeddingAdapter(
                                OpenAiEmbeddingAdapter.defaultConfig(), transport, mapper));
                    }
                    case "gemini" -> registry.register(new GeminiChatAdapter(
                            GeminiChatAdapter.defaultConfig(), transport, mapper, tokenCounter, costCalculator));
                    case "claude" -> registry.register(new ClaudeChatAdapter(
                            ClaudeChatAdapter.defaultConfig(), transport, mapper, tokenCounter, costCalculator));
                    case "ollama" -> registry.register(new OllamaChatAdapter(
                            OllamaChatAdapter.defaultConfig(), transport, mapper, tokenCounter, costCalculator));
                    case "stub" -> registry.register(new StubChatAdapter("stub:"));
                    default -> {
                        // ignore unknown
                    }
                }
            }
            // Always ensure stub exists for local/tests if empty
            if (registry.list().isEmpty()) {
                registry.register(new StubChatAdapter("stub:"));
            }
        }
    }
}
