package com.aijobhunter.ai.infrastructure;

import com.aijobhunter.ai.gateway.LlmProvider;
import com.aijobhunter.ai.gateway.LlmRequest;
import com.aijobhunter.ai.gateway.LlmResponse;
import com.aijobhunter.common.port.AiProvider;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Bridges common {@link AiProvider} port to module-local {@link LlmProvider} implementations.
 */
@Component
public class AiProviderAdapter implements AiProvider {

    private final Map<String, LlmProvider> providers;
    private final String activeProviderId;

    public AiProviderAdapter(
            List<LlmProvider> providerList, @Value("${app.ai.provider:spring-ai-xai}") String activeProviderId) {
        this.providers = providerList.stream()
                .collect(Collectors.toMap(LlmProvider::id, Function.identity(), (a, b) -> a));
        this.activeProviderId = activeProviderId;
    }

    @Override
    public String id() {
        return activeProviderId;
    }

    @Override
    public AiCompletionResult complete(AiCompletionCommand command) {
        LlmProvider provider = providers.get(activeProviderId);
        if (provider == null) {
            throw new IllegalStateException("No LlmProvider registered for id=" + activeProviderId);
        }
        LlmResponse response = provider.complete(
                LlmRequest.of(command.feature(), command.systemPrompt(), command.userPrompt()));
        return new AiCompletionResult(
                response.content(),
                response.promptTokens(),
                response.completionTokens(),
                response.model() != null ? response.model() : activeProviderId);
    }
}
