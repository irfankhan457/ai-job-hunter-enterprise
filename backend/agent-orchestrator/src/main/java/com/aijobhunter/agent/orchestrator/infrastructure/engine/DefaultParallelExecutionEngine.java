package com.aijobhunter.agent.orchestrator.infrastructure.engine;

import com.aijobhunter.agent.orchestrator.application.port.ParallelExecutionEngine;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DefaultParallelExecutionEngine implements ParallelExecutionEngine {

    private final NodeRunner nodeRunner;
    private final ExecutorService executor;

    public DefaultParallelExecutionEngine(NodeRunner nodeRunner) {
        this(nodeRunner, Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "orch-parallel");
            t.setDaemon(true);
            return t;
        }));
    }

    public DefaultParallelExecutionEngine(NodeRunner nodeRunner, ExecutorService executor) {
        this.nodeRunner = Objects.requireNonNull(nodeRunner);
        this.executor = Objects.requireNonNull(executor);
    }

    @Override
    public List<NodeExecutionRecord> execute(
            List<OrchestrationNode> nodes,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId) {
        String orchId = String.valueOf(baseAttributes.getOrDefault("orchestrationId", correlationId));
        List<CompletableFuture<NodeExecutionRecord>> futures = new ArrayList<>();
        for (OrchestrationNode node : nodes) {
            futures.add(CompletableFuture.supplyAsync(
                    () -> nodeRunner.run(node, memory, baseAttributes, correlationId, orchId), executor));
        }
        return futures.stream().map(CompletableFuture::join).toList();
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
