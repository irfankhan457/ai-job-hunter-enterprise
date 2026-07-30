package com.aijobhunter.agent.runtime.infrastructure.metrics;

import com.aijobhunter.agent.runtime.application.port.AgentMetrics;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentStatus;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public final class InMemoryAgentMetrics implements AgentMetrics {

    private final ConcurrentHashMap<String, LongAdder> counters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> durationsNanos = new ConcurrentHashMap<>();

    @Override
    public void recordExecution(AgentId agentId, AgentStatus status, Duration duration) {
        incrementCounter(
                "agent.executions",
                Map.of(
                        "agent", agentId.value(),
                        "status", status.name()));
        durationsNanos
                .computeIfAbsent("agent.duration." + agentId.value(), k -> new AtomicLong())
                .addAndGet(duration == null ? 0 : duration.toNanos());
    }

    @Override
    public void incrementCounter(String name, Map<String, String> tags) {
        String key = name + formatTags(tags);
        counters.computeIfAbsent(key, k -> new LongAdder()).increment();
    }

    @Override
    public long counterValue(String name) {
        LongAdder adder = counters.get(name);
        return adder == null ? 0L : adder.sum();
    }

    public long totalDurationNanos(AgentId agentId) {
        AtomicLong v = durationsNanos.get("agent.duration." + agentId.value());
        return v == null ? 0L : v.get();
    }

    private static String formatTags(Map<String, String> tags) {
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
