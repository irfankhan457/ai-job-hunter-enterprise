package com.aijobhunter.aiplatform.infrastructure.prompt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SimplePromptRendererTest {

    @Test
    void rendersPlaceholders() {
        var renderer = new SimplePromptRenderer();
        String out = renderer.render(
                new PromptTemplate("t", PromptVersion.of(1, 0, 0), "Hello {{ name }}!", ""),
                Map.of("name", "Ada"));
        assertEquals("Hello Ada!", out);
    }
}
