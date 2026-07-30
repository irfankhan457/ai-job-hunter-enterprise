package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.Map;

/**
 * Builds per-agent attribute maps with correlation and shared memory projection.
 */
public interface ContextPropagator {

    Map<String, Object> propagate(
            String correlationId,
            String orchestrationId,
            NodeId nodeId,
            Map<String, Object> baseAttributes,
            SharedWorkflowMemory memory);
}
