package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterAuditRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterVersionRepositoryPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAiAudit;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterFeedback;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterGeneration;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterStatus;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterWorkspace;
import com.aijobhunter.coverletterintelligence.domain.model.GenerationStatus;
import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.TemplateType;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = CoverLetterRepositoryH2IntegrationTest.TestApp.class)
@Transactional
@TestPropertySource(
        properties = {
            "spring.application.name=cover-letter-intelligence-repo-h2",
            "spring.main.allow-bean-definition-overriding=true"
        })
class CoverLetterRepositoryH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:clrepo;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.coverletterintelligence.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.coverletterintelligence.infrastructure.persistence")
    @ComponentScan(
            basePackageClasses = {
                CoverLetterRepositoryAdapter.class,
                CoverLetterVersionRepositoryAdapter.class,
                CoverLetterAuditRepositoryAdapter.class
            },
            excludeFilters =
                    @ComponentScan.Filter(
                            type = org.springframework.context.annotation.FilterType.REGEX,
                            pattern = ".*H2IntegrationTest(\\$.*)?"))
    static class TestApp {
    }

    @Autowired
    CoverLetterRepositoryPort workspaces;

    @Autowired
    CoverLetterVersionRepositoryPort versions;

    @Autowired
    CoverLetterAuditRepositoryPort audits;

    @Test
    void persistFullGraph() {
        UUID tenant = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();

        CoverLetterWorkspace ws = workspaces.saveWorkspace(
                new CoverLetterWorkspace(null, tenant, owner, profileId, jobId, "SWE Cover Letter"));
        ws.activate();
        ws.linkCompany(UUID.randomUUID());
        ws = workspaces.saveWorkspace(ws);
        assertEquals(CoverLetterStatus.ACTIVE, ws.getStatus());

        CoverLetterTemplate template = workspaces.saveTemplate(new CoverLetterTemplate(
                null, tenant, owner, "Tech Default", TemplateType.TECH, "Dear {{company}},\n...", false));
        assertEquals(TemplateType.TECH, template.getTemplateType());

        CoverLetterGeneration gen = workspaces.saveGeneration(new CoverLetterGeneration(null, tenant, ws.getId()));
        gen.markRunning("cover.letter.generate", "1.0.0", template.getId());
        gen = workspaces.saveGeneration(gen);
        assertEquals(GenerationStatus.RUNNING, gen.getStatus());

        CoverLetterVersion v1 = versions.save(new CoverLetterVersion(
                null, tenant, ws.getId(), 1, "Dear Hiring Manager,\nI am excited...", Tone.PROFESSIONAL, Language.EN));
        v1.markAiGenerated(gen.getId(), 0.82);
        v1 = versions.save(v1);
        gen.markSucceeded(v1.getId(), "stub", "req-1", 120);
        workspaces.saveGeneration(gen);

        ws.setActiveVersion(v1.getId(), 1);
        workspaces.saveWorkspace(ws);

        CoverLetterFeedback fb =
                workspaces.saveFeedback(new CoverLetterFeedback(null, tenant, ws.getId(), v1.getId(), owner, 5));
        fb.update(5, "Great tone", true);
        workspaces.saveFeedback(fb);

        audits.save(new CoverLetterAiAudit(
                null,
                ws.getId(),
                tenant,
                "cover.letter.generate",
                "stub",
                "cover.letter.generate",
                "1.0.0",
                "req-1",
                120,
                "ok"));

        assertTrue(workspaces.findWorkspaceById(tenant, ws.getId()).isPresent());
        assertEquals(1, workspaces.listWorkspacesByOwner(tenant, owner).size());
        assertTrue(workspaces.findByProfileAndJob(tenant, owner, profileId, jobId).isPresent());
        assertEquals(1, versions.listByWorkspace(tenant, ws.getId()).size());
        assertEquals(1, workspaces.listFeedbackByWorkspace(tenant, ws.getId()).size());
        assertEquals(1, workspaces.listGenerationsByWorkspace(tenant, ws.getId()).size());
        assertEquals(1, audits.listByWorkspace(tenant, ws.getId()).size());
        assertFalse(workspaces.listTemplates(tenant, owner).isEmpty());

        ws.archive();
        workspaces.saveWorkspace(ws);
        assertTrue(workspaces.findWorkspaceById(tenant, ws.getId()).isEmpty());
    }
}
