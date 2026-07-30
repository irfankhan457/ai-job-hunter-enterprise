package com.aijobhunter.agent.orchestrator.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Directed acyclic graph of orchestration nodes, precomputed into parallel levels.
 */
public final class AgentGraph {

    private final Map<NodeId, OrchestrationNode> nodesById;
    private final List<List<OrchestrationNode>> levels;

    public AgentGraph(Map<NodeId, OrchestrationNode> nodesById, List<List<OrchestrationNode>> levels) {
        this.nodesById = Collections.unmodifiableMap(Map.copyOf(Objects.requireNonNull(nodesById)));
        this.levels = levels == null
                ? List.of()
                : levels.stream().map(List::copyOf).toList();
    }

    public Map<NodeId, OrchestrationNode> nodesById() {
        return nodesById;
    }

    /**
     * Topologically sorted levels: nodes in the same level have no dependencies on each other
     * and may run in parallel.
     */
    public List<List<OrchestrationNode>> levels() {
        return levels;
    }
}
