package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.List;
import java.util.Map;

public interface SequentialExecutionEngine {

    List<NodeExecutionRecord> execute(
            List<OrchestrationNode> nodes,
            SharedWorkflowMemory memory,
            Map<String, Object> baseAttributes,
            String correlationId);
}
