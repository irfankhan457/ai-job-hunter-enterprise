package com.aijobhunter.agent.tools.config;

import com.aijobhunter.agent.tools.application.port.ToolAudit;
import com.aijobhunter.agent.tools.application.port.ToolAutoRegistration;
import com.aijobhunter.agent.tools.application.port.ToolCapabilityDiscovery;
import com.aijobhunter.agent.tools.application.port.ToolConfigurationStore;
import com.aijobhunter.agent.tools.application.port.ToolDiscovery;
import com.aijobhunter.agent.tools.application.port.ToolExecutor;
import com.aijobhunter.agent.tools.application.port.ToolFactory;
import com.aijobhunter.agent.tools.application.port.ToolHealthCheck;
import com.aijobhunter.agent.tools.application.port.ToolLifecycleManager;
import com.aijobhunter.agent.tools.application.port.ToolMetrics;
import com.aijobhunter.agent.tools.application.port.ToolPluginLoader;
import com.aijobhunter.agent.tools.application.port.ToolRegistry;
import com.aijobhunter.agent.tools.application.port.ToolValidator;
import com.aijobhunter.agent.tools.infrastructure.audit.LoggingToolAudit;
import com.aijobhunter.agent.tools.infrastructure.builtin.BuiltinTools;
import com.aijobhunter.agent.tools.infrastructure.config.InMemoryToolConfigurationStore;
import com.aijobhunter.agent.tools.infrastructure.discovery.DefaultToolCapabilityDiscovery;
import com.aijobhunter.agent.tools.infrastructure.discovery.ServiceLoaderToolDiscovery;
import com.aijobhunter.agent.tools.infrastructure.executor.DefaultToolExecutor;
import com.aijobhunter.agent.tools.infrastructure.factory.DefaultToolFactory;
import com.aijobhunter.agent.tools.infrastructure.health.DefaultToolHealthCheck;
import com.aijobhunter.agent.tools.infrastructure.lifecycle.DefaultToolLifecycleManager;
import com.aijobhunter.agent.tools.infrastructure.metrics.InMemoryToolMetrics;
import com.aijobhunter.agent.tools.infrastructure.registration.DefaultToolAutoRegistration;
import com.aijobhunter.agent.tools.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.tools.infrastructure.spi.ServiceLoaderToolPluginLoader;
import com.aijobhunter.agent.tools.infrastructure.validation.DefaultToolValidator;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring DI for the tool framework. No HTTP endpoints.
 * Future MCP connectors register via {@link com.aijobhunter.agent.tools.domain.spi.ToolPlugin}.
 */
@Configuration
public class AgentToolsConfiguration {

    @Bean
    @ConditionalOnMissingBean
    ToolRegistry toolFrameworkRegistry() {
        return new DefaultToolRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolConfigurationStore toolConfigurationStore() {
        return new InMemoryToolConfigurationStore();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolFactory toolFrameworkFactory(ToolRegistry toolFrameworkRegistry, ToolConfigurationStore store) {
        return new DefaultToolFactory(toolFrameworkRegistry, store);
    }

    @Bean
    @ConditionalOnMissingBean
    ToolValidator toolValidator() {
        return new DefaultToolValidator();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolLifecycleManager toolLifecycleManager() {
        return new DefaultToolLifecycleManager();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolMetrics toolFrameworkMetrics() {
        return new InMemoryToolMetrics();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolAudit toolAudit() {
        return new LoggingToolAudit();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolDiscovery toolFrameworkDiscovery() {
        return new ServiceLoaderToolDiscovery();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolPluginLoader toolPluginLoader() {
        return new ServiceLoaderToolPluginLoader();
    }

    @Bean
    @ConditionalOnMissingBean
    ToolExecutor toolExecutor(
            ToolFactory toolFrameworkFactory,
            ToolValidator toolValidator,
            ToolMetrics toolFrameworkMetrics,
            ToolAudit toolAudit,
            ToolLifecycleManager toolLifecycleManager,
            ToolConfigurationStore toolConfigurationStore) {
        return new DefaultToolExecutor(
                toolFrameworkFactory,
                toolValidator,
                toolFrameworkMetrics,
                toolAudit,
                toolLifecycleManager,
                toolConfigurationStore);
    }

    @Bean
    @ConditionalOnMissingBean
    ToolCapabilityDiscovery toolCapabilityDiscovery(ToolRegistry toolFrameworkRegistry) {
        return new DefaultToolCapabilityDiscovery(toolFrameworkRegistry);
    }

    @Bean
    @ConditionalOnMissingBean
    ToolHealthCheck toolHealthCheck(ToolRegistry toolFrameworkRegistry, ToolLifecycleManager lifecycle) {
        return new DefaultToolHealthCheck(toolFrameworkRegistry, lifecycle);
    }

    @Bean
    @ConditionalOnMissingBean
    ToolAutoRegistration toolAutoRegistration(
            ToolRegistry toolFrameworkRegistry,
            ToolDiscovery toolFrameworkDiscovery,
            ToolPluginLoader toolPluginLoader,
            ToolLifecycleManager toolLifecycleManager) {
        return new DefaultToolAutoRegistration(
                toolFrameworkRegistry,
                toolFrameworkDiscovery,
                toolPluginLoader,
                toolLifecycleManager,
                BuiltinTools::all);
    }

    @Bean
    ToolFrameworkBootstrap toolFrameworkBootstrap(ToolAutoRegistration toolAutoRegistration) {
        return new ToolFrameworkBootstrap(toolAutoRegistration);
    }

    public static final class ToolFrameworkBootstrap {
        private final ToolAutoRegistration autoRegistration;

        public ToolFrameworkBootstrap(ToolAutoRegistration autoRegistration) {
            this.autoRegistration = autoRegistration;
        }

        @PostConstruct
        public void start() {
            autoRegistration.registerAll();
        }
    }
}
