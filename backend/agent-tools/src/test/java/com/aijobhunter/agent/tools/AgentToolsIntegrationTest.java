package com.aijobhunter.agent.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.application.port.ToolCapabilityDiscovery;
import com.aijobhunter.agent.tools.application.port.ToolExecutor;
import com.aijobhunter.agent.tools.application.port.ToolHealthCheck;
import com.aijobhunter.agent.tools.application.port.ToolRegistry;
import com.aijobhunter.agent.tools.config.AgentToolsConfiguration;
import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolResult;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Spring DI integration for the tool framework (no web layer).
 */
@SpringBootTest(classes = AgentToolsIntegrationTest.TestApp.class)
class AgentToolsIntegrationTest {

    @SpringBootConfiguration
    @Import(AgentToolsConfiguration.class)
    static class TestApp {
    }

    @Autowired
    ToolRegistry toolFrameworkRegistry;

    @Autowired
    ToolExecutor toolExecutor;

    @Autowired
    ToolCapabilityDiscovery toolCapabilityDiscovery;

    @Autowired
    ToolHealthCheck toolHealthCheck;

    @Test
    void autoRegistersBuiltinsAndExecutes() {
        assertTrue(toolFrameworkRegistry.find(ToolId.of("json")).isPresent());
        assertTrue(toolFrameworkRegistry.find(ToolId.of("text")).isPresent());
        assertTrue(toolFrameworkRegistry.find(ToolId.of("template")).isPresent());
        assertEquals(8, toolFrameworkRegistry.list().size());

        assertTrue(toolCapabilityDiscovery.allCapabilities().contains("json.parse"));
        assertFalse(toolCapabilityDiscovery.findByCategory(ToolCategory.DATA).isEmpty());

        ToolResult result = toolExecutor.execute(
                ToolId.of("json"),
                Map.of("op", "parse", "text", "{\"ok\":true}"),
                ToolContext.builder().correlationId("it-1").build());

        assertTrue(result.success());
        assertInstanceOfMap(result.data().orElseThrow());

        ToolResult text = toolExecutor.execute(
                ToolId.of("text"),
                Map.of("op", "upper", "text", "agent"),
                ToolContext.builder().build());
        assertEquals("AGENT", text.data().orElseThrow());

        assertEquals(
                ToolHealthCheck.Status.UP,
                toolHealthCheck.check(ToolId.of("json")).status());
        assertEquals(8, toolHealthCheck.checkAll().size());
    }

    @Test
    void enforcesPermissionsOnHttpTool() {
        ToolResult denied = toolExecutor.execute(
                ToolId.of("http"),
                Map.of("url", "http://127.0.0.1:1/", "method", "GET"),
                ToolContext.builder().grantedScopes(Set.of()).build());
        assertFalse(denied.success());
        assertEquals("TOOL_PERMISSION", denied.errorCode().orElseThrow());
    }

    @Test
    void validatesRequiredArgs() {
        ToolResult missing = toolExecutor.execute(
                ToolId.of("json"), Map.of(), ToolContext.builder().build());
        assertFalse(missing.success());
        assertEquals("TOOL_VALIDATION", missing.errorCode().orElseThrow());
    }

    private static void assertInstanceOfMap(Object value) {
        assertTrue(value instanceof Map<?, ?>, "expected map data");
    }
}
