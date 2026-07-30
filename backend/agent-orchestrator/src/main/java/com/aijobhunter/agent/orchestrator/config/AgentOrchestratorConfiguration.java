package com.aijobhunter.agent.orchestrator.config;

import com.aijobhunter.agent.orchestrator.application.port.AgentGraphBuilder;
import com.aijobhunter.agent.orchestrator.application.port.AgentResultAggregator;
import com.aijobhunter.agent.orchestrator.application.port.CircuitBreaker;
import com.aijobhunter.agent.orchestrator.application.port.CompensationHandler;
import com.aijobhunter.agent.orchestrator.application.port.ConditionalExecutionEngine;
import com.aijobhunter.agent.orchestrator.application.port.ContextPropagator;
import com.aijobhunter.agent.orchestrator.application.port.DependencyResolver;
import com.aijobhunter.agent.orchestrator.application.port.ExecutionHistory;
import com.aijobhunter.agent.orchestrator.application.port.ExecutionPlanner;
import com.aijobhunter.agent.orchestrator.application.port.FailureRecovery;
import com.aijobhunter.agent.orchestrator.application.port.Orchestrator;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorAuditTrail;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorEventPublisher;
import com.aijobhunter.agent.orchestrator.application.port.OrchestratorMetrics;
import com.aijobhunter.agent.orchestrator.application.port.ParallelExecutionEngine;
import com.aijobhunter.agent.orchestrator.application.port.RetryCoordinator;
import com.aijobhunter.agent.orchestrator.application.port.SequentialExecutionEngine;
import com.aijobhunter.agent.orchestrator.application.port.TimeoutManager;
import com.aijobhunter.agent.orchestrator.infrastructure.DefaultOrchestrator;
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
import com.aijobhunter.agent.runtime.application.port.AgentExecutionEngine;
import com.aijobhunter.agent.runtime.application.port.EventBus;
import com.aijobhunter.agent.runtime.application.port.SchedulerPort;
import com.aijobhunter.agent.runtime.infrastructure.policy.NoRetryPolicy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring wiring for the AI Orchestrator. Requires agent-runtime beans on the classpath.
 * No HTTP endpoints.
 */
@Configuration
public class AgentOrchestratorConfiguration {

    @Bean
    @ConditionalOnMissingBean
    DependencyResolver dependencyResolver() {
        return new DefaultDependencyResolver();
    }

    @Bean
    @ConditionalOnMissingBean
    AgentGraphBuilder agentGraphBuilder(DependencyResolver dependencyResolver) {
        return new DefaultAgentGraphBuilder(dependencyResolver);
    }

    @Bean
    @ConditionalOnMissingBean
    ExecutionPlanner executionPlanner(AgentGraphBuilder agentGraphBuilder) {
        return new DefaultExecutionPlanner(agentGraphBuilder);
    }

    @Bean
    @ConditionalOnMissingBean
    ContextPropagator contextPropagator() {
        return new DefaultContextPropagator();
    }

    @Bean
    @ConditionalOnMissingBean
    TimeoutManager timeoutManager() {
        return new DefaultTimeoutManager();
    }

    @Bean
    @ConditionalOnMissingBean
    CircuitBreaker circuitBreaker() {
        return new DefaultCircuitBreaker();
    }

    @Bean
    @ConditionalOnMissingBean
    RetryCoordinator retryCoordinator() {
        return new DefaultRetryCoordinator();
    }

    @Bean
    @ConditionalOnMissingBean
    OrchestratorEventPublisher orchestratorEventPublisher(EventBus eventBus) {
        return new RuntimeEventPublisherAdapter(eventBus);
    }

    @Bean
    @ConditionalOnMissingBean
    NodeRunner nodeRunner(
            AgentExecutionEngine agentExecutionEngine,
            ContextPropagator contextPropagator,
            TimeoutManager timeoutManager,
            CircuitBreaker circuitBreaker,
            RetryCoordinator retryCoordinator,
            OrchestratorEventPublisher eventPublisher) {
        return new NodeRunner(
                agentExecutionEngine,
                contextPropagator,
                timeoutManager,
                circuitBreaker,
                retryCoordinator,
                eventPublisher,
                NoRetryPolicy.INSTANCE);
    }

    @Bean
    @ConditionalOnMissingBean
    SequentialExecutionEngine sequentialExecutionEngine(NodeRunner nodeRunner) {
        return new DefaultSequentialExecutionEngine(nodeRunner);
    }

    @Bean
    @ConditionalOnMissingBean
    ParallelExecutionEngine parallelExecutionEngine(NodeRunner nodeRunner) {
        return new DefaultParallelExecutionEngine(nodeRunner);
    }

    @Bean
    @ConditionalOnMissingBean
    ConditionalExecutionEngine conditionalExecutionEngine(NodeRunner nodeRunner) {
        return new DefaultConditionalExecutionEngine(nodeRunner);
    }

    @Bean
    @ConditionalOnMissingBean
    AgentResultAggregator agentResultAggregator() {
        return new DefaultAgentResultAggregator();
    }

    @Bean
    @ConditionalOnMissingBean
    CompensationHandler compensationHandler(NodeRunner nodeRunner, OrchestratorEventPublisher eventPublisher) {
        return new DefaultCompensationHandler(nodeRunner, eventPublisher);
    }

    @Bean
    @ConditionalOnMissingBean
    FailureRecovery failureRecovery(CompensationHandler compensationHandler) {
        return new DefaultFailureRecovery(compensationHandler);
    }

    @Bean
    @ConditionalOnMissingBean
    ExecutionHistory executionHistory() {
        return new InMemoryExecutionHistory();
    }

    @Bean
    @ConditionalOnMissingBean
    OrchestratorMetrics orchestratorMetrics() {
        return new InMemoryOrchestratorMetrics();
    }

    @Bean
    @ConditionalOnMissingBean
    OrchestratorAuditTrail orchestratorAuditTrail() {
        return new LoggingOrchestratorAuditTrail();
    }

    @Bean
    @ConditionalOnMissingBean
    Orchestrator orchestrator(
            ExecutionPlanner planner,
            SequentialExecutionEngine sequentialExecutionEngine,
            ParallelExecutionEngine parallelExecutionEngine,
            ConditionalExecutionEngine conditionalExecutionEngine,
            AgentResultAggregator aggregator,
            FailureRecovery failureRecovery,
            ExecutionHistory history,
            OrchestratorMetrics metrics,
            OrchestratorAuditTrail auditTrail,
            OrchestratorEventPublisher eventPublisher,
            TimeoutManager timeoutManager,
            SchedulerPort schedulerPort) {
        return new DefaultOrchestrator(
                planner,
                sequentialExecutionEngine,
                parallelExecutionEngine,
                conditionalExecutionEngine,
                aggregator,
                failureRecovery,
                history,
                metrics,
                auditTrail,
                eventPublisher,
                timeoutManager,
                schedulerPort);
    }
}
