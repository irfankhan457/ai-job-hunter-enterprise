package com.aijobhunter.agent.runtime.config;

import com.aijobhunter.agent.runtime.application.port.AgentExecutionEngine;
import com.aijobhunter.agent.runtime.application.port.AgentFactory;
import com.aijobhunter.agent.runtime.application.port.AgentLifecycleManager;
import com.aijobhunter.agent.runtime.application.port.AgentMetrics;
import com.aijobhunter.agent.runtime.application.port.AgentRegistry;
import com.aijobhunter.agent.runtime.application.port.AuditLogger;
import com.aijobhunter.agent.runtime.application.port.EventBus;
import com.aijobhunter.agent.runtime.application.port.PluginLoader;
import com.aijobhunter.agent.runtime.application.port.SchedulerPort;
import com.aijobhunter.agent.runtime.application.port.ToolDiscovery;
import com.aijobhunter.agent.runtime.application.port.ToolRegistry;
import com.aijobhunter.agent.runtime.application.port.WorkflowExecutor;
import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.spi.AgentPlugin;
import com.aijobhunter.agent.runtime.domain.tool.Tool;
import com.aijobhunter.agent.runtime.infrastructure.audit.LoggingAuditLogger;
import com.aijobhunter.agent.runtime.infrastructure.discovery.ServiceLoaderToolDiscovery;
import com.aijobhunter.agent.runtime.infrastructure.engine.DefaultAgentExecutionEngine;
import com.aijobhunter.agent.runtime.infrastructure.event.InMemoryEventBus;
import com.aijobhunter.agent.runtime.infrastructure.factory.DefaultAgentFactory;
import com.aijobhunter.agent.runtime.infrastructure.lifecycle.DefaultAgentLifecycleManager;
import com.aijobhunter.agent.runtime.infrastructure.metrics.InMemoryAgentMetrics;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultAgentRegistry;
import com.aijobhunter.agent.runtime.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.runtime.infrastructure.scheduler.ExecutorSchedulerPort;
import com.aijobhunter.agent.runtime.infrastructure.spi.ServiceLoaderPluginLoader;
import com.aijobhunter.agent.runtime.infrastructure.workflow.DefaultWorkflowExecutor;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring wiring for the agent runtime. Import via {@code @Import(AgentRuntimeAutoConfiguration.class)}.
 * Does not expose HTTP endpoints (no OpenAPI).
 */
@Configuration
public class AgentRuntimeAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    AgentRegistry agentRegistry() {
        return new DefaultAgentRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolRegistry toolRegistry() {
        return new DefaultToolRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    AgentFactory agentFactory(AgentRegistry agentRegistry) {
        return new DefaultAgentFactory(agentRegistry);
    }

    @Bean
    @ConditionalOnMissingBean
    AgentLifecycleManager agentLifecycleManager() {
        return new DefaultAgentLifecycleManager();
    }

    @Bean
    @ConditionalOnMissingBean
    EventBus agentEventBus() {
        return new InMemoryEventBus();
    }

    @Bean
    @ConditionalOnMissingBean
    AgentMetrics agentMetrics() {
        return new InMemoryAgentMetrics();
    }

    @Bean
    @ConditionalOnMissingBean
    AuditLogger agentAuditLogger() {
        return new LoggingAuditLogger();
    }

    @Bean
    @ConditionalOnMissingBean
    SchedulerPort agentSchedulerPort() {
        return new ExecutorSchedulerPort();
    }

    @Bean
    @ConditionalOnMissingBean
    PluginLoader agentPluginLoader() {
        return new ServiceLoaderPluginLoader();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolDiscovery toolDiscovery() {
        return new ServiceLoaderToolDiscovery();
    }

    @Bean
    @ConditionalOnMissingBean
    AgentExecutionEngine agentExecutionEngine(
            AgentFactory agentFactory,
            AgentLifecycleManager lifecycleManager,
            EventBus eventBus,
            AgentMetrics metrics,
            AuditLogger auditLogger,
            ToolRegistry toolRegistry,
            SchedulerPort schedulerPort) {
        return new DefaultAgentExecutionEngine(
                agentFactory, lifecycleManager, eventBus, metrics, auditLogger, toolRegistry, schedulerPort);
    }

    @Bean
    @ConditionalOnMissingBean
    WorkflowExecutor workflowExecutor(AgentExecutionEngine engine, EventBus eventBus) {
        return new DefaultWorkflowExecutor(engine, eventBus);
    }

    @Bean
    AgentRuntimeBootstrap agentRuntimeBootstrap(
            PluginLoader pluginLoader,
            AgentRegistry agentRegistry,
            ToolRegistry toolRegistry,
            ToolDiscovery toolDiscovery) {
        return new AgentRuntimeBootstrap(pluginLoader, agentRegistry, toolRegistry, toolDiscovery);
    }

    /**
     * Registers SPI plugins and discovered tools at startup.
     */
    public static final class AgentRuntimeBootstrap {
        private final PluginLoader pluginLoader;
        private final AgentRegistry agentRegistry;
        private final ToolRegistry toolRegistry;
        private final ToolDiscovery toolDiscovery;

        public AgentRuntimeBootstrap(
                PluginLoader pluginLoader,
                AgentRegistry agentRegistry,
                ToolRegistry toolRegistry,
                ToolDiscovery toolDiscovery) {
            this.pluginLoader = pluginLoader;
            this.agentRegistry = agentRegistry;
            this.toolRegistry = toolRegistry;
            this.toolDiscovery = toolDiscovery;
        }

        @PostConstruct
        public void load() {
            for (AgentPlugin plugin : pluginLoader.loadPlugins()) {
                for (Agent agent : plugin.agents()) {
                    agentRegistry.register(agent);
                }
                for (Tool tool : plugin.tools()) {
                    toolRegistry.register(tool);
                }
            }
            for (Tool tool : toolDiscovery.discover()) {
                toolRegistry.register(tool);
            }
        }
    }
}
