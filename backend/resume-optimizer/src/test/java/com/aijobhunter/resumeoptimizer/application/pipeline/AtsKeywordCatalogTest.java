package com.aijobhunter.resumeoptimizer.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class AtsKeywordCatalogTest {

    @Test
    void normalizesAliasesAndExtractsKnownSkills() {
        assertEquals("javascript", AtsKeywordCatalog.normalize("JS"));
        assertEquals("postgresql", AtsKeywordCatalog.normalize("Postgres"));
        assertEquals("spring", AtsKeywordCatalog.normalize("Spring Boot"));

        Set<String> keys = AtsKeywordCatalog.extractKeywords(
                "Senior Backend Engineer: Java, Spring Boot, PostgreSQL, Docker, Kubernetes, REST APIs");
        assertTrue(keys.contains("java"));
        assertTrue(keys.contains("spring"));
        assertTrue(keys.contains("postgresql"));
        assertTrue(keys.contains("docker"));
        assertTrue(keys.contains("kubernetes"));
        assertTrue(keys.contains("rest"));
    }
}
