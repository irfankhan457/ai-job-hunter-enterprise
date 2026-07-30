package com.aijobhunter.agent.tools.infrastructure.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.ToolId;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;

class InMemoryToolMetricsTest {

    @Test
    void recordsInvocationsAndIncrements() {
        InMemoryToolMetrics metrics = new InMemoryToolMetrics();
        metrics.recordInvocation(ToolId.of("json"), true, Duration.ofMillis(5));
        metrics.recordInvocation(ToolId.of("json"), false, Duration.ofMillis(2));
        metrics.increment("custom", Map.of("k", "v"));

        assertEquals(1, metrics.counter("tool.invocations|success=true|tool=json"));
        assertEquals(1, metrics.counter("tool.invocations|success=false|tool=json"));
        assertEquals(1, metrics.counter("custom|k=v"));
        assertTrue(metrics.counter("tool.duration.ms.json") >= 7);
    }
}
