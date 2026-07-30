package com.aijobhunter.agent.tools.infrastructure.discovery;

import com.aijobhunter.agent.tools.application.port.ToolDiscovery;
import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.spi.ToolPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

/**
 * Discovers tools from {@link ToolPlugin} via ServiceLoader (MCP bridges can ship as plugins).
 */
public final class ServiceLoaderToolDiscovery implements ToolDiscovery {

    private final ClassLoader classLoader;

    public ServiceLoaderToolDiscovery() {
        this(Thread.currentThread().getContextClassLoader());
    }

    public ServiceLoaderToolDiscovery(ClassLoader classLoader) {
        this.classLoader = classLoader == null ? ToolPlugin.class.getClassLoader() : classLoader;
    }

    @Override
    public List<Tool> discover() {
        List<Tool> tools = new ArrayList<>();
        for (ToolPlugin plugin : ServiceLoader.load(ToolPlugin.class, classLoader)) {
            if (plugin.tools() != null) {
                tools.addAll(plugin.tools());
            }
        }
        return List.copyOf(tools);
    }
}
