package com.aijobhunter.agent.tools.infrastructure.registration;

import com.aijobhunter.agent.tools.application.port.ToolAutoRegistration;
import com.aijobhunter.agent.tools.application.port.ToolDiscovery;
import com.aijobhunter.agent.tools.application.port.ToolLifecycleManager;
import com.aijobhunter.agent.tools.application.port.ToolPluginLoader;
import com.aijobhunter.agent.tools.application.port.ToolRegistry;
import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.spi.ToolPlugin;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class DefaultToolAutoRegistration implements ToolAutoRegistration {

    private final ToolRegistry registry;
    private final ToolDiscovery discovery;
    private final ToolPluginLoader pluginLoader;
    private final ToolLifecycleManager lifecycleManager;
    private final Supplier<List<Tool>> builtInSupplier;

    public DefaultToolAutoRegistration(
            ToolRegistry registry,
            ToolDiscovery discovery,
            ToolPluginLoader pluginLoader,
            ToolLifecycleManager lifecycleManager,
            Supplier<List<Tool>> builtInSupplier) {
        this.registry = Objects.requireNonNull(registry);
        this.discovery = Objects.requireNonNull(discovery);
        this.pluginLoader = Objects.requireNonNull(pluginLoader);
        this.lifecycleManager = Objects.requireNonNull(lifecycleManager);
        this.builtInSupplier = builtInSupplier == null ? List::of : builtInSupplier;
    }

    @Override
    public int registerAll() {
        int count = 0;
        for (Tool tool : builtInSupplier.get()) {
            count += registerOne(tool);
        }
        for (ToolPlugin plugin : pluginLoader.loadPlugins()) {
            for (Tool tool : plugin.tools()) {
                count += registerOne(tool);
            }
        }
        for (Tool tool : discovery.discover()) {
            count += registerOne(tool);
        }
        return count;
    }

    private int registerOne(Tool tool) {
        if (tool == null) {
            return 0;
        }
        registry.register(tool);
        lifecycleManager.onRegistered(tool.id());
        lifecycleManager.onReady(tool.id());
        return 1;
    }
}
