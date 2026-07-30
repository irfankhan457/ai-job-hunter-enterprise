package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Resolves dependency edges and validates DAG constraints.
 */
public interface DependencyResolver {

    /**
     * @return adjacency: node -> set of direct dependency node ids
     */
    Map<NodeId, Set<NodeId>> resolve(List<OrchestrationNode> nodes);

    /**
     * @throws IllegalArgumentException if cycles or missing deps
     */
    void validate(List<OrchestrationNode> nodes);
}
