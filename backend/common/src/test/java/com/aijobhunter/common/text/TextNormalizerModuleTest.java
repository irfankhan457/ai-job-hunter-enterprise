package com.aijobhunter.common.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class TextNormalizerModuleTest {

    @Test
    void emptyJaccardIsZero() {
        assertEquals(0.0, TextNormalizer.jaccard(Set.of(), Set.of("a")));
        assertEquals(0.0, TextNormalizer.jaccard(Set.of("a"), Set.of()));
        assertEquals(0.0, TextNormalizer.jaccard(Set.of(), Set.of()));
    }

    @Test
    void normalizeCollapsesWhitespaceAndLowercases() {
        assertEquals("spring boot", TextNormalizer.normalize("  Spring   BOOT "));
        assertEquals("", TextNormalizer.normalize(null));
    }

    @Test
    void tokenizeSplitsSymbols() {
        Set<String> tokens = TextNormalizer.tokenize("Java/Spring-Boot + C#");
        assertTrue(tokens.contains("java"));
        assertTrue(tokens.contains("spring") || tokens.contains("boot"));
    }

    @Test
    void jaccardIdenticalIsOne() {
        Set<String> set = Set.of("java", "kotlin");
        assertEquals(1.0, TextNormalizer.jaccard(set, set));
    }
}
