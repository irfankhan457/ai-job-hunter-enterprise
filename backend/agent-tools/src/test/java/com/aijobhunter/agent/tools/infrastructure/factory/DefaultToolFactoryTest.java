package com.aijobhunter.agent.tools.infrastructure.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolNotFoundException;
import com.aijobhunter.agent.tools.infrastructure.config.InMemoryToolConfigurationStore;
import com.aijobhunter.agent.tools.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.tools.support.FixedTool;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultToolFactoryTest {

    private DefaultToolRegistry registry;
    private InMemoryToolConfigurationStore store;
    private DefaultToolFactory factory;

    @BeforeEach
    void setUp() {
        registry = new DefaultToolRegistry();
        store = new InMemoryToolConfigurationStore();
        factory = new DefaultToolFactory(registry, store);
        registry.register(FixedTool.echo("echo"));
    }

    @Test
    void createById() {
        assertEquals("echo", factory.create(ToolId.of("echo")).id().value());
    }

    @Test
    void createByVersion() {
        assertEquals("echo", factory.create(ToolId.of("echo"), ToolVersion.of(1, 0, 0)).id().value());
    }

    @Test
    void createStoresConfiguration() {
        factory.create(ToolId.of("echo"), Map.of("baseDir", "/tmp"));
        assertTrue(store.getOrEmpty(ToolId.of("echo")).containsKey("baseDir"));
    }

    @Test
    void notFound() {
        assertThrows(ToolNotFoundException.class, () -> factory.create(ToolId.of("missing")));
    }
}
