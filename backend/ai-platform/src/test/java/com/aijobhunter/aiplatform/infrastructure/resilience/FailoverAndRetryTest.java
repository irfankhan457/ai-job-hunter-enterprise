package com.aijobhunter.aiplatform.infrastructure.resilience;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aiplatform.domain.AIError;
import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.AIUsage;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import com.aijobhunter.aiplatform.infrastructure.metrics.InMemoryAIProviderMetrics;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class FailoverAndRetryTest {

    @Test
    void retriesThenSucceeds() {
        AtomicInteger calls = new AtomicInteger();
        ChatProvider flaky = new ChatProvider() {
            @Override
            public AIProviderId id() {
                return AIProviderId.of("flaky");
            }

            @Override
            public AIProviderCapabilities capabilities() {
                return AIProviderCapabilities.of(true, true, false, false, java.util.Set.of("m"));
            }

            @Override
            public AIProviderConfiguration configuration() {
                return AIProviderConfiguration.builder(id()).maxRetries(2).build();
            }

            @Override
            public boolean isAvailable() {
                return true;
            }

            @Override
            public AIResponse chat(AIRequest request) {
                if (calls.incrementAndGet() < 3) {
                    throw AIError.rateLimited(id());
                }
                return AIResponse.of(request.requestId(), id(), "m", "ok", AIUsage.empty());
            }
        };
        InMemoryAIProviderMetrics metrics = new InMemoryAIProviderMetrics();
        RetryingChatProvider retrying = new RetryingChatProvider(flaky, 3, Duration.ofMillis(1), metrics);
        AIResponse response = retrying.chat(AIRequest.builder().userPrompt("hi").build());
        assertEquals("ok", response.content());
        assertEquals(2, metrics.counter("ai.retry.flaky"));
    }

    @Test
    void failoversToNextProvider() {
        ChatProvider down = failing("primary");
        ChatProvider up = new ChatProvider() {
            @Override
            public AIProviderId id() {
                return AIProviderId.of("secondary");
            }

            @Override
            public AIProviderCapabilities capabilities() {
                return AIProviderCapabilities.of(true, true, false, false, java.util.Set.of("m"));
            }

            @Override
            public AIProviderConfiguration configuration() {
                return AIProviderConfiguration.builder(id()).build();
            }

            @Override
            public boolean isAvailable() {
                return true;
            }

            @Override
            public AIResponse chat(AIRequest request) {
                return new AIResponse(
                        request.requestId(), id(), "m", "fallback", AIUsage.empty(), Instant.now(), Map.of());
            }
        };
        InMemoryAIProviderMetrics metrics = new InMemoryAIProviderMetrics();
        FailoverChatProvider failover = new FailoverChatProvider(List.of(down, up), metrics);
        AIResponse response = failover.chat(AIRequest.builder().userPrompt("x").build());
        assertEquals("fallback", response.content());
        assertTrue(metrics.counter("ai.failover.primary.to.secondary") >= 1);
    }

    @Test
    void failoverExhausted() {
        FailoverChatProvider failover =
                new FailoverChatProvider(List.of(failing("a"), failing("b")), new InMemoryAIProviderMetrics());
        assertThrows(
                AIError.class, () -> failover.chat(AIRequest.builder().userPrompt("x").build()));
    }

    private static ChatProvider failing(String id) {
        AIProviderId pid = AIProviderId.of(id);
        return new ChatProvider() {
            @Override
            public AIProviderId id() {
                return pid;
            }

            @Override
            public AIProviderCapabilities capabilities() {
                return AIProviderCapabilities.of(true, true, false, false, java.util.Set.of("m"));
            }

            @Override
            public AIProviderConfiguration configuration() {
                return AIProviderConfiguration.builder(pid).build();
            }

            @Override
            public boolean isAvailable() {
                return true;
            }

            @Override
            public AIResponse chat(AIRequest request) {
                throw AIError.unavailable(pid, "down");
            }
        };
    }
}
