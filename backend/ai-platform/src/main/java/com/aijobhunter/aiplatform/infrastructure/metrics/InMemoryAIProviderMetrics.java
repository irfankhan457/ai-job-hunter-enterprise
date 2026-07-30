package com.aijobhunter.aiplatform.infrastructure.metrics;

import com.aijobhunter.aiplatform.application.port.AIProviderMetrics;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class InMemoryAIProviderMetrics implements AIProviderMetrics {

    private final ConcurrentHashMap<String, LongAdder> counters = new ConcurrentHashMap<>();

    @Override
    public void recordRequest(AIProviderId id, boolean success, Duration duration, int totalTokens) {
        increment("ai.request." + id.value() + "." + success);
        counters.computeIfAbsent("ai.tokens." + id.value(), k -> new LongAdder()).add(totalTokens);
        counters
                .computeIfAbsent("ai.duration.ms." + id.value(), k -> new LongAdder())
                .add(duration == null ? 0 : duration.toMillis());
    }

    @Override
    public void recordRetry(AIProviderId id) {
        increment("ai.retry." + id.value());
    }

    @Override
    public void recordFailover(AIProviderId from, AIProviderId to) {
        increment("ai.failover." + from.value() + ".to." + to.value());
    }

    @Override
    public long counter(String name) {
        LongAdder a = counters.get(name);
        return a == null ? 0L : a.sum();
    }

    @Override
    public Map<String, Long> snapshot() {
        return counters.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, e -> e.getValue().sum()));
    }

    private void increment(String name) {
        counters.computeIfAbsent(name, k -> new LongAdder()).increment();
    }
}
