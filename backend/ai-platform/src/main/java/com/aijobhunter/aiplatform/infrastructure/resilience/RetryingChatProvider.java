package com.aijobhunter.aiplatform.infrastructure.resilience;

import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.domain.AIError;
import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import java.time.Duration;
import java.util.Objects;

public final class RetryingChatProvider implements ChatProvider {

    private final ChatProvider delegate;
    private final int maxAttempts;
    private final Duration initialBackoff;
    private final AIProviderMetrics metrics;

    public RetryingChatProvider(
            ChatProvider delegate, int maxAttempts, Duration initialBackoff, AIProviderMetrics metrics) {
        this.delegate = Objects.requireNonNull(delegate);
        this.maxAttempts = Math.max(1, maxAttempts);
        this.initialBackoff = initialBackoff == null ? Duration.ofMillis(50) : initialBackoff;
        this.metrics = metrics;
    }

    @Override
    public AIProviderId id() {
        return delegate.id();
    }

    @Override
    public AIProviderCapabilities capabilities() {
        return delegate.capabilities();
    }

    @Override
    public AIProviderConfiguration configuration() {
        return delegate.configuration();
    }

    @Override
    public boolean isAvailable() {
        return delegate.isAvailable();
    }

    @Override
    public AIResponse chat(AIRequest request) {
        AIError last = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return delegate.chat(request);
            } catch (AIError e) {
                last = e;
                if (!e.retryable() || attempt == maxAttempts) {
                    throw e;
                }
                if (metrics != null) {
                    metrics.recordRetry(id());
                }
                sleep(initialBackoff.multipliedBy(attempt));
            }
        }
        throw last == null ? AIError.unavailable(id(), "retry exhausted") : last;
    }

    private static void sleep(Duration d) {
        try {
            Thread.sleep(Math.max(1, d.toMillis()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AIError("AI_INTERRUPTED", "Interrupted during retry", null, false, e);
        }
    }
}
