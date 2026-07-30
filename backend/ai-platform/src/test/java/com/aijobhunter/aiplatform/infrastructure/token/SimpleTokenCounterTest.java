package com.aijobhunter.aiplatform.infrastructure.token;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SimpleTokenCounterTest {

    @Test
    void countsApprox() {
        assertEquals(0, new SimpleTokenCounter().count(""));
        assertTrue(new SimpleTokenCounter().count("abcd") >= 1);
    }
}
