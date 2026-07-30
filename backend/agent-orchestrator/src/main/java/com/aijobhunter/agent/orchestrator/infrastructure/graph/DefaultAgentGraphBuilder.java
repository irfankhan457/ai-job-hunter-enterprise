package com.aijobhunter.agent.orchestrator.infrastructure.graph;

import com.aijobhunter.agent.orchestrator.application.port.AgentGraphBuilder;
import com.aijobhunter.agent.orchestrator.application.port.DependencyResolver;
import com.aijobhunter.agent.orchestrator.domain.model.AgentGraph;
import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class DefaultAgentGraphBuilder implements AgentGraphBuilder {

    private final DependencyResolver dependencyResolver;

    public DefaultAgentGraphBuilder(DependencyResolver dependencyResolver) {
        this.dependencyResolver = Objects.requireNonNull(dependencyResolver);
    }

    @Override
    public AgentGraph build(List<OrchestrationNode> nodes) {
        dependencyResolver.validate(nodes);
        Map<NodeId, OrchestrationNode> byId = new LinkedHashMap<>();
        for (OrchestrationNode n : nodes) {
            byId.put(n.id(), n);
        }
        Map<NodeId, Integer> indegree = new HashMap<>();
        Map<NodeId, Set<NodeId>> dependents = new HashMap<>();
        for (OrchestrationNode n : nodes) {
            indegree.putIfAbsent(n.id(), 0);
            for (NodeId dep : n.dependsOn()) {
                indegree.merge(n.id(), 1, Integer::sum);
                dependents.computeIfAbsent(dep, k -> new HashSet<>()).add(n.id());
            }
        }
        List<List<OrchestrationNode>> levels = new ArrayList<>();
        Set<NodeId> remaining = new HashSet<>(byId.keySet());
        while (!remaining.isEmpty()) {
            List<OrchestrationNode> level = new ArrayList<>();
            for (NodeId id : remaining) {
                if (indegree.getOrDefault(id, 0) == 0) {
                    level.add(byId.get(id));
                }
            }
            if (level.isEmpty()) {
                throw new IllegalStateException("Unable to level DAG — residual cycle");
            }
            levels.add(List.copyOf(level));
            for (OrchestrationNode n : level) {
                remaining.remove(n.id());
                for (NodeId child : dependents.getOrDefault(n.id(), Set.of())) {
                    indegree.merge(child, -1, Integer::sum);
                }
            }
        }
        return new AgentGraph(byId, levels);
    }
}
