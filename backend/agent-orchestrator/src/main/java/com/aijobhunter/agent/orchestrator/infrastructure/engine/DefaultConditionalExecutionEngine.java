package com.aijobhunter.agent.orchestrator.infrastructure.engine;

import com.aijobhunter.agent.orchestrator.application.port.ConditionalExecutionEngine;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DefaultConditionalExecutionEngine implements ConditionalExecutionEngine {

    private final NodeRunner nodeRunner;

    public DefaultConditionalExecutionEngine(NodeRunner nodeRunner) {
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
            if (node.conditionKey().isPresent()) {
                String key = node.conditionKey().orElseThrow();
                Object expected = node.conditionEquals().orElse(null);
                Object actual = memory.get(key).orElse(null);
                if (!Objects.equals(expected, actual)) {
                    records.add(nodeRunner.skip(node, "condition not met: " + key, correlationId));
                    continue;
                }
            }
            records.add(nodeRunner.run(node, memory, baseAttributes, correlationId, orchId));
        }
        return List.copyOf(records);
    }
}
