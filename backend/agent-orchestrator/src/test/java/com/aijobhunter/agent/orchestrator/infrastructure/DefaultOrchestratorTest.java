package com.aijobhunter.agent.orchestrator.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.orchestrator.domain.model.NodeId;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationMode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationPlan;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationRequest;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationResult;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import com.aijobhunter.agent.orchestrator.infrastructure.aggregate.DefaultAgentResultAggregator;
import com.aijobhunter.agent.orchestrator.infrastructure.audit.LoggingOrchestratorAuditTrail;
import com.aijobhunter.agent.orchestrator.infrastructure.context.DefaultContextPropagator;
import com.aijobhunter.agent.orchestrator.infrastructure.engine.DefaultConditionalExecutionEngine;
import com.aijobhunter.agent.orchestrator.infrastructure.engine.DefaultParallelExecutionEngine;
import com.aijobhunter.agent.orchestrator.infrastructure.engine.DefaultSequentialExecutionEngine;
import com.aijobhunter.agent.orchestrator.infrastructure.engine.NodeRunner;
import com.aijobhunter.agent.orchestrator.infrastructure.event.RuntimeEventPublisherAdapter;
import com.aijobhunter.agent.orchestrator.infrastructure.graph.DefaultAgentGraphBuilder;
import com.aijobhunter.agent.orchestrator.infrastructure.graph.DefaultDependencyResolver;
import com.aijobhunter.agent.orchestrator.infrastructure.history.InMemoryExecutionHistory;
import com.aijobhunter.agent.orchestrator.infrastructure.metrics.InMemoryOrchestratorMetrics;
import com.aijobhunter.agent.orchestrator.infrastructure.planner.DefaultExecutionPlanner;
import com.aijobhunter.agent.orchestrator.infrastructure.recovery.DefaultCompensationHandler;
import com.aijobhunter.agent.orchestrator.infrastructure.recovery.DefaultFailureRecovery;
import com.aijobhunter.agent.orchestrator.infrastructure.resilience.DefaultCircuitBreaker;
import com.aijobhunter.agent.orchestrator.infrastructure.resilience.DefaultRetryCoordinator;
import com.aijobhunter.agent.orchestrator.infrastructure.resilience.DefaultTimeoutManager;
import com.aijobhunter.agent.orchestrator.support.TestAgents;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.infrastructure.audit.LoggingAuditLogger;
import com.aijobhunter.agent.runtime.infrastructure.engine.DefaultAgentExecutionEngine;
import com.aijobhunter.agent.runtime.infrastructure.event.InMemoryEventBus;
import com.aijobhunter.agent.runtime.infrastructure.factory.DefaultAgentFactory;
import com.aijobhunter.agent.runtime.infrastructure.lifecycle.DefaultAgentLifecycleManager;
import com.aijobhunter.agent.runtime.infrastructure.metrics.InMemoryAgentMetrics;
import com.aijobhunter.agent.runtime.infrastructure.policy.NoRetryPolicy;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultAgentRegistry;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.runtime.infrastructure.scheduler.ExecutorSchedulerPort;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultOrchestratorTest {

    private DefaultAgentRegistry registry;
    private DefaultOrchestrator orchestrator;
    private ExecutorSchedulerPort scheduler;
    private DefaultParallelExecutionEngine parallel;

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

        var eventBus = new InMemoryEventBus();
        var publisher = new RuntimeEventPublisherAdapter(eventBus);
        var nodeRunner = new NodeRunner(
                engine,
                new DefaultContextPropagator(),
                new DefaultTimeoutManager(),
                new DefaultCircuitBreaker(),
                new DefaultRetryCoordinator(),
                publisher,
                NoRetryPolicy.INSTANCE);
        parallel = new DefaultParallelExecutionEngine(nodeRunner);
        orchestrator = new DefaultOrchestrator(
                new DefaultExecutionPlanner(new DefaultAgentGraphBuilder(new DefaultDependencyResolver())),
                new DefaultSequentialExecutionEngine(nodeRunner),
                parallel,
                new DefaultConditionalExecutionEngine(nodeRunner),
                new DefaultAgentResultAggregator(),
                new DefaultFailureRecovery(new DefaultCompensationHandler(nodeRunner, publisher)),
                new InMemoryExecutionHistory(),
                new InMemoryOrchestratorMetrics(),
                new LoggingOrchestratorAuditTrail(),
                publisher,
                new DefaultTimeoutManager(),
                scheduler);
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdown();
        parallel.shutdown();
    }

    @Test
    void sequentialRunsInOrder() {
        registry.register(TestAgents.echo("s1"));
        registry.register(TestAgents.echo("s2"));
        var plan = OrchestrationPlan.builder()
                .planId("p-seq")
                .mode(OrchestrationMode.SEQUENTIAL)
                .nodes(List.of(
                        OrchestrationNode.builder(NodeId.of("n1"), AgentId.of("s1")).build(),
                        OrchestrationNode.builder(NodeId.of("n2"), AgentId.of("s2")).build()))
                .build();
        OrchestrationResult result =
                orchestrator.orchestrate(OrchestrationRequest.of(plan, Map.of("input", "i")));
        assertEquals(OrchestrationStatus.SUCCEEDED, result.status());
        assertEquals(2, result.nodeRecords().size());
        assertEquals("s1:i", result.aggregatedOutputs().get("n1"));
    }

    @Test
    void parallelRunsAll() {
        AtomicInteger c1 = new AtomicInteger();
        AtomicInteger c2 = new AtomicInteger();
        registry.register(TestAgents.counting("p1", c1));
        registry.register(TestAgents.counting("p2", c2));
        var plan = OrchestrationPlan.builder()
                .planId("p-par")
                .mode(OrchestrationMode.PARALLEL)
                .nodes(List.of(
                        OrchestrationNode.builder(NodeId.of("n1"), AgentId.of("p1")).build(),
                        OrchestrationNode.builder(NodeId.of("n2"), AgentId.of("p2")).build()))
                .build();
        OrchestrationResult result = orchestrator.orchestrate(OrchestrationRequest.of(plan, Map.of()));
        assertEquals(OrchestrationStatus.SUCCEEDED, result.status());
        assertEquals(1, c1.get());
        assertEquals(1, c2.get());
    }

    @Test
    void dagRespectsDependencies() {
        registry.register(TestAgents.echo("a"));
        registry.register(TestAgents.echo("b"));
        registry.register(TestAgents.echo("c"));
        var plan = OrchestrationPlan.builder()
                .planId("p-dag")
                .mode(OrchestrationMode.DAG)
                .nodes(List.of(
                        OrchestrationNode.builder(NodeId.of("n1"), AgentId.of("a")).build(),
                        OrchestrationNode.builder(NodeId.of("n2"), AgentId.of("b")).build(),
                        OrchestrationNode.builder(NodeId.of("n3"), AgentId.of("c"))
                                .dependsOn(Set.of(NodeId.of("n1"), NodeId.of("n2")))
                                .build()))
                .build();
        OrchestrationResult result =
                orchestrator.orchestrate(OrchestrationRequest.of(plan, Map.of("input", "z")));
        assertTrue(result.success());
        assertEquals(3, result.nodeRecords().size());
    }

    @Test
    void conditionalSkipsWhenUnmet() {
        registry.register(TestAgents.echo("cond"));
        var plan = OrchestrationPlan.builder()
                .planId("p-cond")
                .mode(OrchestrationMode.CONDITIONAL)
                .nodes(List.of(OrchestrationNode.builder(NodeId.of("n1"), AgentId.of("cond"))
                        .condition("flag", true)
                        .build()))
                .build();
        OrchestrationResult result = orchestrator.orchestrate(OrchestrationRequest.of(plan, Map.of()));
        assertEquals(1, result.nodeRecords().size());
        assertEquals(OrchestrationStatus.PENDING, result.nodeRecords().getFirst().status());
    }
}
