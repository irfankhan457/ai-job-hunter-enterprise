package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.List;
import java.util.Map;

/**
 * Decides recovery actions after node failure (compensate vs fail-fast).
 */
public interface FailureRecovery {

    RecoveryDecision recover(
            OrchestrationNode failedNode,
            List<OrchestrationNode> planNodes,
            List<NodeExecutionRecord> completed,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId);

    record RecoveryDecision(OrchestrationStatus status, List<NodeExecutionRecord> extraRecords, String message) {
    }
}
