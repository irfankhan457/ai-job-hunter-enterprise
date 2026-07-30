package com.aijobhunter.agent.orchestrator.infrastructure.aggregate;

import com.aijobhunter.agent.orchestrator.application.port.AgentResultAggregator;
import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DefaultAgentResultAggregator implements AgentResultAggregator {

    @Override
    public Map<String, Object> aggregate(List<NodeExecutionRecord> records) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (records == null) {
            return Map.of();
        }
        for (NodeExecutionRecord r : records) {
            if (r.agentResult() != null) {
                r.agentResult().output().ifPresent(o -> out.put(r.nodeId().value(), o));
            }
        }
        return Map.copyOf(out);
    }
}
