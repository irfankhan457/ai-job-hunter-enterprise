package com.aijobhunter.aiplatform.infrastructure.factory;

import com.aijobhunter.aiplatform.application.port.AIProviderFactory;
import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.application.port.AIProviderRegistry;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.provider.AIProvider;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import com.aijobhunter.aiplatform.infrastructure.resilience.FailoverChatProvider;
import com.aijobhunter.aiplatform.infrastructure.resilience.RetryingChatProvider;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DefaultAIProviderFactory implements AIProviderFactory {

    private final AIProviderRegistry registry;
    private final AIProviderMetrics metrics;

    public DefaultAIProviderFactory(AIProviderRegistry registry, AIProviderMetrics metrics) {
        this.registry = Objects.requireNonNull(registry);
        this.metrics = metrics;
    }

    @Override
    public Optional<AIProvider> create(AIProviderId id) {
        return registry.find(id);
    }

    @Override
    public Optional<ChatProvider> createChat(AIProviderId id) {
        return registry.findChat(id).map(p -> wrapRetry(p));
    }

    @Override
    public ChatProvider createChatWithFailover(AIProviderId primary, List<AIProviderId> fallbacks) {
        List<ChatProvider> chain = new ArrayList<>();
        registry.findChat(primary).ifPresent(p -> chain.add(wrapRetry(p)));
        if (fallbacks != null) {
            for (AIProviderId fb : fallbacks) {
                registry.findChat(fb).ifPresent(p -> chain.add(wrapRetry(p)));
            }
        }
        if (chain.isEmpty()) {
            throw new IllegalStateException("No chat providers available for failover chain");
        }
        return new FailoverChatProvider(chain, metrics);
    }

    private ChatProvider wrapRetry(ChatProvider provider) {
        int retries = provider.configuration().maxRetries() + 1;
        return new RetryingChatProvider(provider, retries, Duration.ofMillis(25), metrics);
    }
}
