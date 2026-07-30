package com.aijobhunter.candidateintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SkillTaxonomyCatalogTest {

    @Test
    void aliasesAndCategories() {
        assertEquals("javascript", SkillTaxonomyCatalog.normalizeToken("JS"));
        assertEquals("postgresql", SkillTaxonomyCatalog.normalizeToken("Postgres"));
        assertEquals("languages", SkillTaxonomyCatalog.categoryOf("java"));
        assertEquals("cloud_devops", SkillTaxonomyCatalog.categoryOf("kubernetes"));
    }
}
