package com.aijobhunter.aiplatform.application.service;

import com.aijobhunter.aiplatform.application.port.AIProviderFactory;
import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.application.port.AIProviderRegistry;
import com.aijobhunter.aiplatform.domain.AIError;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;

/**
 * Application entry for chat with metrics + optional failover.
 * This is the preferred entry for other modules (not raw adapters).
 */
@Service
public class AIChatGateway {

    private final AIProviderRegistry registry;
    private final AIProviderFactory factory;
    private final AIProviderMetrics metrics;

    public AIChatGateway(AIProviderRegistry registry, AIProviderFactory factory, AIProviderMetrics metrics) {
        this.registry = Objects.requireNonNull(registry);
        this.factory = Objects.requireNonNull(factory);
        this.metrics = metrics;
    }

    public AIResponse chat(AIProviderId providerId, AIRequest request) {
        ChatProvider provider = factory
                .createChat(providerId)
                .orElseThrow(() -> AIError.unavailable(providerId, "Chat provider not registered: " + providerId));
        return timed(provider, request);
    }

    public AIResponse chatWithFailover(AIProviderId primary, List<AIProviderId> fallbacks, AIRequest request) {
        ChatProvider provider = factory.createChatWithFailover(primary, fallbacks);
        return timed(provider, request);
    }

    public AIResponse stream(AIProviderId providerId, AIRequest request, Consumer<String> onChunk) {
        var streaming = registry
                .findStreaming(providerId)
                .orElseThrow(() -> AIError.unavailable(providerId, "Streaming not supported: " + providerId));
        Instant start = Instant.now();
        try {
            AIResponse response = streaming.stream(request, onChunk);
            if (metrics != null) {
                metrics.recordRequest(
                        providerId, true, Duration.between(start, Instant.now()), response.usage().totalTokens());
            }
            return response;
        } catch (RuntimeException e) {
            if (metrics != null) {
                metrics.recordRequest(providerId, false, Duration.between(start, Instant.now()), 0);
            }
            throw e;
        }
    }

    private AIResponse timed(ChatProvider provider, AIRequest request) {
        Instant start = Instant.now();
        try {
            AIResponse response = provider.chat(request);
            if (metrics != null) {
                metrics.recordRequest(
                        provider.id(),
                        true,
                        Duration.between(start, Instant.now()),
                        response.usage().totalTokens());
            }
            return response;
        } catch (RuntimeException e) {
            if (metrics != null) {
                metrics.recordRequest(provider.id(), false, Duration.between(start, Instant.now()), 0);
            }
            throw e;
        }
    }
}
