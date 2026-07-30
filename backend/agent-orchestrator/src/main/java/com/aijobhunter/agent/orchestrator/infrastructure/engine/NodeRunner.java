package com.aijobhunter.agent.orchestrator.infrastructure.engine;

import com.aijobhunter.agent.orchestrator.application.port.CircuitBreaker;
import com.aijobhunter.agent.orchestrator.application.port.ContextPropagator;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorEventPublisher;
import com.aijobhunter.agent.orchestrator.application.port.RetryCoordinator;
import com.aijobhunter.agent.orchestrator.application.port.TimeoutManager;
import com.aijobhunter.agent.orchestrator.domain.event.OrchestratorEventTypes;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import com.aijobhunter.agent.runtime.application.port.AgentExecutionEngine;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import com.aijobhunter.agent.runtime.domain.policy.RetryPolicy;
import com.aijobhunter.agent.runtime.infrastructure.policy.NoRetryPolicy;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeoutException;

/**
 * Shared single-node invocation used by sequential / parallel / conditional engines.
 */
public final class NodeRunner {

    private final AgentExecutionEngine agentExecutionEngine;
    private final ContextPropagator contextPropagator;
    private final TimeoutManager timeoutManager;
    private final CircuitBreaker circuitBreaker;
    private final RetryCoordinator retryCoordinator;
    private final OrchestratorEventPublisher eventPublisher;
    private final RetryPolicy defaultRetryPolicy;

    public NodeRunner(
            AgentExecutionEngine agentExecutionEngine,
            ContextPropagator contextPropagator,
            TimeoutManager timeoutManager,
            CircuitBreaker circuitBreaker,
            RetryCoordinator retryCoordinator,
            OrchestratorEventPublisher eventPublisher,
            RetryPolicy defaultRetryPolicy) {
        this.agentExecutionEngine = Objects.requireNonNull(agentExecutionEngine);
        this.contextPropagator = Objects.requireNonNull(contextPropagator);
        this.timeoutManager = Objects.requireNonNull(timeoutManager);
        this.circuitBreaker = Objects.requireNonNull(circuitBreaker);
        this.retryCoordinator = Objects.requireNonNull(retryCoordinator);
        this.eventPublisher = eventPublisher;
        this.defaultRetryPolicy = defaultRetryPolicy == null ? NoRetryPolicy.INSTANCE : defaultRetryPolicy;
    }

    public NodeExecutionRecord run(
            OrchestrationNode node,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId,
            String orchestrationId) {
        Instant started = Instant.now();
        publish(OrchestratorEventTypes.NODE_STARTED, correlationId, Map.of("nodeId", node.id().value()));

        if (!circuitBreaker.allow(node.agentId())) {
            return record(node, OrchestrationStatus.FAILED, null, started, "circuit open");
        }

        try {
            Map<String, Object> attrs = contextPropagator.propagate(
                    correlationId, orchestrationId, node.id(), baseAttributes, memory);
            Duration timeout = node.timeout().orElse(null);
            AgentResult result = timeoutManager.runWithTimeout(
                    () -> retryCoordinator.execute(
                            () -> agentExecutionEngine.executeById(node.agentId(), attrs), defaultRetryPolicy),
                    timeout);

            if (result != null && result.isSuccess()) {
                circuitBreaker.recordSuccess(node.agentId());
                result.output().ifPresent(o -> memory.put(node.id().value() + ".output", o));
                result.output().ifPresent(o -> memory.put("lastOutput", o));
                NodeExecutionRecord rec =
                        record(node, OrchestrationStatus.SUCCEEDED, result, started, null);
                publish(
                        OrchestratorEventTypes.NODE_COMPLETED,
                        correlationId,
                        Map.of("nodeId", node.id().value(), "status", "SUCCEEDED"));
                return rec;
            }
            circuitBreaker.recordFailure(node.agentId());
            String err = result == null
                    ? "null agent result"
                    : result.errorMessage().orElse(result.status().name());
            if (node.optional()) {
                NodeExecutionRecord rec = record(node, OrchestrationStatus.PARTIAL, result, started, err);
                publish(
                        OrchestratorEventTypes.NODE_COMPLETED,
                        correlationId,
                        Map.of("nodeId", node.id().value(), "status", "PARTIAL"));
                return rec;
            }
            NodeExecutionRecord rec = record(node, OrchestrationStatus.FAILED, result, started, err);
            publish(
                    OrchestratorEventTypes.NODE_COMPLETED,
                    correlationId,
                    Map.of("nodeId", node.id().value(), "status", "FAILED"));
            return rec;
        } catch (TimeoutException te) {
            circuitBreaker.recordFailure(node.agentId());
            NodeExecutionRecord rec =
                    record(node, OrchestrationStatus.TIMED_OUT, null, started, "timeout");
            publish(
                    OrchestratorEventTypes.NODE_COMPLETED,
                    correlationId,
                    Map.of("nodeId", node.id().value(), "status", "TIMED_OUT"));
            return rec;
        } catch (Exception ex) {
            circuitBreaker.recordFailure(node.agentId());
            if (node.optional()) {
                return record(node, OrchestrationStatus.PARTIAL, null, started, ex.getMessage());
            }
            NodeExecutionRecord rec = record(node, OrchestrationStatus.FAILED, null, started, ex.getMessage());
            publish(
                    OrchestratorEventTypes.NODE_COMPLETED,
                    correlationId,
                    Map.of("nodeId", node.id().value(), "status", "FAILED"));
            return rec;
        }
    }

    public NodeExecutionRecord skip(OrchestrationNode node, String reason, String correlationId) {
        Instant now = Instant.now();
        publish(
                OrchestratorEventTypes.NODE_SKIPPED,
                correlationId,
                Map.of("nodeId", node.id().value(), "reason", reason));
        return new NodeExecutionRecord(node.id(), OrchestrationStatus.PENDING, null, now, now, reason);
    }

    private static NodeExecutionRecord record(
            OrchestrationNode node,
            OrchestrationStatus status,
            AgentResult result,
            Instant started,
            String error) {
        return new NodeExecutionRecord(node.id(), status, result, started, Instant.now(), error);
    }

    private void publish(String type, String correlationId, Map<String, Object> payload) {
        if (eventPublisher != null) {
            eventPublisher.publish(type, correlationId, payload);
        }
    }
}
