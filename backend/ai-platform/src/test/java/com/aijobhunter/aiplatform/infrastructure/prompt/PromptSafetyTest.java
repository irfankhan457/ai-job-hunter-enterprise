package com.aijobhunter.aiplatform.infrastructure.prompt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PromptSafetyTest {

    @Test
    void stripsControlCharactersAndNestedPlaceholders() {
        String raw = "Hello\u0000world {{inject}} more";
        String clean = PromptSafety.sanitizeUntrusted(raw);
        assertFalse(clean.contains("\u0000"));
        assertFalse(clean.contains("{{"));
        assertTrue(clean.contains("Hello"));
        assertTrue(clean.contains("inject"));
    }

    @Test
    void truncatesLongInput() {
        String longText = "a".repeat(20_000);
        String clean = PromptSafety.sanitizeUntrusted(longText, 100);
        assertEquals(100, clean.length());
    }

    @Test
    void rendererSanitizesVariables() {
        SimplePromptRenderer renderer = new SimplePromptRenderer();
        String out = renderer.render("X={{ data }}", java.util.Map.of("data", "ok {{evil}}"));
        assertTrue(out.contains("ok"));
        assertFalse(out.contains("{{evil}}"));
    }
}
