package com.aijobhunter.agent.orchestrator.infrastructure.graph;

import com.aijobhunter.agent.orchestrator.application.port.DependencyResolver;
import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DefaultDependencyResolver implements DependencyResolver {

    @Override
    public Map<NodeId, Set<NodeId>> resolve(List<OrchestrationNode> nodes) {
        Map<NodeId, Set<NodeId>> map = new HashMap<>();
        for (OrchestrationNode n : nodes) {
            map.put(n.id(), Set.copyOf(n.dependsOn()));
        }
        return Map.copyOf(map);
    }

    @Override
    public void validate(List<OrchestrationNode> nodes) {
        Set<NodeId> ids = new HashSet<>();
        for (OrchestrationNode n : nodes) {
            if (!ids.add(n.id())) {
                throw new IllegalArgumentException("Duplicate node id: " + n.id());
            }
        }
        for (OrchestrationNode n : nodes) {
            for (NodeId dep : n.dependsOn()) {
                if (!ids.contains(dep)) {
                    throw new IllegalArgumentException("Unknown dependency " + dep + " for node " + n.id());
                }
            }
        }
        // cycle detection via DFS
        Map<NodeId, Set<NodeId>> deps = resolve(nodes);
        Set<NodeId> visiting = new HashSet<>();
        Set<NodeId> visited = new HashSet<>();
        for (NodeId id : ids) {
            if (hasCycle(id, deps, visiting, visited)) {
                throw new IllegalArgumentException("Cycle detected involving node " + id);
            }
        }
    }

    private boolean hasCycle(
            NodeId id, Map<NodeId, Set<NodeId>> deps, Set<NodeId> visiting, Set<NodeId> visited) {
        if (visited.contains(id)) {
            return false;
        }
        if (!visiting.add(id)) {
            return true;
        }
        for (NodeId d : deps.getOrDefault(id, Set.of())) {
            if (hasCycle(d, deps, visiting, visited)) {
                return true;
            }
        }
        visiting.remove(id);
        visited.add(id);
        return false;
    }
}
