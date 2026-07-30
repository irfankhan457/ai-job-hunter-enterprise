package com.aijobhunter.agent.runtime.infrastructure.discovery;

import com.aijobhunter.agent.runtime.application.port.ToolDiscovery;
import com.aijobhunter.agent.runtime.domain.spi.AgentPlugin;
import com.aijobhunter.agent.runtime.domain.tool.Tool;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

/**
 * Discovers tools contributed by {@link AgentPlugin} via {@link ServiceLoader}.
 */
public final class ServiceLoaderToolDiscovery implements ToolDiscovery {

    private final ClassLoader classLoader;

    public ServiceLoaderToolDiscovery() {
        this(Thread.currentThread().getContextClassLoader());
    }

    public ServiceLoaderToolDiscovery(ClassLoader classLoader) {
        this.classLoader = classLoader == null ? AgentPlugin.class.getClassLoader() : classLoader;
    }

    @Override
    public List<Tool> discover() {
        List<Tool> tools = new ArrayList<>();
        for (AgentPlugin plugin : ServiceLoader.load(AgentPlugin.class, classLoader)) {
            if (plugin.tools() != null) {
                tools.addAll(plugin.tools());
            }
        }
        return List.copyOf(tools);
    }
}
