package com.aijobhunter.agent.orchestrator.infrastructure.planner;

import com.aijobhunter.agent.orchestrator.application.port.AgentGraphBuilder;
import com.aijobhunter.agent.orchestrator.application.port.ExecutionPlanner;
import com.aijobhunter.agent.orchestrator.domain.model.AgentGraph;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationMode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationPlan;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

public final class DefaultExecutionPlanner implements ExecutionPlanner {

    private final AgentGraphBuilder graphBuilder;

    public DefaultExecutionPlanner(AgentGraphBuilder graphBuilder) {
        this.graphBuilder = Objects.requireNonNull(graphBuilder);
    }

    @Override
    public AgentGraph plan(OrchestrationPlan plan) {
        Objects.requireNonNull(plan, "plan");
        List<OrchestrationNode> nodes = plan.nodes();
        if (plan.mode() == OrchestrationMode.SEQUENTIAL || plan.mode() == OrchestrationMode.CONDITIONAL) {
            // each node its own level preserves plan order
            LinkedHashMap<com.aijobhunter.agent.orchestrator.domain.model.NodeId, OrchestrationNode> byId =
                    new LinkedHashMap<>();
            List<List<OrchestrationNode>> levels = new java.util.ArrayList<>();
            for (OrchestrationNode n : nodes) {
                byId.put(n.id(), n);
                levels.add(List.of(n));
            }
            return new AgentGraph(byId, levels);
        }
        if (plan.mode() == OrchestrationMode.PARALLEL) {
            LinkedHashMap<com.aijobhunter.agent.orchestrator.domain.model.NodeId, OrchestrationNode> byId =
                    new LinkedHashMap<>();
            for (OrchestrationNode n : nodes) {
                byId.put(n.id(), n);
            }
            return new AgentGraph(byId, List.of(List.copyOf(nodes)));
        }
        // DAG / default
        return graphBuilder.build(nodes);
    }
}
