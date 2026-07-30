package com.aijobhunter.aiplatform.infrastructure.prompt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import org.junit.jupiter.api.Test;

class InMemoryPromptRegistryTest {

    @Test
    void registersAndFindsLatest() {
        InMemoryPromptRegistry registry = new InMemoryPromptRegistry();
        registry.register(new PromptTemplate("greet", PromptVersion.of(1, 0, 0), "v1", ""));
        registry.register(new PromptTemplate("greet", PromptVersion.of(1, 1, 0), "v1.1", ""));
        assertTrue(registry.find("greet", PromptVersion.of(1, 0, 0)).isPresent());
        assertEquals("v1.1", registry.findLatest("greet").orElseThrow().template());
        assertEquals(2, registry.list("greet").size());
    }
}
