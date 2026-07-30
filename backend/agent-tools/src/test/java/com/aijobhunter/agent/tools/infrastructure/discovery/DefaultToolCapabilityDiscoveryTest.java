package com.aijobhunter.agent.tools.infrastructure.discovery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.infrastructure.builtin.BuiltinTools;
import com.aijobhunter.agent.tools.infrastructure.registry.DefaultToolRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultToolCapabilityDiscoveryTest {

    private DefaultToolCapabilityDiscovery discovery;

    @BeforeEach
    void setUp() {
        DefaultToolRegistry registry = new DefaultToolRegistry();
        BuiltinTools.all().forEach(registry::register);
        discovery = new DefaultToolCapabilityDiscovery(registry);
    }

    @Test
    void catalogsCapabilitiesAndCategories() {
        assertTrue(discovery.allCapabilities().contains("json.parse"));
        assertTrue(discovery.findByCapability("http.get").size() >= 1);
        assertTrue(discovery.findByCategory(ToolCategory.DATA).size() >= 2);
        assertEquals(8, discovery.catalog().size());
    }
}
