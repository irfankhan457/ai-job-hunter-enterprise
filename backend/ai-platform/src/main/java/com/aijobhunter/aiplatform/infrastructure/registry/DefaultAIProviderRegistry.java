package com.aijobhunter.aiplatform.infrastructure.registry;

import com.aijobhunter.aiplatform.application.port.AIProviderRegistry;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.provider.AIProvider;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import com.aijobhunter.aiplatform.domain.provider.CompletionProvider;
import com.aijobhunter.aiplatform.domain.provider.EmbeddingProvider;
import com.aijobhunter.aiplatform.domain.provider.StreamingProvider;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class DefaultAIProviderRegistry implements AIProviderRegistry {

    private final ConcurrentHashMap<String, AIProvider> providers = new ConcurrentHashMap<>();

    @Override
    public void register(AIProvider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("provider required");
        }
        providers.put(provider.id().value(), provider);
    }

    @Override
    public Optional<AIProvider> find(AIProviderId id) {
        return id == null ? Optional.empty() : Optional.ofNullable(providers.get(id.value()));
    }

    @Override
    public Optional<ChatProvider> findChat(AIProviderId id) {
        return find(id).filter(ChatProvider.class::isInstance).map(ChatProvider.class::cast);
    }

    @Override
    public Optional<CompletionProvider> findCompletion(AIProviderId id) {
        return find(id).filter(CompletionProvider.class::isInstance).map(CompletionProvider.class::cast);
    }

    @Override
    public Optional<EmbeddingProvider> findEmbedding(AIProviderId id) {
        return find(id).filter(EmbeddingProvider.class::isInstance).map(EmbeddingProvider.class::cast);
    }

    @Override
    public Optional<StreamingProvider> findStreaming(AIProviderId id) {
        return find(id).filter(StreamingProvider.class::isInstance).map(StreamingProvider.class::cast);
    }

    @Override
    public Collection<AIProvider> list() {
        return providers.values().stream().toList();
    }

    @Override
    public Collection<AIProvider> listAvailable() {
        return providers.values().stream().filter(AIProvider::isAvailable).toList();
    }
}
