package com.aijobhunter.agent.tools.infrastructure.executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolLifecycleState;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.error.ToolValidationException;
import com.aijobhunter.agent.tools.infrastructure.config.InMemoryToolConfigurationStore;
import com.aijobhunter.agent.tools.infrastructure.factory.DefaultToolFactory;
import com.aijobhunter.agent.tools.infrastructure.lifecycle.DefaultToolLifecycleManager;
import com.aijobhunter.agent.tools.infrastructure.metrics.InMemoryToolMetrics;
import com.aijobhunter.agent.tools.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.tools.infrastructure.validation.DefaultToolValidator;
import com.aijobhunter.agent.tools.support.FixedTool;
import com.aijobhunter.agent.tools.support.RecordingToolAudit;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultToolExecutorTest {

    private DefaultToolRegistry registry;
    private DefaultToolLifecycleManager lifecycle;
    private InMemoryToolMetrics metrics;
    private RecordingToolAudit audit;
    private DefaultToolExecutor executor;

    @BeforeEach
    void setUp() {
        registry = new DefaultToolRegistry();
        lifecycle = new DefaultToolLifecycleManager();
        metrics = new InMemoryToolMetrics();
        audit = new RecordingToolAudit();
        InMemoryToolConfigurationStore store = new InMemoryToolConfigurationStore();
        DefaultToolFactory factory = new DefaultToolFactory(registry, store);
        executor = new DefaultToolExecutor(factory, new DefaultToolValidator(), metrics, audit, lifecycle, store);

        FixedTool tool = FixedTool.echo("echo");
        registry.register(tool);
        lifecycle.onRegistered(tool.id());
        lifecycle.onReady(tool.id());
    }

    @Test
    void executesSuccessfullyAndRecordsMetrics() {
        ToolResult result = executor.execute(
                ToolId.of("echo"),
                Map.of("value", "hi"),
                ToolContext.builder().correlationId("c1").build());

        assertTrue(result.success());
        assertEquals(Map.of("echo", "hi"), result.data().orElseThrow());
        assertEquals(1, audit.count("tool.start"));
        assertEquals(1, audit.count("tool.finish"));
        assertTrue(metrics.counter("tool.invocations|success=true|tool=echo") >= 1);
    }

    @Test
    void mapsToolExceptionsToFailedResult() {
        registry.register(FixedTool.failing("boom", new ToolValidationException("bad")));
        lifecycle.onReady(ToolId.of("boom"));

        ToolResult result = executor.execute(ToolId.of("boom"), Map.of(), ToolContext.builder().build());
        assertFalse(result.success());
        assertEquals("TOOL_VALIDATION", result.errorCode().orElseThrow());
        assertEquals(1, audit.count("tool.error"));
    }

    @Test
    void blocksStoppedTools() {
        lifecycle.onStopped(ToolId.of("echo"));
        ToolResult result = executor.execute(ToolId.of("echo"), Map.of("value", "x"), ToolContext.builder().build());
        assertFalse(result.success());
        assertEquals("TOOL_LIFECYCLE", result.errorCode().orElseThrow());
        assertEquals(ToolLifecycleState.STOPPED, lifecycle.stateOf(ToolId.of("echo")).orElseThrow());
    }
}
