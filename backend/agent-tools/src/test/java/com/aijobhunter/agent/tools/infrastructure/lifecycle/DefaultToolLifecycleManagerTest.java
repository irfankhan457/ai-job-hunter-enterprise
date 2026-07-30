package com.aijobhunter.agent.tools.infrastructure.lifecycle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolLifecycleState;
import org.junit.jupiter.api.Test;

class DefaultToolLifecycleManagerTest {

    @Test
    void transitions() {
        DefaultToolLifecycleManager mgr = new DefaultToolLifecycleManager();
        ToolId id = ToolId.of("json");

        mgr.onRegistered(id);
        assertEquals(ToolLifecycleState.REGISTERED, mgr.stateOf(id).orElseThrow());

        mgr.onReady(id);
        assertEquals(ToolLifecycleState.READY, mgr.stateOf(id).orElseThrow());

        mgr.onDegraded(id, "slow");
        assertEquals(ToolLifecycleState.DEGRADED, mgr.stateOf(id).orElseThrow());

        mgr.onFailed(id, "broken");
        assertEquals(ToolLifecycleState.FAILED, mgr.stateOf(id).orElseThrow());

        mgr.onStopped(id);
        assertEquals(ToolLifecycleState.STOPPED, mgr.stateOf(id).orElseThrow());

        assertTrue(mgr.stateOf(ToolId.of("missing")).isEmpty());
    }
}
