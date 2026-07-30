package com.aijobhunter.agent.tools.infrastructure.metrics;

import com.aijobhunter.agent.tools.application.port.ToolMetrics;
import com.aijobhunter.agent.tools.domain.ToolId;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class InMemoryToolMetrics implements ToolMetrics {

    private final ConcurrentHashMap<String, LongAdder> counters = new ConcurrentHashMap<>();

    @Override
    public void recordInvocation(ToolId toolId, boolean success, Duration duration) {
        increment(
                "tool.invocations",
                Map.of("tool", toolId.value(), "success", String.valueOf(success)));
        counters
                .computeIfAbsent("tool.duration.ms." + toolId.value(), k -> new LongAdder())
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
