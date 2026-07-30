package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.NodeExecutionRecord;
import java.util.List;
import java.util.Map;

public interface AgentResultAggregator {

    /**
     * Merge node outputs into a flat map keyed by node id.
     */
    Map<String, Object> aggregate(List<NodeExecutionRecord> records);
}
