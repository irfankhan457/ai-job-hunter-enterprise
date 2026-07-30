package com.aijobhunter.aiplatform.infrastructure.adapter;

import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.AIUsage;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import com.aijobhunter.aiplatform.domain.provider.CompletionProvider;
import com.aijobhunter.aiplatform.domain.provider.StreamingProvider;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Deterministic in-process adapter for tests and local failover demos (no network).
 */
public final class StubChatAdapter implements ChatProvider, CompletionProvider, StreamingProvider {

    public static final AIProviderId ID = AIProviderId.of("stub");

    private final AIProviderConfiguration configuration;
    private final String prefix;

    public StubChatAdapter(String prefix) {
        this.prefix = prefix == null ? "stub:" : prefix;
        this.configuration = AIProviderConfiguration.builder(ID)
                .enabled(true)
                .defaultModel("stub-model")
                .baseUrl("local://stub")
                .build();
    }

    @Override
    public AIProviderId id() {
        return ID;
    }

    @Override
    public AIProviderCapabilities capabilities() {
        return AIProviderCapabilities.of(true, true, false, true, Set.of("stub-model"));
    }

    @Override
    public AIProviderConfiguration configuration() {
        return configuration;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public AIResponse chat(AIRequest request) {
        String user = request.userPrompt().orElseGet(() -> request.messages().isEmpty()
                ? ""
                : request.messages().getLast().content());
        String content = prefix + user;
        return new AIResponse(
                request.requestId(),
                ID,
                "stub-model",
                content,
                AIUsage.of(user.length() / 4, content.length() / 4),
                Instant.now(),
                Map.of("adapter", "stub"));
    }

    @Override
    public AIResponse complete(AIRequest request) {
        return chat(request);
    }

    @Override
    public AIResponse stream(AIRequest request, Consumer<String> onChunk) {
        AIResponse response = chat(request);
        if (onChunk != null) {
            onChunk.accept(response.content());
        }
        return response;
    }
}
