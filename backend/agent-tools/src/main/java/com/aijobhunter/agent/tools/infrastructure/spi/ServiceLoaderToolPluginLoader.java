package com.aijobhunter.agent.tools.infrastructure.spi;

import com.aijobhunter.agent.tools.application.port.ToolPluginLoader;
import com.aijobhunter.agent.tools.domain.spi.ToolPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

public final class ServiceLoaderToolPluginLoader implements ToolPluginLoader {

    private final ClassLoader classLoader;

    public ServiceLoaderToolPluginLoader() {
        this(Thread.currentThread().getContextClassLoader());
    }

    public ServiceLoaderToolPluginLoader(ClassLoader classLoader) {
        this.classLoader = classLoader == null ? ToolPlugin.class.getClassLoader() : classLoader;
    }

    @Override
    public List<ToolPlugin> loadPlugins() {
        List<ToolPlugin> plugins = new ArrayList<>();
        ServiceLoader.load(ToolPlugin.class, classLoader).forEach(plugins::add);
        return List.copyOf(plugins);
    }
}
