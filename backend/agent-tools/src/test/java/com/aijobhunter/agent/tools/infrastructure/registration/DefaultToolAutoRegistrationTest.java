package com.aijobhunter.agent.tools.infrastructure.registration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolLifecycleState;
import com.aijobhunter.agent.tools.domain.spi.ToolPlugin;
import com.aijobhunter.agent.tools.infrastructure.discovery.ServiceLoaderToolDiscovery;
import com.aijobhunter.agent.tools.infrastructure.lifecycle.DefaultToolLifecycleManager;
import com.aijobhunter.agent.tools.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.tools.infrastructure.spi.ServiceLoaderToolPluginLoader;
import com.aijobhunter.agent.tools.support.FixedTool;
import java.util.List;
import org.junit.jupiter.api.Test;

class DefaultToolAutoRegistrationTest {

    @Test
    void registersBuiltinsAndPlugins() {
        DefaultToolRegistry registry = new DefaultToolRegistry();
        DefaultToolLifecycleManager lifecycle = new DefaultToolLifecycleManager();

        DefaultToolAutoRegistration reg = new DefaultToolAutoRegistration(
                registry,
                new ServiceLoaderToolDiscovery(),
                () -> List.of(new ToolPlugin() {
                    @Override
                    public String pluginId() {
                        return "test-plugin";
                    }

                    @Override
                    public List<com.aijobhunter.agent.tools.domain.Tool> tools() {
                        return List.of(FixedTool.echo("plugin-echo"));
                    }
                }),
                lifecycle,
                () -> List.of(FixedTool.echo("builtin-echo")));

        int count = reg.registerAll();
        assertTrue(count >= 2);
        assertTrue(registry.find(ToolId.of("builtin-echo")).isPresent());
        assertTrue(registry.find(ToolId.of("plugin-echo")).isPresent());
        assertEquals(ToolLifecycleState.READY, lifecycle.stateOf(ToolId.of("builtin-echo")).orElseThrow());
    }
}
