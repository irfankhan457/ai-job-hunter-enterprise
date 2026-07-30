package com.aijobhunter.agent.tools.infrastructure.health;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.aijobhunter.agent.tools.application.port.ToolHealthCheck.HealthStatus;
import com.aijobhunter.agent.tools.application.port.ToolHealthCheck.Status;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.infrastructure.lifecycle.DefaultToolLifecycleManager;
import com.aijobhunter.agent.tools.infrastructure.registry.DefaultToolRegistry;
import com.aijobhunter.agent.tools.support.FixedTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultToolHealthCheckTest {

    private DefaultToolRegistry registry;
    private DefaultToolLifecycleManager lifecycle;
    private DefaultToolHealthCheck health;

    @BeforeEach
    void setUp() {
        registry = new DefaultToolRegistry();
        lifecycle = new DefaultToolLifecycleManager();
        health = new DefaultToolHealthCheck(registry, lifecycle);
        registry.register(FixedTool.echo("echo"));
        lifecycle.onReady(ToolId.of("echo"));
    }

    @Test
    void reportsUpDownAndAll() {
        assertEquals(Status.UP, health.check(ToolId.of("echo")).status());
        assertEquals(Status.DOWN, health.check(ToolId.of("missing")).status());

        lifecycle.onFailed(ToolId.of("echo"), "x");
        HealthStatus failed = health.check(ToolId.of("echo"));
        assertEquals(Status.DOWN, failed.status());

        assertEquals(1, health.checkAll().size());
    }
}
