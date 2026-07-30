package com.aijobhunter.common.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class TextNormalizerTest {

    @Test
    void jaccardIdenticalSetsIsOne() {
        Set<String> a = Set.of("java", "spring");
        assertEquals(1.0, TextNormalizer.jaccard(a, a));
    }

    @Test
    void tokenizeSplitsSymbols() {
        Set<String> tokens = TextNormalizer.tokenize("Java/Spring-Boot + PostgreSQL");
        assertTrue(tokens.contains("java"));
        assertTrue(tokens.contains("spring"));
        assertTrue(tokens.contains("boot") || tokens.contains("postgresql"));
    }
}
