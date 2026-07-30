package com.aijobhunter.agent.runtime.infrastructure.engine;

import com.aijobhunter.agent.runtime.application.port.AgentExecutionEngine;
import com.aijobhunter.agent.runtime.application.port.AgentFactory;
import com.aijobhunter.agent.runtime.application.port.AgentLifecycleManager;
import com.aijobhunter.agent.runtime.application.port.AgentMetrics;
import com.aijobhunter.agent.runtime.application.port.AuditLogger;
import com.aijobhunter.agent.runtime.application.port.EventBus;
import com.aijobhunter.agent.runtime.application.port.SchedulerPort;
import com.aijobhunter.agent.runtime.application.port.ToolRegistry;
import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentContext;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentMemory;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import com.aijobhunter.agent.runtime.domain.agent.AgentStatus;
import com.aijobhunter.agent.runtime.domain.event.AgentEventTypes;
import com.aijobhunter.agent.runtime.domain.event.RuntimeEvent;
import com.aijobhunter.agent.runtime.domain.policy.RetryPolicy;
import com.aijobhunter.agent.runtime.infrastructure.memory.InMemoryAgentMemory;
import com.aijobhunter.agent.runtime.infrastructure.policy.NoRetryPolicy;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class DefaultAgentExecutionEngine implements AgentExecutionEngine {

    private final AgentFactory agentFactory;
    private final AgentLifecycleManager lifecycleManager;
    private final EventBus eventBus;
    private final AgentMetrics metrics;
    private final AuditLogger auditLogger;
    private final ToolRegistry toolRegistry;
    private final SchedulerPort scheduler;
    private final AgentMemory.Factory memoryFactory;

    public DefaultAgentExecutionEngine(
            AgentFactory agentFactory,
            AgentLifecycleManager lifecycleManager,
            EventBus eventBus,
            AgentMetrics metrics,
            AuditLogger auditLogger,
            ToolRegistry toolRegistry,
            SchedulerPort scheduler) {
        this(
                agentFactory,
                lifecycleManager,
                eventBus,
                metrics,
                auditLogger,
                toolRegistry,
                scheduler,
                InMemoryAgentMemory::new);
    }

    public DefaultAgentExecutionEngine(
            AgentFactory agentFactory,
            AgentLifecycleManager lifecycleManager,
            EventBus eventBus,
            AgentMetrics metrics,
            AuditLogger auditLogger,
            ToolRegistry toolRegistry,
            SchedulerPort scheduler,
            AgentMemory.Factory memoryFactory) {
        this.agentFactory = Objects.requireNonNull(agentFactory);
        this.lifecycleManager = Objects.requireNonNull(lifecycleManager);
        this.eventBus = eventBus;
        this.metrics = metrics;
        this.auditLogger = auditLogger;
        this.toolRegistry = toolRegistry;
        this.scheduler = Objects.requireNonNull(scheduler);
        this.memoryFactory = memoryFactory == null ? InMemoryAgentMemory::new : memoryFactory;
    }

    @Override
    public AgentResult execute(Agent agent, AgentContext context) {
        return execute(agent, context, NoRetryPolicy.INSTANCE);
    }

    @Override
    public AgentResult execute(Agent agent, AgentContext context, RetryPolicy retryPolicy) {
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(context, "context");
        RetryPolicy policy = retryPolicy == null ? NoRetryPolicy.INSTANCE : retryPolicy;

        lifecycleManager.onCreated(context.executionId(), agent.id());
        lifecycleManager.onRunning(context.executionId());
        publish(AgentEventTypes.AGENT_STARTED, context, Map.of("agentId", agent.id().value()));
        audit(context, "agent.start", Map.of("agentId", agent.id().value()));

        Instant start = Instant.now();
        int attempt = 0;
        Throwable lastError = null;

        while (true) {
            attempt++;
            try {
                AgentResult result = agent.execute(context);
                AgentResult terminal = result == null
                        ? AgentResult.failure(agent.id(), context.executionId(), "null result")
                        : result;
                finish(agent, context, terminal, start);
                return terminal;
            } catch (Throwable error) {
                lastError = error;
                if (!policy.shouldRetry(attempt, error)) {
                    AgentResult failed =
                            AgentResult.failure(agent.id(), context.executionId(), error.getMessage());
                    finish(agent, context, failed, start);
                    return failed;
                }
                Duration delay = policy.delayBeforeNextAttempt(attempt);
                if (!delay.isZero() && !delay.isNegative()) {
                    try {
                        Thread.sleep(delay.toMillis());
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        AgentResult cancelled = AgentResult.cancelled(agent.id(), context.executionId());
                        finish(agent, context, cancelled, start);
                        return cancelled;
                    }
                }
            }
        }
    }

    @Override
    public CompletableFuture<AgentResult> executeAsync(Agent agent, AgentContext context) {
        return scheduler.supplyAsync(() -> execute(agent, context));
    }

    @Override
    public AgentResult executeById(AgentId agentId, Map<String, Object> attributes) {
        Agent agent = agentFactory.create(agentId, attributes == null ? Map.of() : attributes);
        AgentContext context = AgentContext.builder(agentId)
                .executionId(UUID.randomUUID().toString())
                .attributes(attributes)
                .memory(memoryFactory.create())
                .tools(toolRegistry)
                .eventBus(eventBus)
                .auditLogger(auditLogger)
                .build();
        return execute(agent, context);
    }

    private void finish(Agent agent, AgentContext context, AgentResult result, Instant start) {
        lifecycleManager.onTerminal(context.executionId(), result.status());
        Duration duration = Duration.between(start, Instant.now());
        if (metrics != null) {
            metrics.recordExecution(agent.id(), result.status(), duration);
        }
        String type = result.isSuccess()
                ? AgentEventTypes.AGENT_SUCCEEDED
                : result.status() == AgentStatus.CANCELLED
                        ? AgentEventTypes.AGENT_CANCELLED
                        : AgentEventTypes.AGENT_FAILED;
        publish(
                type,
                context,
                Map.of(
                        "agentId", agent.id().value(),
                        "status", result.status().name(),
                        "durationMs", duration.toMillis()));
        audit(
                context,
                "agent.finish",
                Map.of("agentId", agent.id().value(), "status", result.status().name()));
    }

    private void publish(String type, AgentContext context, Map<String, Object> payload) {
        if (eventBus != null) {
            eventBus.publish(new RuntimeEvent(type, context.correlationId(), payload));
        }
    }

    private void audit(AgentContext context, String action, Map<String, Object> details) {
        if (auditLogger != null) {
            auditLogger.info(action, context.correlationId(), details);
        }
    }
}
