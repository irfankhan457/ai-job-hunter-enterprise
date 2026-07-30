package com.aijobhunter.agent.orchestrator.infrastructure.context;

import com.aijobhunter.agent.orchestrator.application.port.ContextPropagator;
import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.HashMap;
import java.util.Map;

public final class DefaultContextPropagator implements ContextPropagator {

    @Override
    public Map<String, Object> propagate(
            String correlationId,
            String orchestrationId,
            NodeId nodeId,
            Map<String, Object> baseAttributes,
            SharedWorkflowMemory memory) {
        Map<String, Object> attrs = new HashMap<>();
        if (baseAttributes != null) {
            attrs.putAll(baseAttributes);
        }
        attrs.putAll(memory.snapshot());
        attrs.put("correlationId", correlationId);
        attrs.put("orchestrationId", orchestrationId);
        attrs.put("nodeId", nodeId.value());
        return Map.copyOf(attrs);
    }
}
