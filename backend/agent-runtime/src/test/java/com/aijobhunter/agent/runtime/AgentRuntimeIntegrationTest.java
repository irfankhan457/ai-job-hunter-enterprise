package com.aijobhunter.agent.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.runtime.application.port.AgentExecutionEngine;
import com.aijobhunter.agent.runtime.application.port.AgentRegistry;
import com.aijobhunter.agent.runtime.application.port.ToolRegistry;
import com.aijobhunter.agent.runtime.application.port.WorkflowExecutor;
import com.aijobhunter.agent.runtime.config.AgentRuntimeAutoConfiguration;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import com.aijobhunter.agent.runtime.domain.tool.ToolId;
import com.aijobhunter.agent.runtime.domain.tool.ToolRequest;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowId;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowStep;
import com.aijobhunter.agent.runtime.infrastructure.workflow.SimpleWorkflow;
import com.aijobhunter.agent.runtime.support.EchoAgent;
import com.aijobhunter.agent.runtime.support.NoOpTool;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Spring DI integration for the agent runtime (no web layer / no OpenAPI).
 */
@SpringBootTest(classes = AgentRuntimeIntegrationTest.TestApp.class)
class AgentRuntimeIntegrationTest {

    @SpringBootConfiguration
    @Import(AgentRuntimeAutoConfiguration.class)
    static class TestApp {
    }

    @Autowired
    AgentRegistry agentRegistry;

    @Autowired
    ToolRegistry toolRegistry;

    @Autowired
    AgentExecutionEngine executionEngine;

    @Autowired
    WorkflowExecutor workflowExecutor;

    @Test
    void springWiresAndExecutes() throws Exception {
        agentRegistry.register(new EchoAgent("spring-echo"));
        toolRegistry.register(new NoOpTool("noop"));

        assertTrue(toolRegistry.find(ToolId.of("noop")).isPresent());
        assertEquals(
                Map.of("a", 1),
                toolRegistry
                        .find(ToolId.of("noop"))
                        .orElseThrow()
                        .invoke(ToolRequest.of(ToolId.of("noop"), Map.of("a", 1)))
                        .data()
                        .orElseThrow());

        AgentResult result = executionEngine.executeById(AgentId.of("spring-echo"), Map.of("input", "di"));
        assertTrue(result.isSuccess());
        assertEquals("echo:di", result.output().orElseThrow());

        agentRegistry.register(new EchoAgent("spring-echo-2"));
        var wf = new SimpleWorkflow(
                WorkflowId.of("wf-spring"),
                "wf",
                List.of(
                        WorkflowStep.of("one", AgentId.of("spring-echo")),
                        WorkflowStep.of("two", AgentId.of("spring-echo-2"))));
        assertTrue(workflowExecutor.execute(wf, Map.of("input", "w")).success());
    }
}
