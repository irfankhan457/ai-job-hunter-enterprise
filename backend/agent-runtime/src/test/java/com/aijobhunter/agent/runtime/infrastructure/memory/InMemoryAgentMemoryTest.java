package com.aijobhunter.agent.runtime.infrastructure.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InMemoryAgentMemoryTest {

    @Test
    void putGetTypedClear() {
        InMemoryAgentMemory memory = new InMemoryAgentMemory();
        memory.put("k", 42);
        assertEquals(42, memory.get("k", Integer.class).orElseThrow());
        memory.clear();
        assertTrue(memory.snapshot().isEmpty());
    }
}
