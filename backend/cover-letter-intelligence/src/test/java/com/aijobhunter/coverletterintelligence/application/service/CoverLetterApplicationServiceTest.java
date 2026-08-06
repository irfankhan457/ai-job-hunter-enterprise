package com.aijobhunter.coverletterintelligence.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ApprovalRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.CreateWorkspaceRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ExportMetadataResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.FinalVersionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GenerateCoverLetterRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GeneratedCoverLetterResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizeCoverLetterRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.QualityScoreResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.UpdateWorkspaceRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.VersionComparisonResponse;
import com.aijobhunter.coverletterintelligence.application.mapper.CoverLetterMapper;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterGenerationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewEngine;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterAuditRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterIdempotencyPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterOptimizationRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterReviewRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterVersionRepositoryPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterIdempotencyRecord;
import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanyQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterOptimizationEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterReviewEnrichment;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAtsEvaluation;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterReview;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAiAudit;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterGeneration;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterOptimization;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterStatus;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterWorkspace;
import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.TemplateType;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

@ExtendWith(MockitoExtension.class)
class CoverLetterApplicationServiceTest {

    @Mock
    CoverLetterRepositoryPort repository;

    @Mock
    CoverLetterVersionRepositoryPort versionRepository;

    @Mock
    CoverLetterAuditRepositoryPort auditRepository;

    @Mock
    CoverLetterOptimizationRepositoryPort optimizationRepository;

    @Mock
    CoverLetterReviewRepositoryPort reviewRepository;

    @Mock
    CoverLetterIdempotencyPort idempotencyPort;

    @Mock
    CoverLetterAIPort coverLetterAIPort;

    @Mock
    PlatformTransactionManager transactionManager;

    @Mock
    ProfileQueryPort profileQueryPort;

    @Mock
    JobQueryPort jobQueryPort;

    @Mock
    CompanyQueryPort companyQueryPort;

    @Mock
    ApplicationQueryPort applicationQueryPort;

    @Mock
    DomainEventPublisher domainEventPublisher;

    CoverLetterApplicationService service;
    UserPrincipal principal;
    UUID tenantId;
    UUID userId;
    UUID profileId;
    UUID jobId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        userId = UUID.randomUUID();
        profileId = UUID.randomUUID();
        jobId = UUID.randomUUID();
        principal = new UserPrincipal(userId, tenantId, "c@example.com", "n/a", true, Set.of("MEMBER"));

        // TransactionTemplate executes callbacks immediately without a real TX manager
        lenient()
                .when(transactionManager.getTransaction(any(TransactionDefinition.class)))
                .thenAnswer(inv -> new SimpleTransactionStatus());
        lenient().doNothing().when(transactionManager).commit(any(TransactionStatus.class));
        lenient().doNothing().when(transactionManager).rollback(any(TransactionStatus.class));

        service = new CoverLetterApplicationService(
                repository,
                versionRepository,
                auditRepository,
                optimizationRepository,
                reviewRepository,
                idempotencyPort,
                new CoverLetterMapper(new ObjectMapper().findAndRegisterModules()),
                new CoverLetterGenerationEngine(),
                new CoverLetterOptimizationEngine(),
                new CoverLetterReviewEngine(),
                coverLetterAIPort,
                profileQueryPort,
                jobQueryPort,
                companyQueryPort,
                applicationQueryPort,
                domainEventPublisher,
                new ObjectMapper().findAndRegisterModules(),
                transactionManager);

        lenient().when(repository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(repository.saveGeneration(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(repository.saveFeedback(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(versionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(auditRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(optimizationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(reviewRepository.saveReview(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(reviewRepository.saveAtsEvaluation(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(versionRepository.listByWorkspace(eq(tenantId), any())).thenReturn(List.of());
        lenient().when(versionRepository.countByWorkspace(eq(tenantId), any())).thenReturn(0L);
        lenient().when(versionRepository.countAllVersionsForOwner(eq(tenantId), eq(userId))).thenReturn(0L);
        lenient().when(idempotencyPort.find(any(), any(), any(), any())).thenReturn(Optional.empty());
        lenient().when(idempotencyPort.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void createWorkspaceValidatesProfileAndJob() {
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 5, List.of("Java"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend Eng", "Acme", List.of("Java"))));

        var res = service.createWorkspace(
                principal,
                new CreateWorkspaceRequest(
                        profileId, jobId, null, null, "My Letter", Tone.CONFIDENT, Language.EN, "MEDIUM", null, null));

        assertEquals("My Letter", res.title());
        assertEquals(CoverLetterStatus.ACTIVE, res.status());
        assertEquals(profileId, res.profileId());
        assertEquals(jobId, res.jobId());
        verify(repository).saveWorkspace(any(CoverLetterWorkspace.class));
    }

    @Test
    void createFailsWhenProfileMissing() {
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.empty());
        assertThrows(
                ApiException.class,
                () -> service.createWorkspace(
                        principal,
                        new CreateWorkspaceRequest(
                                profileId, jobId, null, null, "Letter", null, null, null, null, null)));
    }

    @Test
    void archiveAndOwnerIsolation() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));

        service.archiveWorkspace(principal, wsId);
        assertEquals(CoverLetterStatus.ARCHIVED, ws.getStatus());
        assertTrue(ws.isDeleted());

        CoverLetterWorkspace other =
                new CoverLetterWorkspace(UUID.randomUUID(), tenantId, UUID.randomUUID(), profileId, jobId, "Other");
        when(repository.findWorkspaceById(tenantId, other.getId())).thenReturn(Optional.of(other));
        assertThrows(ApiException.class, () -> service.getWorkspace(principal, other.getId()));
    }

    @Test
    void updatePreferencesAndTemplate() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        UUID templateId = UUID.randomUUID();
        CoverLetterTemplate template = new CoverLetterTemplate(
                templateId, tenantId, userId, "Tech", TemplateType.TECH, "body", false);
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(repository.findTemplateById(tenantId, templateId)).thenReturn(Optional.of(template));

        var res = service.updateWorkspace(
                principal,
                wsId,
                new UpdateWorkspaceRequest(
                        "Renamed", null, null, Tone.FORMAL, Language.EN, "SHORT", null, templateId));

        assertEquals("Renamed", res.title());
        assertEquals(Tone.FORMAL, res.tone());
        assertEquals(templateId, res.templateId());
    }

    @Test
    void generatePersistsVersionGenerationAndAudit() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 6, List.of("Java", "Spring"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend Engineer", "Acme", List.of("Java"))));
        when(coverLetterAIPort.enrich(any())).thenReturn(new CoverLetterEnrichment(
                Optional.of("Dear Acme Hiring Team,"),
                Optional.of("I am excited about Backend Engineer."),
                Optional.empty(),
                Optional.of("Strong Java match."),
                Optional.empty(),
                Optional.empty(),
                Optional.of("Sincerely,\nAlex"),
                0.82,
                "stub",
                "cover.letter.generate",
                "1.0.0",
                "req-gen-1",
                40,
                "ai.cover.letter.enrich provider=stub"));

        GeneratedCoverLetterResponse res = service.generate(
                principal, wsId, new GenerateCoverLetterRequest(null, null, null, null, null), null);

        assertEquals(1, res.versionNumber());
        assertEquals("AI", res.source());
        assertEquals("AI_ENRICHED", res.mode());
        assertNotNull(res.generationId());
        assertTrue(res.body().contains("Dear Acme Hiring Team"));
        assertTrue(res.body().contains("Strong Java match"));
        assertEquals("cover.letter.generate", res.generation().promptName());
        assertEquals("1.0.0", res.generation().promptVersion());
        assertEquals("stub", res.generation().providerId());
        assertEquals("req-gen-1", res.generation().requestId());
        assertEquals(ws.getActiveVersionId(), res.versionId());

        verify(versionRepository).save(any(CoverLetterVersion.class));
        ArgumentCaptor<CoverLetterGeneration> genCap = ArgumentCaptor.forClass(CoverLetterGeneration.class);
        verify(repository, org.mockito.Mockito.atLeastOnce()).saveGeneration(genCap.capture());
        CoverLetterGeneration lastGen = genCap.getAllValues().get(genCap.getAllValues().size() - 1);
        assertEquals("cover.letter.generate", lastGen.getPromptName());
        assertEquals("1.0.0", lastGen.getPromptVersion());
        assertEquals("stub", lastGen.getProviderId());

        ArgumentCaptor<CoverLetterAiAudit> auditCap = ArgumentCaptor.forClass(CoverLetterAiAudit.class);
        verify(auditRepository).save(auditCap.capture());
        assertEquals("cover.letter.generate", auditCap.getValue().getPromptName());
        assertEquals("1.0.0", auditCap.getValue().getPromptVersion());
        assertEquals("req-gen-1", auditCap.getValue().getRequestId());
    }

    @Test
    void regenerateCreatesNewVersionWithParentLink() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        UUID parentId = UUID.randomUUID();
        CoverLetterVersion parent = new CoverLetterVersion(
                parentId, tenantId, wsId, 1, "Previous body", Tone.PROFESSIONAL, Language.EN);
        parent.markAiGenerated(UUID.randomUUID(), 0.7);
        ws.setActiveVersion(parentId, 1);

        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 4, List.of("Java"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"))));
        when(coverLetterAIPort.enrich(any()))
                .thenReturn(CoverLetterEnrichment.none("cover.letter.generate", "1.0.0", "ai.none"));

        GeneratedCoverLetterResponse res = service.regenerate(
                principal, wsId, new GenerateCoverLetterRequest(null, Tone.CONFIDENT, null, null, true), null);

        assertEquals(2, res.versionNumber());
        assertEquals(parentId, res.parentVersionId());
        assertEquals("AI", res.source());
        assertEquals("DETERMINISTIC_FALLBACK", res.mode());
        assertEquals("1.0.0", res.generation().promptVersion());
    }

    @Test
    void generateDoesNotMutateProfileJobCompanySnapshots() {
        UUID wsId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.linkCompany(companyId);
        ws.activate();

        ProfileSnapshot profile = new ProfileSnapshot(profileId, "Alex", "Engineer", 6, List.of("Java"));
        JobSnapshot job = new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"));
        CompanySnapshot company = new CompanySnapshot(companyId, "Acme Corp", "acme.com", "Software");

        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.of(profile));
        when(jobQueryPort.findJob(tenantId, jobId)).thenReturn(Optional.of(job));
        when(companyQueryPort.findCompany(principal, companyId)).thenReturn(Optional.of(company));
        when(coverLetterAIPort.enrich(any()))
                .thenReturn(CoverLetterEnrichment.none("cover.letter.generate", "1.0.0", "none"));

        service.generate(principal, wsId, null, null);

        // ACL ports are query-only; no write paths exist — verify only reads
        verify(profileQueryPort).findProfile(principal, profileId);
        verify(jobQueryPort).findJob(tenantId, jobId);
        verify(companyQueryPort).findCompany(principal, companyId);
        verify(profileQueryPort, never()).findMyProfile(any());
        assertEquals("Alex", profile.displayName());
        assertEquals("Backend", job.title());
        assertEquals("Acme Corp", company.name());
        assertNull(ws.getApplicationId());
    }

    @Test
    void listGeneratedReturnsOnlyAiVersions() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));

        CoverLetterVersion userV = new CoverLetterVersion(
                UUID.randomUUID(), tenantId, wsId, 1, "User edit", Tone.PROFESSIONAL, Language.EN);
        CoverLetterVersion aiV = new CoverLetterVersion(
                UUID.randomUUID(), tenantId, wsId, 2, "AI body", Tone.PROFESSIONAL, Language.EN);
        aiV.markAiGenerated(UUID.randomUUID(), 0.8);
        when(versionRepository.listByWorkspace(tenantId, wsId)).thenReturn(List.of(userV, aiV));
        when(repository.findGenerationById(eq(tenantId), any())).thenReturn(Optional.empty());

        List<GeneratedCoverLetterResponse> list = service.listGenerated(principal, wsId);
        assertEquals(1, list.size());
        assertEquals(2, list.get(0).versionNumber());
        assertEquals("AI", list.get(0).source());
    }

    @Test
    void optimizePersistsHistoryScoresAndAudit() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        UUID versionId = UUID.randomUUID();
        CoverLetterVersion version = new CoverLetterVersion(
                versionId,
                tenantId,
                wsId,
                1,
                "Dear Hiring Manager,\n\nI am interested in Backend Engineer.\n\nSincerely,\nAlex",
                Tone.PROFESSIONAL,
                Language.EN);
        version.markAiGenerated(UUID.randomUUID(), 0.7);
        ws.setActiveVersion(versionId, 1);

        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(versionRepository.findById(tenantId, versionId)).thenReturn(Optional.of(version));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 6, List.of("Java", "Spring"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend Engineer", "Acme", List.of("Java", "Spring"))));
        when(coverLetterAIPort.optimize(any())).thenReturn(new CoverLetterOptimizationEnrichment(
                Optional.of(
                        "Dear Acme Hiring Team,\n\nI am writing about Backend Engineer with Java and Spring.\n\nSincerely,\nAlex"),
                0.8,
                "stub",
                "cover.letter.optimize",
                "1.0.0",
                "req-opt-1",
                33,
                "ai.cover.letter.optimize provider=stub"));

        OptimizationResponse res = service.optimize(
                principal, wsId, new OptimizeCoverLetterRequest(null, null, null, true, false), null);

        assertNotNull(res.optimizationId());
        assertEquals("cover.letter.optimize", res.promptName());
        assertEquals("1.0.0", res.promptVersion());
        assertEquals("stub", res.providerId());
        assertEquals("req-opt-1", res.requestId());
        assertTrue(res.quality().overallQuality() >= 0);
        assertFalse(res.suggestions().isEmpty());
        assertEquals("AI_OPTIMIZED", res.mode());
        assertNotNull(res.resultVersionId());

        verify(optimizationRepository).save(any(CoverLetterOptimization.class));
        ArgumentCaptor<CoverLetterAiAudit> auditCap = ArgumentCaptor.forClass(CoverLetterAiAudit.class);
        verify(auditRepository).save(auditCap.capture());
        assertEquals("cover.letter.optimize", auditCap.getValue().getPromptName());
        assertEquals("1.0.0", auditCap.getValue().getPromptVersion());
    }

    @Test
    void getQualityIsDeterministicAndDoesNotMutateSnapshots() {
        UUID wsId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.linkCompany(companyId);
        UUID versionId = UUID.randomUUID();
        CoverLetterVersion version = new CoverLetterVersion(
                versionId,
                tenantId,
                wsId,
                1,
                "Dear Acme Corp,\n\nI use Java for Backend Engineer at Acme Corp.\n\nSincerely,\nAlex",
                Tone.PROFESSIONAL,
                Language.EN);
        ws.setActiveVersion(versionId, 1);

        ProfileSnapshot profile = new ProfileSnapshot(profileId, "Alex", "Engineer", 5, List.of("Java"));
        JobSnapshot job = new JobSnapshot(jobId, "Backend Engineer", "Acme", List.of("Java"));
        CompanySnapshot company = new CompanySnapshot(companyId, "Acme Corp", "acme.com", "Software");

        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(versionRepository.findById(tenantId, versionId)).thenReturn(Optional.of(version));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.of(profile));
        when(jobQueryPort.findJob(tenantId, jobId)).thenReturn(Optional.of(job));
        when(companyQueryPort.findCompany(principal, companyId)).thenReturn(Optional.of(company));

        QualityScoreResponse q1 = service.getQuality(principal, wsId);
        QualityScoreResponse q2 = service.getQuality(principal, wsId);

        assertEquals(q1.overallQuality(), q2.overallQuality());
        assertEquals("Alex", profile.displayName());
        assertEquals("Backend Engineer", job.title());
        assertEquals("Acme Corp", company.name());
        verify(coverLetterAIPort, never()).optimize(any());
        verify(coverLetterAIPort, never()).enrich(any());
    }

    @Test
    void comparisonUsesLatestTwoVersions() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        CoverLetterVersion v1 = new CoverLetterVersion(
                UUID.randomUUID(), tenantId, wsId, 1, "Dear Hiring Manager,\n\nHello.\n\nSincerely,\nA", Tone.PROFESSIONAL, Language.EN);
        CoverLetterVersion v2 = new CoverLetterVersion(
                UUID.randomUUID(),
                tenantId,
                wsId,
                2,
                "Dear Acme,\n\nI apply for Backend with Java.\n\nSincerely,\nAlex",
                Tone.PROFESSIONAL,
                Language.EN);
        v2.markAiGenerated(UUID.randomUUID(), 0.8);

        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(versionRepository.listByWorkspace(tenantId, wsId)).thenReturn(List.of(v1, v2));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 4, List.of("Java"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"))));

        VersionComparisonResponse cmp = service.getComparison(principal, wsId);
        assertEquals(v1.getId(), cmp.baseVersionId());
        assertEquals(v2.getId(), cmp.targetVersionId());
        assertEquals("MANUAL", cmp.baseSource());
        assertEquals("AI", cmp.targetSource());
    }

    @Test
    void reviewPersistsHistoryAndAtsWithoutMutatingSnapshots() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        UUID versionId = UUID.randomUUID();
        CoverLetterVersion version = new CoverLetterVersion(
                versionId,
                tenantId,
                wsId,
                1,
                "Dear Hiring Manager,\n\nI apply for Backend Engineer with Java.\n\nSincerely,\nAlex",
                Tone.PROFESSIONAL,
                Language.EN);
        ws.setActiveVersion(versionId, 1);

        ProfileSnapshot profile = new ProfileSnapshot(profileId, "Alex", "Engineer", 5, List.of("Java"));
        JobSnapshot job = new JobSnapshot(jobId, "Backend Engineer", "Acme", List.of("Java", "Spring"));

        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(versionRepository.findById(tenantId, versionId)).thenReturn(Optional.of(version));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.of(profile));
        when(jobQueryPort.findJob(tenantId, jobId)).thenReturn(Optional.of(job));
        when(coverLetterAIPort.review(any())).thenReturn(new CoverLetterReviewEnrichment(
                Optional.of("Deterministic ATS shows keyword gaps for Spring."),
                0.8,
                "stub",
                "cover.letter.review",
                "1.0.0",
                "req-rev-1",
                22,
                "ai.cover.letter.review provider=stub"));

        ReviewResponse res = service.review(
                principal,
                wsId,
                new ReviewRequest(null, "COMPREHENSIVE", "COMMENT", 4, "Looks good", true),
                null);

        assertNotNull(res.reviewId());
        assertEquals("cover.letter.review", res.promptName());
        assertEquals("1.0.0", res.promptVersion());
        assertEquals("AI_REVIEWED", res.mode());
        assertTrue(res.aiExplanation().contains("keyword"));
        assertEquals(CoverLetterStatus.UNDER_REVIEW, ws.getStatus());
        assertEquals("Alex", profile.displayName());
        assertEquals("Backend Engineer", job.title());
        verify(reviewRepository).saveReview(any(CoverLetterReview.class));
        verify(reviewRepository).saveAtsEvaluation(any(CoverLetterAtsEvaluation.class));
    }

    @Test
    void approveFinalizesVersionAndBlocksFurtherMutation() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        UUID versionId = UUID.randomUUID();
        CoverLetterVersion version = new CoverLetterVersion(
                versionId, tenantId, wsId, 1, "Final body", Tone.PROFESSIONAL, Language.EN);
        ws.setActiveVersion(versionId, 1);
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(versionRepository.findById(tenantId, versionId)).thenReturn(Optional.of(version));

        FinalVersionResponse fin =
                service.approve(principal, wsId, new ApprovalRequest(versionId, "Ready", 5, "Ship it"), null);

        assertEquals(versionId, fin.finalVersionId());
        assertEquals(CoverLetterStatus.APPROVED, fin.status());
        assertEquals(userId, fin.approvedBy());
        assertEquals(versionId, ws.getFinalVersionId());
        assertThrows(
                ApiException.class,
                () -> ws.setActiveVersion(UUID.randomUUID(), 2));
    }

    @Test
    void rejectWorkflowAndExportMetadata() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Acme Letter");
        UUID versionId = UUID.randomUUID();
        CoverLetterVersion version = new CoverLetterVersion(
                versionId, tenantId, wsId, 1, "Body for export", Tone.PROFESSIONAL, Language.EN);
        ws.setActiveVersion(versionId, 1);
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(versionRepository.findById(tenantId, versionId)).thenReturn(Optional.of(version));

        ReviewResponse rejected =
                service.reject(principal, wsId, new ApprovalRequest(versionId, "Needs work", 2, "Rewrite"));
        assertEquals("REJECT", rejected.decision());
        assertEquals(CoverLetterStatus.REJECTED, ws.getStatus());

        // reset for export path on active version
        CoverLetterWorkspace ws2 =
                new CoverLetterWorkspace(UUID.randomUUID(), tenantId, userId, profileId, jobId, "Export Letter");
        UUID v2 = UUID.randomUUID();
        CoverLetterVersion ver2 =
                new CoverLetterVersion(v2, tenantId, ws2.getId(), 1, "Export body", Tone.PROFESSIONAL, Language.EN);
        ws2.setActiveVersion(v2, 1);
        when(repository.findWorkspaceById(tenantId, ws2.getId())).thenReturn(Optional.of(ws2));
        when(versionRepository.findById(tenantId, v2)).thenReturn(Optional.of(ver2));

        ExportMetadataResponse meta = service.getExportMetadata(principal, ws2.getId());
        assertTrue(meta.pdfFilename().endsWith(".pdf"));
        assertTrue(meta.docxFilename().endsWith(".docx"));
        assertNotNull(meta.exportChecksum());
        assertEquals(1, meta.versionNumber());
    }

    @Test
    void generateUsesIdempotencyKeyAndSkipsDuplicateWork() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 6, List.of("Java"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"))));
        when(coverLetterAIPort.enrich(any()))
                .thenReturn(CoverLetterEnrichment.none("cover.letter.generate", "1.0.0", "none"));

        GeneratedCoverLetterResponse first = service.generate(
                principal, wsId, new GenerateCoverLetterRequest(null, null, null, null, null), "key-1");
        assertNotNull(first.versionId());
        verify(idempotencyPort).save(any(CoverLetterIdempotencyRecord.class));

        String cachedJson = new ObjectMapper()
                .findAndRegisterModules()
                .valueToTree(first)
                .toString();
        // re-serialize properly
        try {
            cachedJson = new ObjectMapper().findAndRegisterModules().writeValueAsString(first);
        } catch (Exception ignored) {
        }
        when(idempotencyPort.find(tenantId, userId, "generate", "key-1"))
                .thenReturn(Optional.of(new CoverLetterIdempotencyRecord(
                        UUID.randomUUID(), tenantId, userId, "generate", "key-1", wsId, cachedJson, 201)));

        GeneratedCoverLetterResponse second = service.generate(
                principal, wsId, new GenerateCoverLetterRequest(null, null, null, null, null), "key-1");
        assertEquals(first.versionId(), second.versionId());
    }

    @Test
    void generateCallsAiOutsideWritePersistencePath() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 4, List.of("Java"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"))));

        AtomicBoolean aiCalled = new AtomicBoolean(false);
        when(coverLetterAIPort.enrich(any())).thenAnswer(inv -> {
            aiCalled.set(true);
            return CoverLetterEnrichment.none("cover.letter.generate", "1.0.0", "ai.none");
        });

        service.generate(principal, wsId, null, null);
        assertTrue(aiCalled.get());
        verify(versionRepository).save(any(CoverLetterVersion.class));
    }

    @Test
    void dashboardUsesAggregateVersionCount() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        when(repository.listWorkspacesByOwner(tenantId, userId)).thenReturn(List.of(ws));
        when(versionRepository.countAllVersionsForOwner(tenantId, userId)).thenReturn(7L);
        when(repository.listTemplates(tenantId, userId)).thenReturn(List.of());
        when(profileQueryPort.findMyProfile(principal))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 1, List.of())));

        var dash = service.dashboard(principal);
        assertEquals(7L, dash.totalVersions());
        verify(versionRepository).countAllVersionsForOwner(tenantId, userId);
        verify(versionRepository, never()).listByWorkspace(eq(tenantId), eq(wsId));
    }

    @Test
    void versionConflictMapsTo409() {
        UUID wsId = UUID.randomUUID();
        CoverLetterWorkspace ws =
                new CoverLetterWorkspace(wsId, tenantId, userId, profileId, jobId, "Letter");
        ws.activate();
        when(repository.findWorkspaceById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 3, List.of("Java"))));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"))));
        when(coverLetterAIPort.enrich(any()))
                .thenReturn(CoverLetterEnrichment.none("cover.letter.generate", "1.0.0", "none"));
        when(versionRepository.save(any())).thenThrow(ApiException.conflict("Version conflict: concurrent"));

        ApiException ex = assertThrows(
                ApiException.class, () -> service.generate(principal, wsId, null, null));
        assertEquals(409, ex.getStatus().value());
    }
}
