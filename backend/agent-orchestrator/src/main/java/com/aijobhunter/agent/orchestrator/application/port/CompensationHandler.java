package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.List;
import java.util.Map;

/**
 * Runs compensation agents for succeeded nodes after a failure (reverse order).
 */
public interface CompensationHandler {

    List<NodeExecutionRecord> compensate(
            List<OrchestrationNode> planNodes,
            List<NodeExecutionRecord> succeededRecords,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId);
}
