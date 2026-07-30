package com.aijobhunter.agent.orchestrator.infrastructure.recovery;

import com.aijobhunter.agent.orchestrator.application.port.CompensationHandler;
import com.aijobhunter.agent.orchestrator.application.port.FailureRecovery;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DefaultFailureRecovery implements FailureRecovery {

    private final CompensationHandler compensationHandler;

    public DefaultFailureRecovery(CompensationHandler compensationHandler) {
        this.compensationHandler = Objects.requireNonNull(compensationHandler);
    }

    @Override
    public RecoveryDecision recover(
            OrchestrationNode failedNode,
            List<OrchestrationNode> planNodes,
            List<NodeExecutionRecord> completed,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId) {
        List<NodeExecutionRecord> succeeded = completed.stream()
                .filter(r -> r.status() == OrchestrationStatus.SUCCEEDED)
                .toList();
        boolean anyCompensation = planNodes.stream().anyMatch(n -> n.compensationAgentId().isPresent());
        if (!anyCompensation || succeeded.isEmpty()) {
            return new RecoveryDecision(
                    OrchestrationStatus.FAILED, List.of(), "Node failed: " + failedNode.id().value());
        }
        List<NodeExecutionRecord> comps = compensationHandler.compensate(
                planNodes, succeeded, memory, baseAttributes, correlationId);
        return new RecoveryDecision(
                OrchestrationStatus.COMPENSATED,
                comps,
                "Compensated after failure of " + failedNode.id().value());
    }
}
