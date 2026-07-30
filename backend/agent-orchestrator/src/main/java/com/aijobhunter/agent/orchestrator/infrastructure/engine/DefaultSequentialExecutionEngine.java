package com.aijobhunter.agent.orchestrator.infrastructure.engine;

import com.aijobhunter.agent.orchestrator.application.port.SequentialExecutionEngine;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DefaultSequentialExecutionEngine implements SequentialExecutionEngine {

    private final NodeRunner nodeRunner;

    public DefaultSequentialExecutionEngine(NodeRunner nodeRunner) {
        this.nodeRunner = Objects.requireNonNull(nodeRunner);
    }

    @Override
    public List<NodeExecutionRecord> execute(
            List<OrchestrationNode> nodes,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId) {
        List<NodeExecutionRecord> records = new ArrayList<>();
        String orchId = String.valueOf(baseAttributes.getOrDefault("orchestrationId", correlationId));
        for (OrchestrationNode node : nodes) {
            NodeExecutionRecord rec = nodeRunner.run(node, memory, baseAttributes, correlationId, orchId);
            records.add(rec);
            if (rec.status() == OrchestrationStatus.FAILED || rec.status() == OrchestrationStatus.TIMED_OUT) {
                if (!node.optional()) {
                    break;
                }
            }
        }
        return List.copyOf(records);
    }
}
