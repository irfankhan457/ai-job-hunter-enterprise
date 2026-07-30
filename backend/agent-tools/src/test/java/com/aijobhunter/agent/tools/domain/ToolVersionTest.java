package com.aijobhunter.agent.tools.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ToolVersionTest {

    @Test
    void parseAndCompare() {
        ToolVersion a = ToolVersion.parse("1.2.3");
        ToolVersion b = ToolVersion.of(1, 2, 4);
        assertEquals(1, a.major());
        assertEquals(2, a.minor());
        assertEquals(3, a.patch());
        assertTrue(a.compareTo(b) < 0);
        assertEquals("1.2.3", a.toString());
    }

    @Test
    void rejectsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> ToolVersion.of(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> ToolVersion.parse("1.2"));
        assertThrows(IllegalArgumentException.class, () -> ToolId.of(" "));
    }
}
