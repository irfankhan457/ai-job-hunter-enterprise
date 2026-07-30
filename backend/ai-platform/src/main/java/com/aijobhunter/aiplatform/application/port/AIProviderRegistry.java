package com.aijobhunter.aiplatform.application.port;

import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.provider.AIProvider;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import com.aijobhunter.aiplatform.domain.provider.CompletionProvider;
import com.aijobhunter.aiplatform.domain.provider.EmbeddingProvider;
import com.aijobhunter.aiplatform.domain.provider.StreamingProvider;
import java.util.Collection;
import java.util.Optional;

public interface AIProviderRegistry {

    void register(AIProvider provider);

    Optional<AIProvider> find(AIProviderId id);

    Optional<ChatProvider> findChat(AIProviderId id);

    Optional<CompletionProvider> findCompletion(AIProviderId id);

    Optional<EmbeddingProvider> findEmbedding(AIProviderId id);

    Optional<StreamingProvider> findStreaming(AIProviderId id);

    Collection<AIProvider> list();

    Collection<AIProvider> listAvailable();
}
