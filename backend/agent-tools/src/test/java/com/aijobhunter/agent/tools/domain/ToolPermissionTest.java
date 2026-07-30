package com.aijobhunter.agent.tools.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class ToolPermissionTest {

    @Test
    void openAllowsAnyone() {
        assertTrue(ToolPermission.open().isAllowed(Set.of()));
        assertTrue(ToolPermission.open().isAllowed(null));
    }

    @Test
    void requireNeedsAllScopes() {
        ToolPermission p = ToolPermission.require("tool:http", "tool:net");
        assertFalse(p.isAllowed(Set.of()));
        assertFalse(p.isAllowed(Set.of("tool:http")));
        assertTrue(p.isAllowed(Set.of("tool:http", "tool:net", "extra")));
    }
}
