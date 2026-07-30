package com.aijobhunter.aiplatform.infrastructure.resilience;

import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.domain.AIError;
import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tries providers in order until one succeeds.
 */
public final class FailoverChatProvider implements ChatProvider {

    private final List<ChatProvider> chain;
    private final AIProviderMetrics metrics;

    public FailoverChatProvider(List<ChatProvider> chain, AIProviderMetrics metrics) {
        if (chain == null || chain.isEmpty()) {
            throw new IllegalArgumentException("failover chain required");
        }
        this.chain = List.copyOf(chain);
        this.metrics = metrics;
    }

    @Override
    public AIProviderId id() {
        return chain.getFirst().id();
    }

    @Override
    public AIProviderCapabilities capabilities() {
        return chain.getFirst().capabilities();
    }

    @Override
    public AIProviderConfiguration configuration() {
        return chain.getFirst().configuration();
    }

    @Override
    public boolean isAvailable() {
        return chain.stream().anyMatch(ChatProvider::isAvailable);
    }

    @Override
    public AIResponse chat(AIRequest request) {
        List<AIError> errors = new ArrayList<>();
        ChatProvider previous = null;
        for (ChatProvider provider : chain) {
            if (!provider.isAvailable()) {
                continue;
            }
            try {
                if (previous != null && metrics != null) {
                    metrics.recordFailover(previous.id(), provider.id());
                }
                return provider.chat(request);
            } catch (AIError e) {
                errors.add(e);
                previous = provider;
            }
        }
        String msg = errors.isEmpty()
                ? "No available AI providers in failover chain"
                : "All providers failed: "
                        + errors.stream().map(e -> e.providerId() + "=" + e.getMessage()).toList();
        throw new AIError("AI_FAILOVER_EXHAUSTED", msg, id(), false);
    }

    public List<ChatProvider> chain() {
        return chain;
    }
}
