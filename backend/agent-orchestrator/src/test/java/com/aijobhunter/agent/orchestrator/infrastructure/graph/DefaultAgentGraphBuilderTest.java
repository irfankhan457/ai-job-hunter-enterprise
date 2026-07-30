package com.aijobhunter.agent.orchestrator.infrastructure.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aijobhunter.agent.orchestrator.domain.model.AgentGraph;
import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DefaultAgentGraphBuilderTest {

    private final DefaultAgentGraphBuilder builder =
            new DefaultAgentGraphBuilder(new DefaultDependencyResolver());

    @Test
    void levelsParallelWaves() {
        OrchestrationNode a = OrchestrationNode.builder(NodeId.of("a"), AgentId.of("A")).build();
        OrchestrationNode b = OrchestrationNode.builder(NodeId.of("b"), AgentId.of("B")).build();
        OrchestrationNode c = OrchestrationNode.builder(NodeId.of("c"), AgentId.of("C"))
                .dependsOn(Set.of(NodeId.of("a"), NodeId.of("b")))
                .build();
        AgentGraph graph = builder.build(List.of(a, b, c));
        assertEquals(2, graph.levels().size());
        assertEquals(2, graph.levels().get(0).size());
        assertEquals(1, graph.levels().get(1).size());
        assertEquals("c", graph.levels().get(1).getFirst().id().value());
    }

    @Test
    void rejectsCycles() {
        OrchestrationNode a = OrchestrationNode.builder(NodeId.of("a"), AgentId.of("A"))
                .dependsOn(Set.of(NodeId.of("b")))
                .build();
        OrchestrationNode b = OrchestrationNode.builder(NodeId.of("b"), AgentId.of("B"))
                .dependsOn(Set.of(NodeId.of("a")))
                .build();
        assertThrows(IllegalArgumentException.class, () -> builder.build(List.of(a, b)));
    }
}
