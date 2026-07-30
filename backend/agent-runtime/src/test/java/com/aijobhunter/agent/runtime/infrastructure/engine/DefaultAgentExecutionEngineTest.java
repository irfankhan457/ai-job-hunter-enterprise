package com.aijobhunter.agent.runtime.infrastructure.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.runtime.domain.agent.AgentContext;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import com.aijobhunter.agent.runtime.domain.agent.AgentStatus;
import com.aijobhunter.agent.runtime.domain.event.AgentEventTypes;
import com.aijobhunter.agent.runtime.infrastructure.audit.LoggingAuditLogger;
import com.aijobhunter.agent.runtime.infrastructure.event.InMemoryEventBus;
import com.aijobhunter.agent.runtime.infrastructure.factory.DefaultAgentFactory;
import com.aijobhunter.agent.runtime.infrastructure.lifecycle.DefaultAgentLifecycleManager;
import com.aijobhunter.agent.runtime.infrastructure.memory.InMemoryAgentMemory;
import com.aijobhunter.agent.runtime.infrastructure.metrics.InMemoryAgentMetrics;
import com.aijobhunter.agent.runtime.infrastructure.policy.ExponentialBackoffRetryPolicy;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultAgentRegistry;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.runtime.infrastructure.scheduler.ExecutorSchedulerPort;
import com.aijobhunter.agent.runtime.support.EchoAgent;
import com.aijobhunter.agent.runtime.support.FailingAgent;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultAgentExecutionEngineTest {

    private DefaultAgentRegistry registry;
    private DefaultAgentExecutionEngine engine;
    private DefaultAgentLifecycleManager lifecycle;
    private InMemoryEventBus eventBus;
    private InMemoryAgentMetrics metrics;
    private ExecutorSchedulerPort scheduler;

    @BeforeEach
    void setUp() {
        registry = new DefaultAgentRegistry();
        lifecycle = new DefaultAgentLifecycleManager();
        eventBus = new InMemoryEventBus();
        metrics = new InMemoryAgentMetrics();
        scheduler = new ExecutorSchedulerPort();
        engine = new DefaultAgentExecutionEngine(
                new DefaultAgentFactory(registry),
                lifecycle,
                eventBus,
                metrics,
                new LoggingAuditLogger(),
                new DefaultToolRegistry(),
                scheduler);
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdown();
    }

    @Test
    void executesEchoAgentSuccessfully() {
        EchoAgent agent = new EchoAgent("echo-1");
        registry.register(agent);
        AgentContext ctx = AgentContext.builder(agent.id())
                .memory(new InMemoryAgentMemory())
                .attributes(Map.of("input", "hello"))
                .build();

        AtomicInteger started = new AtomicInteger();
        eventBus.subscribe(AgentEventTypes.AGENT_STARTED, e -> started.incrementAndGet());

        AgentResult result = engine.execute(agent, ctx);
        assertTrue(result.isSuccess());
        assertEquals("echo:hello", result.output().orElseThrow());
        assertEquals(AgentStatus.SUCCEEDED, lifecycle.statusOf(ctx.executionId()).orElseThrow());
        assertEquals(1, started.get());
        assertTrue(metrics.counterValue("agent.executions|agent=echo-1|status=SUCCEEDED") >= 1);
    }

    @Test
    void retriesUntilSuccess() {
        FailingAgent agent = new FailingAgent("retry-1", 2);
        registry.register(agent);
        AgentContext ctx = AgentContext.builder(agent.id()).memory(new InMemoryAgentMemory()).build();
        AgentResult result = engine.execute(
                agent, ctx, ExponentialBackoffRetryPolicy.of(5, Duration.ofMillis(1)));
        assertTrue(result.isSuccess());
        assertEquals(3, agent.attempts());
    }

    @Test
    void executeByIdUsesFactory() {
        registry.register(new EchoAgent("by-id"));
        AgentResult result = engine.executeById(AgentId.of("by-id"), Map.of("input", "x"));
        assertTrue(result.isSuccess());
        assertEquals("echo:x", result.output().orElseThrow());
    }

    @Test
    void executeAsyncCompletes() throws Exception {
        EchoAgent agent = new EchoAgent("async");
        registry.register(agent);
        AgentContext ctx = AgentContext.builder(agent.id()).memory(new InMemoryAgentMemory()).build();
        AgentResult result = engine.executeAsync(agent, ctx).get();
        assertTrue(result.isSuccess());
    }
}
