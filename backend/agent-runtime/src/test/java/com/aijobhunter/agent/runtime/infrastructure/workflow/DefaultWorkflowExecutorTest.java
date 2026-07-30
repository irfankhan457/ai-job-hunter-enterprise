package com.aijobhunter.agent.runtime.infrastructure.workflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowId;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowResult;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowStep;
import com.aijobhunter.agent.runtime.infrastructure.audit.LoggingAuditLogger;
import com.aijobhunter.agent.runtime.infrastructure.engine.DefaultAgentExecutionEngine;
import com.aijobhunter.agent.runtime.infrastructure.event.InMemoryEventBus;
import com.aijobhunter.agent.runtime.infrastructure.factory.DefaultAgentFactory;
import com.aijobhunter.agent.runtime.infrastructure.lifecycle.DefaultAgentLifecycleManager;
import com.aijobhunter.agent.runtime.infrastructure.metrics.InMemoryAgentMetrics;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultAgentRegistry;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.runtime.infrastructure.scheduler.ExecutorSchedulerPort;
import com.aijobhunter.agent.runtime.support.EchoAgent;
import com.aijobhunter.agent.runtime.support.FailingAgent;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultWorkflowExecutorTest {

    private DefaultAgentRegistry registry;
    private DefaultWorkflowExecutor workflowExecutor;
    private ExecutorSchedulerPort scheduler;

    @BeforeEach
    void setUp() {
        registry = new DefaultAgentRegistry();
        scheduler = new ExecutorSchedulerPort();
        var engine = new DefaultAgentExecutionEngine(
                new DefaultAgentFactory(registry),
                new DefaultAgentLifecycleManager(),
                new InMemoryEventBus(),
                new InMemoryAgentMetrics(),
                new LoggingAuditLogger(),
                new DefaultToolRegistry(),
                scheduler);
        workflowExecutor = new DefaultWorkflowExecutor(engine, new InMemoryEventBus());
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdown();
    }

    @Test
    void runsStepsInOrder() {
        registry.register(new EchoAgent("a1"));
        registry.register(new EchoAgent("a2"));
        SimpleWorkflow wf = new SimpleWorkflow(
                WorkflowId.of("wf-1"),
                "demo",
                List.of(WorkflowStep.of("s1", AgentId.of("a1")), WorkflowStep.of("s2", AgentId.of("a2"))));
        WorkflowResult result = workflowExecutor.execute(wf, Map.of("input", "z"));
        assertTrue(result.success());
        assertEquals(2, result.stepResults().size());
    }

    @Test
    void stopsOnFailureUnlessContinue() {
        registry.register(new EchoAgent("ok"));
        registry.register(new FailingAgent("bad", 100));
        SimpleWorkflow wf = new SimpleWorkflow(
                WorkflowId.of("wf-2"),
                "fail-fast",
                List.of(
                        WorkflowStep.of("s1", AgentId.of("ok")),
                        WorkflowStep.of("s2", AgentId.of("bad"))));
        WorkflowResult result = workflowExecutor.execute(wf, Map.of());
        assertTrue(!result.success());
        assertEquals(2, result.stepResults().size());
    }
}
