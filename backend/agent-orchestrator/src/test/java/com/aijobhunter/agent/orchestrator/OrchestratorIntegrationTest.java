package com.aijobhunter.agent.orchestrator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.orchestrator.application.port.Orchestrator;
import com.aijobhunter.agent.orchestrator.config.AgentOrchestratorConfiguration;
import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationMode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationPlan;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationRequest;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.support.TestAgents;
import com.aijobhunter.agent.runtime.application.port.AgentRegistry;
import com.aijobhunter.agent.runtime.config.AgentRuntimeAutoConfiguration;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Spring DI integration: agent-runtime + agent-orchestrator (no HTTP).
 */
@SpringBootTest(classes = OrchestratorIntegrationTest.TestApp.class)
class OrchestratorIntegrationTest {

    @SpringBootConfiguration
    @Import({AgentRuntimeAutoConfiguration.class, AgentOrchestratorConfiguration.class})
    static class TestApp {
    }

    @Autowired
    AgentRegistry agentRegistry;

    @Autowired
    Orchestrator orchestrator;

    @Test
    void springOrchestratesSequentialPlan() {
        agentRegistry.register(TestAgents.echo("orch-1"));
        agentRegistry.register(TestAgents.echo("orch-2"));
        var plan = OrchestrationPlan.builder()
                .planId("spring-seq")
                .mode(OrchestrationMode.SEQUENTIAL)
                .nodes(List.of(
                        OrchestrationNode.builder(NodeId.of("n1"), AgentId.of("orch-1")).build(),
                        OrchestrationNode.builder(NodeId.of("n2"), AgentId.of("orch-2")).build()))
                .build();
        var result = orchestrator.orchestrate(OrchestrationRequest.of(plan, Map.of("input", "ok")));
        assertEquals(OrchestrationStatus.SUCCEEDED, result.status());
        assertTrue(result.aggregatedOutputs().containsKey("n1"));
        assertEquals("orch-1:ok", result.aggregatedOutputs().get("n1"));
    }
}
