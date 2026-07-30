package com.aijobhunter.aiplatform.application.port;

import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.provider.AIProvider;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import java.util.List;
import java.util.Optional;

public interface AIProviderFactory {

    Optional<AIProvider> create(AIProviderId id);

    Optional<ChatProvider> createChat(AIProviderId id);

    /**
     * Builds a chat provider that tries primary then ordered fallbacks.
     */
    ChatProvider createChatWithFailover(AIProviderId primary, List<AIProviderId> fallbacks);
}
