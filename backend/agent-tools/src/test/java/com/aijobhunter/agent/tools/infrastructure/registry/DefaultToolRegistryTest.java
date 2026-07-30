package com.aijobhunter.agent.tools.infrastructure.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.support.FixedTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultToolRegistryTest {

    private DefaultToolRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new DefaultToolRegistry();
    }

    @Test
    void registerFindAndVersion() {
        FixedTool tool = FixedTool.echo("echo");
        registry.register(tool);

        assertTrue(registry.find(ToolId.of("echo")).isPresent());
        assertTrue(registry.find(ToolId.of("echo"), ToolVersion.of(1, 0, 0)).isPresent());
        assertTrue(registry.find(ToolId.of("echo"), ToolVersion.of(9, 0, 0)).isEmpty());
        assertEquals(1, registry.list().size());
        assertEquals(1, registry.listMetadata().size());
    }

    @Test
    void findByCategoryAndCapability() {
        registry.register(FixedTool.echo("echo"));
        assertEquals(1, registry.findByCategory(ToolCategory.CUSTOM).size());
        assertEquals(1, registry.findByCapability("test").size());
        assertEquals(0, registry.findByCapability("missing").size());
    }

    @Test
    void unregisterRemoves() {
        registry.register(FixedTool.echo("echo"));
        registry.unregister(ToolId.of("echo"));
        assertTrue(registry.find(ToolId.of("echo")).isEmpty());
    }

    @Test
    void rejectsNullTool() {
        assertThrows(IllegalArgumentException.class, () -> registry.register(null));
    }
}
