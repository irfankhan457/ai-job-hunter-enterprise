package com.aijobhunter.agent.orchestrator.infrastructure.recovery;

import com.aijobhunter.agent.orchestrator.application.port.CompensationHandler;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorEventPublisher;
import com.aijobhunter.agent.orchestrator.domain.event.OrchestratorEventTypes;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import com.aijobhunter.agent.orchestrator.infrastructure.engine.NodeRunner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class DefaultCompensationHandler implements CompensationHandler {

    private final NodeRunner nodeRunner;
    private final OrchestratorEventPublisher eventPublisher;

    public DefaultCompensationHandler(NodeRunner nodeRunner, OrchestratorEventPublisher eventPublisher) {
        this.nodeRunner = Objects.requireNonNull(nodeRunner);
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<NodeExecutionRecord> compensate(
            List<OrchestrationNode> planNodes,
            List<NodeExecutionRecord> succeededRecords,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId) {
        publish(OrchestratorEventTypes.COMPENSATION_STARTED, correlationId, Map.of());
        Map<String, OrchestrationNode> byId =
                planNodes.stream().collect(Collectors.toMap(n -> n.id().value(), Function.identity(), (a, b) -> a));
        List<NodeExecutionRecord> succeeded = new ArrayList<>(succeededRecords);
        Collections.reverse(succeeded);
        List<NodeExecutionRecord> compensations = new ArrayList<>();
        String orchId = String.valueOf(baseAttributes.getOrDefault("orchestrationId", correlationId));
        for (NodeExecutionRecord rec : succeeded) {
            if (rec.status() != OrchestrationStatus.SUCCEEDED) {
                continue;
            }
            OrchestrationNode original = byId.get(rec.nodeId().value());
            if (original == null || original.compensationAgentId().isEmpty()) {
                continue;
            }
            OrchestrationNode compensation = OrchestrationNode.builder(
                            rec.nodeId(), original.compensationAgentId().orElseThrow())
                    .build();
            Map<String, Object> attrs = new HashMap<>(baseAttributes);
            attrs.put("compensationFor", rec.nodeId().value());
            compensations.add(nodeRunner.run(compensation, memory, attrs, correlationId, orchId));
        }
        publish(OrchestratorEventTypes.COMPENSATION_COMPLETED, correlationId, Map.of("count", compensations.size()));
        return List.copyOf(compensations);
    }

    private void publish(String type, String correlationId, Map<String, Object> payload) {
        if (eventPublisher != null) {
            eventPublisher.publish(type, correlationId, payload);
        }
    }
}
