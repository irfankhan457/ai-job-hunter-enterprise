package com.aijobhunter.agent.orchestrator.infrastructure.metrics;

import com.aijobhunter.agent.orchestrator.application.port.OrchestratorMetrics;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class InMemoryOrchestratorMetrics implements OrchestratorMetrics {

    private final ConcurrentHashMap<String, LongAdder> counters = new ConcurrentHashMap<>();

    @Override
    public void recordOrchestration(String planId, OrchestrationStatus status, Duration duration) {
        increment(
                "orchestration.executions",
                Map.of("plan", planId == null ? "unknown" : planId, "status", status.name()));
        counters
                .computeIfAbsent("orchestration.duration.ms." + planId, k -> new LongAdder())
                .add(duration == null ? 0 : duration.toMillis());
    }

    @Override
    public void increment(String name, Map<String, String> tags) {
        String key = name + format(tags);
        counters.computeIfAbsent(key, k -> new LongAdder()).increment();
    }

    @Override
    public long counter(String name) {
        LongAdder a = counters.get(name);
        return a == null ? 0L : a.sum();
    }

    private static String format(Map<String, String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        tags.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> sb.append('|').append(e.getKey()).append('=').append(e.getValue()));
        return sb.toString();
    }
}
