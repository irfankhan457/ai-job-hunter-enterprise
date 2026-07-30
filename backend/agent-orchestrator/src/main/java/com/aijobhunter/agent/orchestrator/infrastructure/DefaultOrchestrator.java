package com.aijobhunter.agent.orchestrator.infrastructure;

import com.aijobhunter.agent.orchestrator.application.port.AgentResultAggregator;
import com.aijobhunter.agent.orchestrator.application.port.ConditionalExecutionEngine;
import com.aijobhunter.agent.orchestrator.application.port.ExecutionHistory;
import com.aijobhunter.agent.orchestrator.application.port.ExecutionPlanner;
import com.aijobhunter.agent.orchestrator.application.port.FailureRecovery;
import com.aijobhunter.agent.orchestrator.application.port.Orchestrator;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorAuditTrail;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorEventPublisher;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorMetrics;
import com.aijobhunter.agent.orchestrator.application.port.ParallelExecutionEngine;
import com.aijobhunter.agent.orchestrator.application.port.SequentialExecutionEngine;
import com.aijobhunter.agent.orchestrator.application.port.TimeoutManager;
import com.aijobhunter.agent.orchestrator.domain.event.OrchestratorEventTypes;
import com.aijobhunter.agent.orchestrator.domain.model.AgentGraph;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationMode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationRequest;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationResult;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import com.aijobhunter.agent.orchestrator.infrastructure.memory.ConcurrentSharedWorkflowMemory;
import com.aijobhunter.agent.runtime.application.port.SchedulerPort;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;

/**
 * Default multi-agent orchestrator. Uses agent-runtime only via ports — never modified.
 */
public final class DefaultOrchestrator implements Orchestrator {

    private final ExecutionPlanner planner;
    private final SequentialExecutionEngine sequentialEngine;
    private final ParallelExecutionEngine parallelEngine;
    private final ConditionalExecutionEngine conditionalEngine;
    private final AgentResultAggregator aggregator;
    private final FailureRecovery failureRecovery;
    private final ExecutionHistory history;
    private final OrchestratorMetrics metrics;
    private final OrchestratorAuditTrail auditTrail;
    private final OrchestratorEventPublisher eventPublisher;
    private final TimeoutManager timeoutManager;
    private final SchedulerPort schedulerPort;

    public DefaultOrchestrator(
            ExecutionPlanner planner,
            SequentialExecutionEngine sequentialEngine,
            ParallelExecutionEngine parallelEngine,
            ConditionalExecutionEngine conditionalEngine,
            AgentResultAggregator aggregator,
            FailureRecovery failureRecovery,
            ExecutionHistory history,
            OrchestratorMetrics metrics,
            OrchestratorAuditTrail auditTrail,
            OrchestratorEventPublisher eventPublisher,
            TimeoutManager timeoutManager,
            SchedulerPort schedulerPort) {
        this.planner = Objects.requireNonNull(planner);
        this.sequentialEngine = Objects.requireNonNull(sequentialEngine);
        this.parallelEngine = Objects.requireNonNull(parallelEngine);
        this.conditionalEngine = Objects.requireNonNull(conditionalEngine);
        this.aggregator = Objects.requireNonNull(aggregator);
        this.failureRecovery = Objects.requireNonNull(failureRecovery);
        this.history = Objects.requireNonNull(history);
        this.metrics = Objects.requireNonNull(metrics);
        this.auditTrail = Objects.requireNonNull(auditTrail);
        this.eventPublisher = Objects.requireNonNull(eventPublisher);
        this.timeoutManager = Objects.requireNonNull(timeoutManager);
        this.schedulerPort = Objects.requireNonNull(schedulerPort);
    }

    @Override
    public OrchestrationResult orchestrate(OrchestrationRequest request) {
        Instant started = Instant.now();
        String orchId = request.orchestrationId();
        String correlationId = request.correlationId();
        eventPublisher.publish(
                OrchestratorEventTypes.ORCHESTRATION_STARTED,
                correlationId,
                Map.of("orchestrationId", orchId, "planId", request.plan().planId()));
        auditTrail.info(
                "orchestration.start",
                correlationId,
                Map.of("orchestrationId", orchId, "mode", request.plan().mode().name()));

        SharedWorkflowMemory memory = new ConcurrentSharedWorkflowMemory();
        memory.putAll(request.initialAttributes());
        Map<String, Object> base = new HashMap<>(request.initialAttributes());
        base.put("orchestrationId", orchId);
        base.put("correlationId", correlationId);

        List<NodeExecutionRecord> records = new ArrayList<>();
        OrchestrationStatus status = OrchestrationStatus.RUNNING;
        String error = null;

        try {
            Duration global = request.plan().globalTimeout();
            records = timeoutManager.runWithTimeout(
                    () -> executePlan(request, memory, base, correlationId), global);
            status = deriveStatus(records);
        } catch (TimeoutException te) {
            status = OrchestrationStatus.TIMED_OUT;
            error = "global timeout";
        } catch (Exception ex) {
            status = OrchestrationStatus.FAILED;
            error = ex.getMessage();
            auditTrail.error("orchestration.error", correlationId, Map.of("orchestrationId", orchId), ex);
        }

        // failure recovery if hard failure present
        if (status == OrchestrationStatus.FAILED) {
            NodeExecutionRecord failed = records.stream()
                    .filter(r -> r.status() == OrchestrationStatus.FAILED || r.status() == OrchestrationStatus.TIMED_OUT)
                    .findFirst()
                    .orElse(null);
            if (failed != null) {
                OrchestrationNode failedNode = request.plan().nodes().stream()
                        .filter(n -> n.id().equals(failed.nodeId()))
                        .findFirst()
                        .orElse(null);
                if (failedNode != null) {
                    var decision = failureRecovery.recover(
                            failedNode,
                            request.plan().nodes(),
                            records,
                            memory,
                            base,
                            correlationId);
                    records = new ArrayList<>(records);
                    records.addAll(decision.extraRecords());
                    status = decision.status();
                    error = decision.message();
                }
            }
        }

        Instant finished = Instant.now();
        Map<String, Object> outputs = aggregator.aggregate(records);
        OrchestrationResult result = new OrchestrationResult(
                orchId,
                request.plan().planId(),
                status,
                records,
                outputs,
                error,
                started,
                finished);
        history.record(result);
        metrics.recordOrchestration(request.plan().planId(), status, Duration.between(started, finished));
        eventPublisher.publish(
                OrchestratorEventTypes.ORCHESTRATION_COMPLETED,
                correlationId,
                Map.of("orchestrationId", orchId, "status", status.name()));
        auditTrail.info(
                "orchestration.finish",
                correlationId,
                Map.of("orchestrationId", orchId, "status", status.name()));
        return result;
    }

    private List<NodeExecutionRecord> executePlan(
            OrchestrationRequest request,
            SharedWorkflowMemory memory,
            Map<String, Object> base,
            String correlationId) {
        OrchestrationMode mode = request.plan().mode();
        List<OrchestrationNode> nodes = request.plan().nodes();
        if (mode == OrchestrationMode.SEQUENTIAL) {
            return sequentialEngine.execute(nodes, memory, base, correlationId);
        }
        if (mode == OrchestrationMode.PARALLEL) {
            return parallelEngine.execute(nodes, memory, base, correlationId);
        }
        if (mode == OrchestrationMode.CONDITIONAL) {
            return conditionalEngine.execute(nodes, memory, base, correlationId);
        }
        // DAG: execute level by level; each level in parallel
        AgentGraph graph = planner.plan(request.plan());
        List<NodeExecutionRecord> all = new ArrayList<>();
        for (List<OrchestrationNode> level : graph.levels()) {
            List<NodeExecutionRecord> levelRecords =
                    parallelEngine.execute(level, memory, base, correlationId);
            all.addAll(levelRecords);
            boolean hardFail = levelRecords.stream()
                    .anyMatch(r -> (r.status() == OrchestrationStatus.FAILED
                                    || r.status() == OrchestrationStatus.TIMED_OUT)
                            && request.plan().nodes().stream()
                                    .filter(n -> n.id().equals(r.nodeId()))
                                    .findFirst()
                                    .map(n -> !n.optional())
                                    .orElse(true));
            if (hardFail) {
                break;
            }
        }
        return all;
    }

    private static OrchestrationStatus deriveStatus(List<NodeExecutionRecord> records) {
        if (records == null || records.isEmpty()) {
            return OrchestrationStatus.SUCCEEDED;
        }
        boolean anyFail = records.stream()
                .anyMatch(r -> r.status() == OrchestrationStatus.FAILED || r.status() == OrchestrationStatus.TIMED_OUT);
        boolean anySuccess =
                records.stream().anyMatch(r -> r.status() == OrchestrationStatus.SUCCEEDED);
        if (anyFail && anySuccess) {
            return OrchestrationStatus.FAILED;
        }
        if (anyFail) {
            return OrchestrationStatus.FAILED;
        }
        boolean anyPartial = records.stream().anyMatch(r -> r.status() == OrchestrationStatus.PARTIAL);
        return anyPartial ? OrchestrationStatus.PARTIAL : OrchestrationStatus.SUCCEEDED;
    }

    @Override
    public CompletableFuture<OrchestrationResult> orchestrateAsync(OrchestrationRequest request) {
        return schedulerPort.supplyAsync(() -> orchestrate(request));
    }
}
