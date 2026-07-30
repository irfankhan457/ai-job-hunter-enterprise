package com.aijobhunter.agent.runtime.infrastructure.spi;

import com.aijobhunter.agent.runtime.application.port.PluginLoader;
import com.aijobhunter.agent.runtime.domain.spi.AgentPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

public final class ServiceLoaderPluginLoader implements PluginLoader {

    private final ClassLoader classLoader;

    public ServiceLoaderPluginLoader() {
        this(Thread.currentThread().getContextClassLoader());
    }

    public ServiceLoaderPluginLoader(ClassLoader classLoader) {
        this.classLoader = classLoader == null ? AgentPlugin.class.getClassLoader() : classLoader;
    }

    @Override
    public List<AgentPlugin> loadPlugins() {
        List<AgentPlugin> plugins = new ArrayList<>();
        ServiceLoader.load(AgentPlugin.class, classLoader).forEach(plugins::add);
        return List.copyOf(plugins);
    }
}
