package com.aijobhunter.aiplatform.application.port;

import com.aijobhunter.aiplatform.domain.AIProviderId;
import java.time.Duration;
import java.util.Map;

public interface AIProviderMetrics {

    void recordRequest(AIProviderId id, boolean success, Duration duration, int totalTokens);

    void recordRetry(AIProviderId id);

    void recordFailover(AIProviderId from, AIProviderId to);

    long counter(String name);

    Map<String, Long> snapshot();
}
