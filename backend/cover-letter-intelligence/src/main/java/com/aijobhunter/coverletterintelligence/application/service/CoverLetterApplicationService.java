package com.aijobhunter.coverletterintelligence.application.service;

import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.common.web.PageResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ATSReviewResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ApprovalRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.CreateWorkspaceRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.DashboardResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ExportMetadataResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.FinalVersionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GenerateCoverLetterRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GeneratedCoverLetterResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationHistoryResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizeCoverLetterRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.QualityScoreResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.TemplateResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.UpdateWorkspaceRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.VersionComparisonResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.VersionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.WorkspaceResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.WorkspaceSummaryResponse;
import com.aijobhunter.coverletterintelligence.application.mapper.CoverLetterMapper;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterDraft;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterGenerationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewResult;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterAuditRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterIdempotencyPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterOptimizationRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterReviewRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterVersionRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.support.CoverLetterPageSupport;
import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanyQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterOptimizationEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterReviewEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAiAudit;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAtsEvaluation;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterFeedback;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterGeneration;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterIdempotencyRecord;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterOptimization;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterReview;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterStatus;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterWorkspace;
import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.ReviewDecision;
import com.aijobhunter.coverletterintelligence.domain.model.ReviewType;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Application service for cover letter workspaces, generation, optimization, and review.
 * AI provider calls run outside DB transactions; persistence uses short write transactions.
 */
@Service
public class CoverLetterApplicationService {

    private final CoverLetterRepositoryPort repository;
    private final CoverLetterVersionRepositoryPort versionRepository;
    private final CoverLetterAuditRepositoryPort auditRepository;
    private final CoverLetterOptimizationRepositoryPort optimizationRepository;
    private final CoverLetterReviewRepositoryPort reviewRepository;
    private final CoverLetterIdempotencyPort idempotencyPort;
    private final CoverLetterMapper mapper;
    private final CoverLetterGenerationEngine generationEngine;
    private final CoverLetterOptimizationEngine optimizationEngine;
    private final CoverLetterReviewEngine reviewEngine;
    private final CoverLetterAIPort coverLetterAIPort;
    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final CompanyQueryPort companyQueryPort;
    private final ApplicationQueryPort applicationQueryPort;
    private final DomainEventPublisher domainEventPublisher;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate readTx;
    private final TransactionTemplate writeTx;

    public CoverLetterApplicationService(
            CoverLetterRepositoryPort repository,
            CoverLetterVersionRepositoryPort versionRepository,
            CoverLetterAuditRepositoryPort auditRepository,
            CoverLetterOptimizationRepositoryPort optimizationRepository,
            CoverLetterReviewRepositoryPort reviewRepository,
            CoverLetterIdempotencyPort idempotencyPort,
            CoverLetterMapper mapper,
            CoverLetterGenerationEngine generationEngine,
            CoverLetterOptimizationEngine optimizationEngine,
            CoverLetterReviewEngine reviewEngine,
            CoverLetterAIPort coverLetterAIPort,
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            CompanyQueryPort companyQueryPort,
            ApplicationQueryPort applicationQueryPort,
            DomainEventPublisher domainEventPublisher,
            ObjectMapper objectMapper,
            PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.versionRepository = versionRepository;
        this.auditRepository = auditRepository;
        this.optimizationRepository = optimizationRepository;
        this.reviewRepository = reviewRepository;
        this.idempotencyPort = idempotencyPort;
        this.mapper = mapper;
        this.generationEngine = generationEngine;
        this.optimizationEngine = optimizationEngine;
        this.reviewEngine = reviewEngine;
        this.coverLetterAIPort = coverLetterAIPort;
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.companyQueryPort = companyQueryPort;
        this.applicationQueryPort = applicationQueryPort;
        this.domainEventPublisher = domainEventPublisher;
        this.objectMapper = objectMapper;
        this.readTx = new TransactionTemplate(transactionManager);
        this.readTx.setReadOnly(true);
        this.writeTx = new TransactionTemplate(transactionManager);
    }

    @Transactional
    public WorkspaceResponse createWorkspace(UserPrincipal principal, CreateWorkspaceRequest request) {
        profileQueryPort
                .findProfile(principal, request.profileId())
                .orElseThrow(() -> ApiException.notFound("Profile not found: " + request.profileId()));
        jobQueryPort
                .findJob(principal.getTenantId(), request.jobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + request.jobId()));

        if (request.companyId() != null) {
            companyQueryPort
                    .findCompany(principal, request.companyId())
                    .orElseThrow(() -> ApiException.notFound("Company not found: " + request.companyId()));
        }
        if (request.applicationId() != null) {
            ApplicationSnapshot app = applicationQueryPort
                    .findApplication(principal, request.applicationId())
                    .orElseThrow(() -> ApiException.notFound("Application not found: " + request.applicationId()));
            if (!request.profileId().equals(app.profileId()) || !request.jobId().equals(app.jobId())) {
                throw ApiException.badRequest("Application does not match profileId/jobId");
            }
        }

        CoverLetterWorkspace workspace = new CoverLetterWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                request.profileId(),
                request.jobId(),
                request.title());
        if (request.companyId() != null) {
            workspace.linkCompany(request.companyId());
        }
        if (request.applicationId() != null) {
            workspace.linkApplication(request.applicationId());
        }

        Tone tone = request.tone() != null ? request.tone() : Tone.PROFESSIONAL;
        Language language = request.language() != null ? request.language() : Language.EN;
        String prefs = request.structurePrefsJson();
        if (request.templateId() != null) {
            requireTemplate(principal, request.templateId());
            prefs = mapper.mergeTemplateId(prefs, request.templateId());
        }
        workspace.updatePreferences(tone, language, request.targetLength(), prefs);
        workspace.activate();
        workspace = repository.saveWorkspace(workspace);
        publishDomainEvents(workspace);
        return toResponse(principal, workspace);
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspace(UserPrincipal principal, UUID workspaceId) {
        return toResponse(principal, requireOwned(principal, workspaceId));
    }

    @Transactional(readOnly = true)
    public List<WorkspaceSummaryResponse> listWorkspaces(UserPrincipal principal) {
        return repository.listWorkspacesByOwner(principal.getTenantId(), principal.getUserId()).stream()
                .map(mapper::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<WorkspaceSummaryResponse> listWorkspacesPaged(
            UserPrincipal principal, Integer page, Integer size, String sort) {
        Pageable pageable = CoverLetterPageSupport.pageable(page, size, sort == null ? "updatedAt,desc" : sort);
        Page<CoverLetterWorkspace> result =
                repository.pageWorkspacesByOwner(principal.getTenantId(), principal.getUserId(), pageable);
        return PageResponse.from(result.map(mapper::toSummary));
    }

    @Transactional
    public WorkspaceResponse updateWorkspace(
            UserPrincipal principal, UUID workspaceId, UpdateWorkspaceRequest request) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        if (request.title() != null) {
            workspace.rename(request.title());
        }
        if (request.companyId() != null) {
            companyQueryPort
                    .findCompany(principal, request.companyId())
                    .orElseThrow(() -> ApiException.notFound("Company not found: " + request.companyId()));
            workspace.linkCompany(request.companyId());
        }
        if (request.applicationId() != null) {
            ApplicationSnapshot app = applicationQueryPort
                    .findApplication(principal, request.applicationId())
                    .orElseThrow(() -> ApiException.notFound("Application not found: " + request.applicationId()));
            if (!workspace.getProfileId().equals(app.profileId())
                    || !workspace.getJobId().equals(app.jobId())) {
                throw ApiException.badRequest("Application does not match workspace profile/job");
            }
            workspace.linkApplication(request.applicationId());
        }

        String prefs = request.structurePrefsJson() != null
                ? request.structurePrefsJson()
                : workspace.getStructurePrefsJson();
        if (request.templateId() != null) {
            requireTemplate(principal, request.templateId());
            prefs = mapper.mergeTemplateId(prefs, request.templateId());
        }
        if (request.tone() != null
                || request.language() != null
                || request.targetLength() != null
                || request.structurePrefsJson() != null
                || request.templateId() != null) {
            workspace.updatePreferences(request.tone(), request.language(), request.targetLength(), prefs);
        }

        workspace = repository.saveWorkspace(workspace);
        publishDomainEvents(workspace);
        return toResponse(principal, workspace);
    }

    @Transactional
    public void archiveWorkspace(UserPrincipal principal, UUID workspaceId) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        workspace.archive();
        repository.saveWorkspace(workspace);
        publishDomainEvents(workspace);
    }

    @Transactional(readOnly = true)
    public List<VersionResponse> listVersions(UserPrincipal principal, UUID workspaceId) {
        requireOwned(principal, workspaceId);
        return versionRepository.listByWorkspace(principal.getTenantId(), workspaceId).stream()
                .map(mapper::toVersionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<VersionResponse> listVersionsPaged(
            UserPrincipal principal, UUID workspaceId, Integer page, Integer size, String sort) {
        requireOwned(principal, workspaceId);
        Pageable pageable =
                CoverLetterPageSupport.pageable(page, size, sort == null ? "versionNumber,desc" : sort);
        return PageResponse.from(versionRepository
                .pageByWorkspace(principal.getTenantId(), workspaceId, pageable)
                .map(mapper::toVersionResponse));
    }

    @Transactional(readOnly = true)
    public VersionResponse getVersion(UserPrincipal principal, UUID workspaceId, UUID versionId) {
        requireOwned(principal, workspaceId);
        CoverLetterVersion version = versionRepository
                .findById(principal.getTenantId(), versionId)
                .orElseThrow(() -> ApiException.notFound("Version not found: " + versionId));
        if (!workspaceId.equals(version.getWorkspaceId())) {
            throw ApiException.notFound("Version not found: " + versionId);
        }
        return mapper.toVersionResponse(version);
    }

    @Transactional(readOnly = true)
    public List<TemplateResponse> listTemplates(UserPrincipal principal) {
        return repository.listTemplates(principal.getTenantId(), principal.getUserId()).stream()
                .map(mapper::toTemplateResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(UserPrincipal principal) {
        List<CoverLetterWorkspace> workspaces =
                repository.listWorkspacesByOwner(principal.getTenantId(), principal.getUserId());
        int active = (int) workspaces.stream()
                .filter(w -> w.getStatus() == CoverLetterStatus.ACTIVE
                        || w.getStatus() == CoverLetterStatus.GENERATED
                        || w.getStatus() == CoverLetterStatus.OPTIMIZED
                        || w.getStatus() == CoverLetterStatus.UNDER_REVIEW
                        || w.getStatus() == CoverLetterStatus.APPROVED)
                .count();
        int draft = (int) workspaces.stream().filter(w -> w.getStatus() == CoverLetterStatus.DRAFT).count();
        int archived = (int) workspaces.stream()
                .filter(w -> w.getStatus() == CoverLetterStatus.ARCHIVED
                        || w.getStatus() == CoverLetterStatus.REJECTED)
                .count();

        long totalVersions =
                versionRepository.countAllVersionsForOwner(principal.getTenantId(), principal.getUserId());

        int templateCount = repository.listTemplates(principal.getTenantId(), principal.getUserId()).size();
        String profileName = profileQueryPort.findMyProfile(principal).map(ProfileSnapshot::displayName).orElse(null);
        long jobsReferenced = workspaces.stream().map(CoverLetterWorkspace::getJobId).distinct().count();

        List<WorkspaceSummaryResponse> recent = workspaces.stream()
                .sorted(Comparator.comparing(
                        CoverLetterWorkspace::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(mapper::toSummary)
                .toList();

        return new DashboardResponse(
                workspaces.size(),
                active,
                draft,
                archived,
                totalVersions,
                templateCount,
                profileName,
                jobsReferenced,
                recent);
    }

    /**
     * Generate cover letter. AI enrichment runs outside the DB transaction.
     */
    public GeneratedCoverLetterResponse generate(
            UserPrincipal principal,
            UUID workspaceId,
            GenerateCoverLetterRequest request,
            String idempotencyKey) {
        return withIdempotency(
                principal,
                "generate",
                workspaceId,
                idempotencyKey,
                201,
                GeneratedCoverLetterResponse.class,
                () -> runGeneration(principal, workspaceId, request, false));
    }

    public GeneratedCoverLetterResponse regenerate(
            UserPrincipal principal,
            UUID workspaceId,
            GenerateCoverLetterRequest request,
            String idempotencyKey) {
        return withIdempotency(
                principal,
                "regenerate",
                workspaceId,
                idempotencyKey,
                201,
                GeneratedCoverLetterResponse.class,
                () -> runGeneration(principal, workspaceId, request, true));
    }

    @Transactional(readOnly = true)
    public List<GeneratedCoverLetterResponse> listGenerated(UserPrincipal principal, UUID workspaceId) {
        requireOwned(principal, workspaceId);
        return versionRepository.listByWorkspace(principal.getTenantId(), workspaceId).stream()
                .filter(v -> "AI".equalsIgnoreCase(v.getSource()))
                .sorted(Comparator.comparingInt(CoverLetterVersion::getVersionNumber).reversed())
                .map(v -> toGeneratedResponse(principal, v))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<GeneratedCoverLetterResponse> listGeneratedPaged(
            UserPrincipal principal, UUID workspaceId, Integer page, Integer size, String sort) {
        requireOwned(principal, workspaceId);
        Pageable pageable =
                CoverLetterPageSupport.pageable(page, size, sort == null ? "versionNumber,desc" : sort);
        return PageResponse.from(versionRepository
                .pageGeneratedByWorkspace(principal.getTenantId(), workspaceId, pageable)
                .map(v -> toGeneratedResponse(principal, v)));
    }

    @Transactional(readOnly = true)
    public GeneratedCoverLetterResponse getGenerated(
            UserPrincipal principal, UUID workspaceId, UUID versionId) {
        requireOwned(principal, workspaceId);
        CoverLetterVersion version = versionRepository
                .findById(principal.getTenantId(), versionId)
                .orElseThrow(() -> ApiException.notFound("Generated version not found: " + versionId));
        if (!workspaceId.equals(version.getWorkspaceId())) {
            throw ApiException.notFound("Generated version not found: " + versionId);
        }
        if (!"AI".equalsIgnoreCase(version.getSource())) {
            throw ApiException.notFound("Generated version not found: " + versionId);
        }
        return toGeneratedResponse(principal, version);
    }

    public OptimizationResponse optimize(
            UserPrincipal principal,
            UUID workspaceId,
            OptimizeCoverLetterRequest request,
            String idempotencyKey) {
        return withIdempotency(
                principal,
                "optimize",
                workspaceId,
                idempotencyKey,
                200,
                OptimizationResponse.class,
                () -> doOptimize(principal, workspaceId, request));
    }

    private OptimizationResponse doOptimize(
            UserPrincipal principal, UUID workspaceId, OptimizeCoverLetterRequest request) {
        OptimizeCoverLetterRequest req = request == null
                ? new OptimizeCoverLetterRequest(null, null, null, true, false)
                : request;

        // Explicit full regenerate only when requested
        if (Boolean.TRUE.equals(req.forceFullRegenerate())) {
            GeneratedCoverLetterResponse generated = regenerate(
                    principal,
                    workspaceId,
                    new GenerateCoverLetterRequest(null, null, null, req.focusNotes(), true),
                    null);
            QualityScoreResponse quality = getQuality(principal, workspaceId);
            return new OptimizationResponse(
                    null,
                    workspaceId,
                    generated.versionId(),
                    generated.versionId(),
                    null,
                    quality,
                    List.of(),
                    null,
                    generated.mode(),
                    generated.generation() == null ? null : generated.generation().promptName(),
                    generated.generation() == null ? null : generated.generation().promptVersion(),
                    generated.generation() == null ? null : generated.generation().providerId(),
                    generated.generation() == null ? null : generated.generation().requestId(),
                    generated.generation() == null ? null : generated.generation().tokensUsed(),
                    generated.generation() == null ? null : generated.generation().confidence(),
                    generated.generatedAt());
        }

        return runOptimize(principal, workspaceId, req);
    }

    private OptimizationResponse runOptimize(
            UserPrincipal principal, UUID workspaceId, OptimizeCoverLetterRequest req) {
        OptimizePrep prep = readTx.execute(status -> prepareOptimize(principal, workspaceId, req));
        if (prep == null) {
            throw ApiException.badRequest("Failed to prepare optimization");
        }

        CoverLetterOptimizationEnrichment enrichment =
                CoverLetterOptimizationEnrichment.none("cover.letter.optimize", "1.0.0", "ai.optimize.skipped");
        CoverLetterOptimizationResult finalResult = prep.deterministic();
        if (prep.applyWording()) {
            // AI outside DB transaction
            enrichment = coverLetterAIPort.optimize(prep.contextJson());
            finalResult = applyOptimizeEnrichment(prep, enrichment);
        }

        CoverLetterOptimizationResult resultToPersist = finalResult;
        CoverLetterOptimizationEnrichment enrichmentToPersist = enrichment;
        return writeTx.execute(
                status -> persistOptimize(principal, workspaceId, prep, resultToPersist, enrichmentToPersist));
    }

    private OptimizePrep prepareOptimize(
            UserPrincipal principal, UUID workspaceId, OptimizeCoverLetterRequest req) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        final UUID workspaceIdResolved = workspace.getId();
        CoverLetterVersion source = resolveVersion(principal, workspace, req.versionId());
        CoverLetterVersion compare = null;
        if (req.compareVersionId() != null) {
            compare = requireVersionInWorkspace(principal, workspaceIdResolved, req.compareVersionId());
        } else {
            compare = versionRepository.listByWorkspace(principal.getTenantId(), workspaceIdResolved).stream()
                    .filter(v -> !v.getId().equals(source.getId()))
                    .max(Comparator.comparingInt(CoverLetterVersion::getVersionNumber))
                    .orElse(null);
        }
        ProfileSnapshot profile = profileQueryPort
                .findProfile(principal, workspace.getProfileId())
                .orElseThrow(() -> ApiException.notFound("Profile not found: " + workspace.getProfileId()));
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));
        CompanySnapshot company = workspace.getCompanyId() == null
                ? null
                : companyQueryPort.findCompany(principal, workspace.getCompanyId()).orElse(null);

        String baseSource = compare == null ? null : labelSource(compare.getSource());
        String targetSource = labelSource(source.getSource());
        CoverLetterOptimizationResult deterministic = optimizationEngine.analyze(
                source.getBody(),
                profile,
                job,
                company,
                compare == null ? null : compare.getBody(),
                baseSource,
                targetSource,
                compare == null ? null : "previous",
                "current");
        boolean applyWording = req.applyWording() == null || Boolean.TRUE.equals(req.applyWording());
        String contextJson = serializeOptimizationContext(deterministic, source.getBody(), req.focusNotes());
        return new OptimizePrep(
                workspaceIdResolved,
                source.getId(),
                compare == null ? null : compare.getId(),
                compare == null ? null : compare.getBody(),
                baseSource,
                source.getBody(),
                workspace.getTone(),
                workspace.getLanguage(),
                profile,
                job,
                company,
                deterministic,
                applyWording,
                contextJson);
    }

    private CoverLetterOptimizationResult applyOptimizeEnrichment(
            OptimizePrep prep, CoverLetterOptimizationEnrichment enrichment) {
        CoverLetterOptimizationResult deterministic = prep.deterministic();
        if (enrichment.providerId() != null
                && !"none".equals(enrichment.providerId())
                && enrichment.optimizedBody().isPresent()) {
            String optimizedBody = enrichment.optimizedBody().get();
            CoverLetterOptimizationResult finalResult = deterministic.withAiWording(
                    optimizedBody,
                    optimizedBody,
                    enrichment.providerId(),
                    enrichment.promptName(),
                    enrichment.promptVersion(),
                    enrichment.requestId(),
                    enrichment.tokensUsed(),
                    enrichment.confidence());
            var rescored = optimizationEngine.score(optimizedBody, prep.profile(), prep.job(), prep.company());
            var comparison = prep.compareBody() == null
                    ? finalResult.comparison()
                    : optimizationEngine.compareVersions(
                            prep.compareBody(),
                            optimizedBody,
                            optimizationEngine.score(
                                    prep.compareBody(), prep.profile(), prep.job(), prep.company()),
                            rescored,
                            prep.baseSource(),
                            "AI",
                            "previous",
                            "optimized");
            return finalResult.withRescored(rescored, comparison);
        }
        return deterministic.withFailedAi(
                enrichment.providerId(),
                enrichment.promptName(),
                enrichment.promptVersion(),
                enrichment.auditDetail());
    }

    private OptimizationResponse persistOptimize(
            UserPrincipal principal,
            UUID workspaceId,
            OptimizePrep prep,
            CoverLetterOptimizationResult finalResult,
            CoverLetterOptimizationEnrichment enrichment) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        CoverLetterVersion source = requireVersionInWorkspace(principal, prep.workspaceId(), prep.sourceVersionId());
        UUID resultVersionId = null;
        if (prep.applyWording()
                && finalResult.optimizedBody() != null
                && !finalResult.optimizedBody().equals(source.getBody())
                && "AI_OPTIMIZED".equals(finalResult.mode())) {
            int versionNumber = workspace.nextVersionNumber();
            CoverLetterVersion optimizedVersion = new CoverLetterVersion(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    prep.workspaceId(),
                    versionNumber,
                    finalResult.optimizedBody(),
                    prep.tone(),
                    prep.language());
            optimizedVersion.setBodyMarkdown(finalResult.optimizedBodyMarkdown());
            optimizedVersion.markAiGenerated(null, finalResult.scores().overallQuality() / 100.0);
            optimizedVersion.linkParent(source.getId());
            optimizedVersion = versionRepository.save(optimizedVersion);
            publishDomainEvents(optimizedVersion);
            resultVersionId = optimizedVersion.getId();
            workspace.setActiveVersion(optimizedVersion.getId(), optimizedVersion.getVersionNumber());
            workspace.markOptimized();
            workspace = repository.saveWorkspace(workspace);
            publishDomainEvents(workspace);
        } else {
            workspace.markOptimized();
            workspace = repository.saveWorkspace(workspace);
            publishDomainEvents(workspace);
        }

        CoverLetterOptimization record = new CoverLetterOptimization(
                UUID.randomUUID(),
                principal.getTenantId(),
                prep.workspaceId(),
                source.getId(),
                finalResult.scores().overallQuality());
        record.applyScores(
                finalResult.scores().jobAlignment(),
                finalResult.scores().companyAlignment(),
                finalResult.scores().skillCoverage(),
                finalResult.scores().keywordCoverage(),
                finalResult.scores().atsCompatibility(),
                finalResult.scores().readability(),
                finalResult.scores().professionalTone(),
                finalResult.scores().lengthScore(),
                finalResult.scores().grammarConfidence());
        if (finalResult.comparison() != null) {
            record.applyComparison(
                    prep.compareVersionId(),
                    finalResult.comparison().improvementScore(),
                    finalResult.comparison().qualityDelta());
        } else if (prep.compareVersionId() != null) {
            record.applyComparison(prep.compareVersionId(), null, null);
        }
        record.applyPayloads(
                mapper.writeJson(finalResult.suggestions()),
                finalResult.comparison() == null ? null : mapper.writeJson(finalResult.comparison()),
                mapper.writeJson(finalResult.scores().toMap()));
        record.applyAiMetadata(
                finalResult.mode(),
                finalResult.promptName() != null ? finalResult.promptName() : "cover.letter.optimize",
                finalResult.promptVersion() != null ? finalResult.promptVersion() : "1.0.0",
                finalResult.providerId(),
                finalResult.requestId(),
                finalResult.tokensUsed(),
                finalResult.confidence());
        if (resultVersionId != null) {
            record.linkResultVersion(resultVersionId);
        }
        record = optimizationRepository.save(record);

        auditRepository.save(new CoverLetterAiAudit(
                UUID.randomUUID(),
                prep.workspaceId(),
                principal.getTenantId(),
                "cover.letter.optimize",
                finalResult.providerId(),
                finalResult.promptName() != null ? finalResult.promptName() : "cover.letter.optimize",
                finalResult.promptVersion() != null ? finalResult.promptVersion() : "1.0.0",
                finalResult.requestId(),
                finalResult.tokensUsed(),
                enrichment.auditDetail()
                        + " overallQuality="
                        + finalResult.scores().overallQuality()
                        + " mode="
                        + finalResult.mode()
                        + " suggestions="
                        + finalResult.suggestions().size()
                        + " applyWording="
                        + prep.applyWording()));

        return mapper.toOptimizationResponse(record, finalResult);
    }

    @Transactional(readOnly = true)
    public QualityScoreResponse getQuality(UserPrincipal principal, UUID workspaceId) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        CoverLetterVersion version = resolveActiveOrLatest(principal, workspace);

        final UUID resolvedProfileId = workspace.getProfileId();
        final UUID resolvedJobId = workspace.getJobId();
        final UUID resolvedCompanyId = workspace.getCompanyId();

        ProfileSnapshot profile = profileQueryPort
                .findProfile(principal, resolvedProfileId)
                .orElseThrow(() -> ApiException.notFound("Profile not found: " + resolvedProfileId));
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), resolvedJobId)
                .orElseThrow(() -> ApiException.notFound("Job not found: " + resolvedJobId));
        CompanySnapshot company = null;
        if (resolvedCompanyId != null) {
            company = companyQueryPort.findCompany(principal, resolvedCompanyId).orElse(null);
        }

        var scores = optimizationEngine.score(version.getBody(), profile, job, company);
        return mapper.toQualityScoreResponse(workspace.getId(), version.getId(), scores, java.time.Instant.now());
    }

    @Transactional(readOnly = true)
    public VersionComparisonResponse getComparison(UserPrincipal principal, UUID workspaceId) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        List<CoverLetterVersion> versions =
                versionRepository.listByWorkspace(principal.getTenantId(), workspace.getId()).stream()
                        .sorted(Comparator.comparingInt(CoverLetterVersion::getVersionNumber).reversed())
                        .toList();
        if (versions.size() < 2) {
            throw ApiException.badRequest("At least two versions are required for comparison");
        }
        CoverLetterVersion current = versions.get(0);
        CoverLetterVersion previous = versions.get(1);

        final UUID resolvedProfileId = workspace.getProfileId();
        final UUID resolvedJobId = workspace.getJobId();
        final UUID resolvedCompanyId = workspace.getCompanyId();

        ProfileSnapshot profile = profileQueryPort.findProfile(principal, resolvedProfileId).orElse(null);
        JobSnapshot job = jobQueryPort.findJob(principal.getTenantId(), resolvedJobId).orElse(null);
        CompanySnapshot company = resolvedCompanyId == null
                ? null
                : companyQueryPort.findCompany(principal, resolvedCompanyId).orElse(null);

        var currentScores = optimizationEngine.score(current.getBody(), profile, job, company);
        var previousScores = optimizationEngine.score(previous.getBody(), profile, job, company);
        var comparison = optimizationEngine.compareVersions(
                previous.getBody(),
                current.getBody(),
                previousScores,
                currentScores,
                labelSource(previous.getSource()),
                labelSource(current.getSource()),
                "previous",
                "current");
        return mapper.toComparisonResponse(comparison, previous.getId(), current.getId());
    }

    @Transactional(readOnly = true)
    public OptimizationHistoryResponse optimizationHistory(UserPrincipal principal, UUID workspaceId) {
        requireOwned(principal, workspaceId);
        List<CoverLetterOptimization> items =
                optimizationRepository.listByWorkspace(principal.getTenantId(), workspaceId);
        return mapper.toHistoryResponse(workspaceId, items);
    }

    @Transactional(readOnly = true)
    public PageResponse<OptimizationResponse> optimizationHistoryPaged(
            UserPrincipal principal, UUID workspaceId, Integer page, Integer size, String sort) {
        requireOwned(principal, workspaceId);
        Pageable pageable =
                CoverLetterPageSupport.pageable(page, size, sort == null ? "createdAt,desc" : sort);
        return PageResponse.from(optimizationRepository
                .pageByWorkspace(principal.getTenantId(), workspaceId, pageable)
                .map(o -> mapper.toOptimizationResponse(o, null)));
    }

    public ReviewResponse review(
            UserPrincipal principal, UUID workspaceId, ReviewRequest request, String idempotencyKey) {
        return withIdempotency(
                principal,
                "review",
                workspaceId,
                idempotencyKey,
                200,
                ReviewResponse.class,
                () -> doReview(principal, workspaceId, request));
    }

    private ReviewResponse doReview(UserPrincipal principal, UUID workspaceId, ReviewRequest request) {
        ReviewPrep prep = readTx.execute(status -> prepareReview(principal, workspaceId, request));
        if (prep == null) {
            throw ApiException.badRequest("Failed to prepare review");
        }
        CoverLetterReviewEnrichment enrichment =
                CoverLetterReviewEnrichment.none("cover.letter.review", "1.0.0", "ai.review.skipped");
        CoverLetterReviewResult finalResult = prep.deterministic();
        if (prep.includeAi()) {
            enrichment = coverLetterAIPort.review(prep.contextJson());
            if (enrichment.providerId() != null
                    && !"none".equals(enrichment.providerId())
                    && enrichment.explanation().isPresent()) {
                finalResult = prep.deterministic()
                        .withAiExplanation(
                                enrichment.explanation().get(),
                                enrichment.providerId(),
                                enrichment.promptName(),
                                enrichment.promptVersion(),
                                enrichment.requestId(),
                                enrichment.tokensUsed(),
                                enrichment.confidence());
            } else {
                finalResult = prep.deterministic()
                        .withFailedAi(
                                enrichment.providerId(),
                                enrichment.promptName(),
                                enrichment.promptVersion(),
                                enrichment.auditDetail());
            }
        }
        CoverLetterReviewResult resultToPersist = finalResult;
        CoverLetterReviewEnrichment enrichmentToPersist = enrichment;
        return writeTx.execute(
                status -> persistReview(principal, workspaceId, prep, resultToPersist, enrichmentToPersist));
    }

    private ReviewPrep prepareReview(UserPrincipal principal, UUID workspaceId, ReviewRequest request) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        ReviewRequest req = request == null
                ? new ReviewRequest(null, "COMPREHENSIVE", "COMMENT", null, null, true)
                : request;
        CoverLetterVersion version = resolveVersion(principal, workspace, req.versionId());
        ProfileSnapshot profile = profileQueryPort
                .findProfile(principal, workspace.getProfileId())
                .orElseThrow(() -> ApiException.notFound("Profile not found: " + workspace.getProfileId()));
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));
        CompanySnapshot company = workspace.getCompanyId() == null
                ? null
                : companyQueryPort.findCompany(principal, workspace.getCompanyId()).orElse(null);
        CoverLetterReviewResult deterministic = reviewEngine.review(version.getBody(), profile, job, company);
        boolean includeAi = req.includeAiExplanation() == null || Boolean.TRUE.equals(req.includeAiExplanation());
        String contextJson = serializeReviewContext(deterministic, version.getBody(), req.comment());
        return new ReviewPrep(
                workspace.getId(),
                version.getId(),
                parseReviewType(req.reviewType()),
                parseDecision(req.decision()),
                req.rating(),
                req.comment(),
                includeAi,
                deterministic,
                contextJson);
    }

    private ReviewResponse persistReview(
            UserPrincipal principal,
            UUID workspaceId,
            ReviewPrep prep,
            CoverLetterReviewResult finalResult,
            CoverLetterReviewEnrichment enrichment) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        CoverLetterVersion version = requireVersionInWorkspace(principal, prep.workspaceId(), prep.versionId());

        CoverLetterReview review = new CoverLetterReview(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                version.getId(),
                principal.getUserId(),
                prep.reviewType());
        review.applyDecision(prep.decision(), prep.rating(), prep.comment());
        review.applyPayloads(
                mapper.writeJson(finalResult.findings()),
                mapper.writeJson(finalResult.dimensionScores()));
        review.applyAiMetadata(
                finalResult.promptName() != null ? finalResult.promptName() : "cover.letter.review",
                finalResult.promptVersion() != null ? finalResult.promptVersion() : "1.0.0",
                finalResult.providerId(),
                finalResult.requestId(),
                finalResult.tokensUsed(),
                finalResult.confidence());
        review = reviewRepository.saveReview(review);

        CoverLetterAtsEvaluation ats = new CoverLetterAtsEvaluation(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                version.getId(),
                finalResult.ats().overallAtsScore());
        ats.applyScores(
                finalResult.ats().keywordDensity(),
                finalResult.ats().sectionCompleteness(),
                finalResult.ats().formattingQuality(),
                finalResult.ats().readability(),
                finalResult.ats().lengthScore(),
                finalResult.ats().actionVerbsScore(),
                finalResult.ats().duplicateWordingScore(),
                finalResult.ats().jobAlignment(),
                finalResult.ats().companyAlignment(),
                finalResult.ats().grammarScore(),
                finalResult.ats().toneScore());
        ats.applyPayloads(
                mapper.writeJson(finalResult.ats().missingKeywords()),
                mapper.writeJson(finalResult.ats().toScoreMap()));
        ats.applyAiExplanation(
                finalResult.aiExplanation(),
                finalResult.promptName() != null ? finalResult.promptName() : "cover.letter.review",
                finalResult.promptVersion() != null ? finalResult.promptVersion() : "1.0.0",
                finalResult.providerId(),
                finalResult.requestId(),
                finalResult.tokensUsed(),
                finalResult.confidence());
        reviewRepository.saveAtsEvaluation(ats);

        if (prep.rating() != null) {
            CoverLetterFeedback feedback = new CoverLetterFeedback(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    version.getId(),
                    principal.getUserId(),
                    prep.rating());
            feedback.update(prep.rating(), prep.comment(), null);
            repository.saveFeedback(feedback);
        }

        if (prep.decision() == ReviewDecision.APPROVE) {
            workspace.approve(version.getId(), principal.getUserId(), prep.comment());
        } else if (prep.decision() == ReviewDecision.REJECT) {
            workspace.reject(version.getId(), principal.getUserId(), prep.comment());
        } else {
            workspace.markUnderReview();
        }
        workspace = repository.saveWorkspace(workspace);
        publishDomainEvents(workspace);

        auditRepository.save(new CoverLetterAiAudit(
                UUID.randomUUID(),
                workspace.getId(),
                principal.getTenantId(),
                "cover.letter.review",
                finalResult.providerId(),
                finalResult.promptName() != null ? finalResult.promptName() : "cover.letter.review",
                finalResult.promptVersion() != null ? finalResult.promptVersion() : "1.0.0",
                finalResult.requestId(),
                finalResult.tokensUsed(),
                enrichment.auditDetail()
                        + " overallAts="
                        + finalResult.ats().overallAtsScore()
                        + " decision="
                        + prep.decision()
                        + " mode="
                        + finalResult.mode()));

        return mapper.toReviewResponse(review, finalResult);
    }

    public FinalVersionResponse approve(
            UserPrincipal principal, UUID workspaceId, ApprovalRequest request, String idempotencyKey) {
        return withIdempotency(
                principal,
                "approve",
                workspaceId,
                idempotencyKey,
                200,
                FinalVersionResponse.class,
                () -> writeTx.execute(status -> doApprove(principal, workspaceId, request)));
    }

    private FinalVersionResponse doApprove(
            UserPrincipal principal, UUID workspaceId, ApprovalRequest request) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        ApprovalRequest req = request == null ? new ApprovalRequest(null, null, null, null) : request;
        CoverLetterVersion version = resolveVersion(principal, workspace, req.versionId());

        workspace.approve(version.getId(), principal.getUserId(), req.reason() != null ? req.reason() : req.comment());
        workspace = repository.saveWorkspace(workspace);
        publishDomainEvents(workspace);

        CoverLetterReview review = new CoverLetterReview(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                version.getId(),
                principal.getUserId(),
                ReviewType.MANUAL);
        review.applyDecision(
                ReviewDecision.APPROVE,
                req.rating(),
                req.comment() != null ? req.comment() : req.reason());
        reviewRepository.saveReview(review);

        if (req.rating() != null) {
            CoverLetterFeedback feedback = new CoverLetterFeedback(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    version.getId(),
                    principal.getUserId(),
                    req.rating());
            feedback.update(req.rating(), req.comment(), true);
            repository.saveFeedback(feedback);
        }

        auditRepository.save(new CoverLetterAiAudit(
                UUID.randomUUID(),
                workspace.getId(),
                principal.getTenantId(),
                "cover.letter.approve",
                "none",
                null,
                null,
                null,
                0,
                "approved version=" + version.getId() + " by=" + principal.getUserId()));

        return mapper.toFinalVersionResponse(workspace, version);
    }

    @Transactional
    public ReviewResponse reject(UserPrincipal principal, UUID workspaceId, ApprovalRequest request) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        ApprovalRequest req = request == null ? new ApprovalRequest(null, null, null, null) : request;
        CoverLetterVersion version = resolveVersion(principal, workspace, req.versionId());

        workspace.reject(version.getId(), principal.getUserId(), req.reason() != null ? req.reason() : req.comment());
        workspace = repository.saveWorkspace(workspace);
        publishDomainEvents(workspace);

        CoverLetterReview review = new CoverLetterReview(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                version.getId(),
                principal.getUserId(),
                ReviewType.MANUAL);
        review.applyDecision(
                ReviewDecision.REJECT,
                req.rating(),
                req.comment() != null ? req.comment() : req.reason());
        review = reviewRepository.saveReview(review);

        if (req.rating() != null) {
            CoverLetterFeedback feedback = new CoverLetterFeedback(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    version.getId(),
                    principal.getUserId(),
                    req.rating());
            feedback.update(req.rating(), req.comment(), false);
            repository.saveFeedback(feedback);
        }

        auditRepository.save(new CoverLetterAiAudit(
                UUID.randomUUID(),
                workspace.getId(),
                principal.getTenantId(),
                "cover.letter.reject",
                "none",
                null,
                null,
                null,
                0,
                "rejected version=" + version.getId() + " by=" + principal.getUserId()));

        return mapper.toReviewResponse(review, null);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> listReviews(UserPrincipal principal, UUID workspaceId) {
        requireOwned(principal, workspaceId);
        return reviewRepository.listReviewsByWorkspace(principal.getTenantId(), workspaceId).stream()
                .map(r -> mapper.toReviewResponse(r, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> listReviewsPaged(
            UserPrincipal principal, UUID workspaceId, Integer page, Integer size, String sort) {
        requireOwned(principal, workspaceId);
        Pageable pageable =
                CoverLetterPageSupport.pageable(page, size, sort == null ? "createdAt,desc" : sort);
        return PageResponse.from(reviewRepository
                .pageReviewsByWorkspace(principal.getTenantId(), workspaceId, pageable)
                .map(r -> mapper.toReviewResponse(r, null)));
    }

    @Transactional(readOnly = true)
    public PageResponse<ATSReviewResponse> listAtsHistoryPaged(
            UserPrincipal principal, UUID workspaceId, Integer page, Integer size, String sort) {
        requireOwned(principal, workspaceId);
        Pageable pageable =
                CoverLetterPageSupport.pageable(page, size, sort == null ? "createdAt,desc" : sort);
        return PageResponse.from(reviewRepository
                .pageAtsByWorkspace(principal.getTenantId(), workspaceId, pageable)
                .map(mapper::toAtsResponse));
    }

    @Transactional(readOnly = true)
    public ATSReviewResponse getAts(UserPrincipal principal, UUID workspaceId) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        return reviewRepository
                .findLatestAtsByWorkspace(principal.getTenantId(), workspaceId)
                .map(mapper::toAtsResponse)
                .orElseGet(() -> {
                    CoverLetterVersion version = resolveActiveOrLatest(principal, workspace);
                    ProfileSnapshot profile =
                            profileQueryPort.findProfile(principal, workspace.getProfileId()).orElse(null);
                    JobSnapshot job =
                            jobQueryPort.findJob(principal.getTenantId(), workspace.getJobId()).orElse(null);
                    CompanySnapshot company = workspace.getCompanyId() == null
                            ? null
                            : companyQueryPort.findCompany(principal, workspace.getCompanyId()).orElse(null);
                    CoverLetterReviewResult result =
                            reviewEngine.review(version.getBody(), profile, job, company);
                    CoverLetterAtsEvaluation ephemeral = new CoverLetterAtsEvaluation(
                            UUID.randomUUID(),
                            principal.getTenantId(),
                            workspaceId,
                            version.getId(),
                            result.ats().overallAtsScore());
                    ephemeral.applyScores(
                            result.ats().keywordDensity(),
                            result.ats().sectionCompleteness(),
                            result.ats().formattingQuality(),
                            result.ats().readability(),
                            result.ats().lengthScore(),
                            result.ats().actionVerbsScore(),
                            result.ats().duplicateWordingScore(),
                            result.ats().jobAlignment(),
                            result.ats().companyAlignment(),
                            result.ats().grammarScore(),
                            result.ats().toneScore());
                    ephemeral.applyPayloads(
                            mapper.writeJson(result.ats().missingKeywords()),
                            mapper.writeJson(result.ats().toScoreMap()));
                    return mapper.toAtsResponse(ephemeral);
                });
    }

    @Transactional(readOnly = true)
    public FinalVersionResponse getFinal(UserPrincipal principal, UUID workspaceId) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        UUID finalId = workspace.getFinalVersionId() != null
                ? workspace.getFinalVersionId()
                : workspace.getActiveVersionId();
        if (finalId == null) {
            throw ApiException.badRequest("No final or active version available");
        }
        CoverLetterVersion version = requireVersionInWorkspace(principal, workspace.getId(), finalId);
        return mapper.toFinalVersionResponse(workspace, version);
    }

    @Transactional(readOnly = true)
    public ExportMetadataResponse getExportMetadata(UserPrincipal principal, UUID workspaceId) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        UUID versionId = workspace.getFinalVersionId() != null
                ? workspace.getFinalVersionId()
                : workspace.getActiveVersionId();
        CoverLetterVersion version = versionId == null
                ? resolveActiveOrLatest(principal, workspace)
                : requireVersionInWorkspace(principal, workspace.getId(), versionId);

        UUID templateId = mapper.readTemplateId(workspace.getStructurePrefsJson());
        String templateName = null;
        if (templateId != null) {
            templateName = repository
                    .findTemplateById(principal.getTenantId(), templateId)
                    .map(CoverLetterTemplate::getName)
                    .orElse(null);
        }
        return mapper.toExportMetadata(workspace, version, templateName, templateId);
    }

    private ReviewType parseReviewType(String raw) {
        if (raw == null || raw.isBlank()) {
            return ReviewType.COMPREHENSIVE;
        }
        try {
            return ReviewType.valueOf(raw.trim().toUpperCase());
        } catch (Exception e) {
            return ReviewType.COMPREHENSIVE;
        }
    }

    private ReviewDecision parseDecision(String raw) {
        if (raw == null || raw.isBlank()) {
            return ReviewDecision.COMMENT;
        }
        try {
            return ReviewDecision.valueOf(raw.trim().toUpperCase());
        } catch (Exception e) {
            return ReviewDecision.COMMENT;
        }
    }

    private String serializeReviewContext(CoverLetterReviewResult result, String body, String notes) {
        try {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("body", body);
            map.put("ats", result.ats().toScoreMap());
            map.put("missingKeywords", result.ats().missingKeywords());
            map.put("findings", result.findings());
            map.put("summary", result.summary());
            if (notes != null && !notes.isBlank()) {
                map.put("reviewerNotes", notes.trim());
            }
            map.put("instructions", "Explain deterministic scores only. Never recalculate scores.");
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    private CoverLetterVersion resolveVersion(
            UserPrincipal principal, CoverLetterWorkspace workspace, UUID versionId) {
        if (versionId != null) {
            return requireVersionInWorkspace(principal, workspace.getId(), versionId);
        }
        return resolveActiveOrLatest(principal, workspace);
    }

    private CoverLetterVersion resolveActiveOrLatest(UserPrincipal principal, CoverLetterWorkspace workspace) {
        if (workspace.getActiveVersionId() != null) {
            return versionRepository
                    .findById(principal.getTenantId(), workspace.getActiveVersionId())
                    .filter(v -> workspace.getId().equals(v.getWorkspaceId()))
                    .orElseGet(() -> latestVersion(principal, workspace.getId()));
        }
        return latestVersion(principal, workspace.getId());
    }

    private CoverLetterVersion latestVersion(UserPrincipal principal, UUID workspaceId) {
        return versionRepository.listByWorkspace(principal.getTenantId(), workspaceId).stream()
                .max(Comparator.comparingInt(CoverLetterVersion::getVersionNumber))
                .orElseThrow(() -> ApiException.badRequest("No cover letter version available to optimize"));
    }

    private CoverLetterVersion requireVersionInWorkspace(
            UserPrincipal principal, UUID workspaceId, UUID versionId) {
        CoverLetterVersion version = versionRepository
                .findById(principal.getTenantId(), versionId)
                .orElseThrow(() -> ApiException.notFound("Version not found: " + versionId));
        if (!workspaceId.equals(version.getWorkspaceId())) {
            throw ApiException.notFound("Version not found: " + versionId);
        }
        return version;
    }

    private static String labelSource(String source) {
        if (source == null || source.isBlank()) {
            return "UNKNOWN";
        }
        if ("AI".equalsIgnoreCase(source)) {
            return "AI";
        }
        if ("USER".equalsIgnoreCase(source) || "MANUAL".equalsIgnoreCase(source)) {
            return "MANUAL";
        }
        return source.toUpperCase();
    }

    private String serializeOptimizationContext(
            CoverLetterOptimizationResult result, String body, String focusNotes) {
        try {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("body", body);
            map.put("scores", result.scores().toMap());
            map.put("suggestions", result.suggestions());
            if (focusNotes != null && !focusNotes.isBlank()) {
                map.put("focusNotes", focusNotes.trim());
            }
            map.put(
                    "instructions",
                    "Improve wording only. Never invent experience. Never change factual claims.");
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    private GeneratedCoverLetterResponse runGeneration(
            UserPrincipal principal,
            UUID workspaceId,
            GenerateCoverLetterRequest request,
            boolean regenerate) {
        GenerationPrep prep = readTx.execute(status -> prepareGeneration(principal, workspaceId, request, regenerate));
        if (prep == null) {
            throw ApiException.badRequest("Failed to prepare generation");
        }
        // AI outside DB transaction
        CoverLetterEnrichment enrichment = coverLetterAIPort.enrich(prep.draftJson());
        return writeTx.execute(status -> completeGeneration(principal, prep, enrichment, regenerate));
    }

    private GenerationPrep prepareGeneration(
            UserPrincipal principal,
            UUID workspaceId,
            GenerateCoverLetterRequest request,
            boolean regenerate) {
        CoverLetterWorkspace workspace = requireOwned(principal, workspaceId);
        GenerateCoverLetterRequest req = request == null
                ? new GenerateCoverLetterRequest(null, null, null, null, null)
                : request;

        ProfileSnapshot profile = profileQueryPort
                .findProfile(principal, workspace.getProfileId())
                .orElseThrow(() -> ApiException.notFound("Profile not found: " + workspace.getProfileId()));
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));
        CompanySnapshot company = workspace.getCompanyId() == null
                ? null
                : companyQueryPort.findCompany(principal, workspace.getCompanyId()).orElse(null);
        ApplicationSnapshot application = workspace.getApplicationId() == null
                ? null
                : applicationQueryPort.findApplication(principal, workspace.getApplicationId()).orElse(null);

        UUID templateId =
                req.templateId() != null ? req.templateId() : mapper.readTemplateId(workspace.getStructurePrefsJson());
        if (templateId != null) {
            requireTemplate(principal, templateId);
        }
        Tone tone = req.tone() != null ? req.tone() : workspace.getTone();
        Language language = req.language() != null ? req.language() : workspace.getLanguage();

        CoverLetterDraft deterministic =
                generationEngine.generate(profile, job, company, application, tone, language);
        String draftJson = serializeDraft(deterministic, req.focusNotes());
        UUID parentVersionId = null;
        if (regenerate && workspace.getActiveVersionId() != null) {
            parentVersionId = workspace.getActiveVersionId();
        } else if (regenerate) {
            parentVersionId = versionRepository.listByWorkspace(principal.getTenantId(), workspace.getId()).stream()
                    .max(Comparator.comparingInt(CoverLetterVersion::getVersionNumber))
                    .map(CoverLetterVersion::getId)
                    .orElse(null);
        }
        return new GenerationPrep(
                workspace.getId(),
                templateId,
                tone,
                language,
                req.tone() != null,
                req.language() != null,
                workspace.nextVersionNumber(),
                parentVersionId,
                deterministic,
                draftJson);
    }

    private GeneratedCoverLetterResponse completeGeneration(
            UserPrincipal principal,
            GenerationPrep prep,
            CoverLetterEnrichment enrichment,
            boolean regenerate) {
        CoverLetterWorkspace workspace = requireOwned(principal, prep.workspaceId());

        CoverLetterDraft finalDraft;
        if (enrichment.providerId() != null && !"none".equals(enrichment.providerId())) {
            finalDraft = prep.deterministic()
                    .withAiEnrichment(
                            enrichment.greeting().orElse(null),
                            enrichment.opening().orElse(null),
                            enrichment.experienceSummary().orElse(null),
                            enrichment.matchingSkills().orElse(null),
                            enrichment.achievements().orElse(null),
                            enrichment.companyAlignment().orElse(null),
                            enrichment.closing().orElse(null),
                            enrichment.confidence(),
                            enrichment.providerId(),
                            enrichment.promptName(),
                            enrichment.promptVersion(),
                            enrichment.requestId(),
                            enrichment.tokensUsed());
        } else {
            finalDraft = prep.deterministic()
                    .withFailedAi(
                            enrichment.providerId(),
                            enrichment.promptName(),
                            enrichment.promptVersion(),
                            enrichment.auditDetail());
        }

        CoverLetterGeneration generation =
                new CoverLetterGeneration(UUID.randomUUID(), principal.getTenantId(), prep.workspaceId());
        generation.markRunning("cover.letter.generate", "1.0.0", prep.templateId());

        int versionNumber = workspace.nextVersionNumber();
        CoverLetterVersion version = new CoverLetterVersion(
                UUID.randomUUID(),
                principal.getTenantId(),
                prep.workspaceId(),
                versionNumber,
                finalDraft.toPlainBody(),
                finalDraft.tone(),
                finalDraft.language());
        version.setBodyMarkdown(finalDraft.toMarkdownBody());
        version.markAiGenerated(generation.getId(), finalDraft.confidence());
        if (prep.parentVersionId() != null) {
            version.linkParent(prep.parentVersionId());
        }

        CoverLetterVersion savedVersion = versionRepository.save(version);
        publishDomainEvents(savedVersion);

        generation.markSucceeded(
                savedVersion.getId(),
                finalDraft.providerId(),
                finalDraft.requestId(),
                finalDraft.tokensUsed());
        CoverLetterGeneration savedGeneration = repository.saveGeneration(generation);

        workspace.setActiveVersion(savedVersion.getId(), savedVersion.getVersionNumber());
        workspace.markGenerated();
        if (prep.templateId() != null) {
            String prefs = mapper.mergeTemplateId(workspace.getStructurePrefsJson(), prep.templateId());
            workspace.updatePreferences(prep.tone(), prep.language(), workspace.getTargetLength(), prefs);
        } else if (prep.toneRequested() || prep.languageRequested()) {
            workspace.updatePreferences(
                    prep.tone(), prep.language(), workspace.getTargetLength(), workspace.getStructurePrefsJson());
        }
        CoverLetterWorkspace savedWorkspace = repository.saveWorkspace(workspace);
        publishDomainEvents(savedWorkspace);

        auditRepository.save(new CoverLetterAiAudit(
                UUID.randomUUID(),
                prep.workspaceId(),
                principal.getTenantId(),
                "cover.letter.generate",
                finalDraft.providerId(),
                finalDraft.promptName() != null ? finalDraft.promptName() : "cover.letter.generate",
                finalDraft.promptVersion() != null ? finalDraft.promptVersion() : "1.0.0",
                finalDraft.requestId(),
                finalDraft.tokensUsed(),
                enrichment.auditDetail()
                        + " confidence="
                        + finalDraft.confidence()
                        + " generatedAt="
                        + finalDraft.generatedAt()
                        + " mode="
                        + finalDraft.mode()
                        + " versionNumber="
                        + versionNumber
                        + " regenerate="
                        + regenerate));

        return mapper.toGeneratedResponse(savedVersion, savedGeneration, finalDraft.mode());
    }

    private <T> T withIdempotency(
            UserPrincipal principal,
            String operation,
            UUID workspaceId,
            String idempotencyKey,
            int httpStatus,
            Class<T> type,
            Supplier<T> action) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return action.get();
        }
        String key = idempotencyKey.trim();
        if (key.length() > 128) {
            throw ApiException.badRequest("Idempotency-Key must be at most 128 characters");
        }
        Optional<CoverLetterIdempotencyRecord> existing = idempotencyPort.find(
                principal.getTenantId(), principal.getUserId(), operation, key);
        if (existing.isPresent()) {
            try {
                return objectMapper.readValue(existing.get().getResponseJson(), type);
            } catch (Exception e) {
                throw ApiException.badRequest("Stored idempotent response could not be deserialized");
            }
        }
        T result = action.get();
        try {
            idempotencyPort.save(new CoverLetterIdempotencyRecord(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    principal.getUserId(),
                    operation,
                    key,
                    workspaceId,
                    mapper.writeJson(result),
                    httpStatus));
        } catch (DataIntegrityViolationException race) {
            Optional<CoverLetterIdempotencyRecord> raced = idempotencyPort.find(
                    principal.getTenantId(), principal.getUserId(), operation, key);
            if (raced.isPresent()) {
                try {
                    return objectMapper.readValue(raced.get().getResponseJson(), type);
                } catch (Exception e) {
                    throw ApiException.conflict("Idempotency conflict for operation " + operation);
                }
            }
            throw ApiException.conflict("Idempotency conflict for operation " + operation);
        }
        return result;
    }

    private record GenerationPrep(
            UUID workspaceId,
            UUID templateId,
            Tone tone,
            Language language,
            boolean toneRequested,
            boolean languageRequested,
            int plannedVersionNumber,
            UUID parentVersionId,
            CoverLetterDraft deterministic,
            String draftJson) {
    }

    private record OptimizePrep(
            UUID workspaceId,
            UUID sourceVersionId,
            UUID compareVersionId,
            String compareBody,
            String baseSource,
            String sourceBody,
            Tone tone,
            Language language,
            ProfileSnapshot profile,
            JobSnapshot job,
            CompanySnapshot company,
            CoverLetterOptimizationResult deterministic,
            boolean applyWording,
            String contextJson) {
    }

    private record ReviewPrep(
            UUID workspaceId,
            UUID versionId,
            ReviewType reviewType,
            ReviewDecision decision,
            Integer rating,
            String comment,
            boolean includeAi,
            CoverLetterReviewResult deterministic,
            String contextJson) {
    }

    private GeneratedCoverLetterResponse toGeneratedResponse(UserPrincipal principal, CoverLetterVersion version) {
        CoverLetterGeneration generation = null;
        if (version.getGenerationId() != null) {
            generation = repository
                    .findGenerationById(principal.getTenantId(), version.getGenerationId())
                    .orElse(null);
        }
        String mode = "AI".equalsIgnoreCase(version.getSource()) ? "AI_ENRICHED" : "USER";
        return mapper.toGeneratedResponse(version, generation, mode);
    }

    private String serializeDraft(CoverLetterDraft draft, String focusNotes) {
        try {
            var map = draft.toStructureMap();
            if (focusNotes != null && !focusNotes.isBlank()) {
                map.put("focusNotes", focusNotes.trim());
            }
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    private WorkspaceResponse toResponse(UserPrincipal principal, CoverLetterWorkspace workspace) {
        int versionCount =
                (int) versionRepository.countByWorkspace(principal.getTenantId(), workspace.getId());
        String profileName = profileQueryPort
                .findProfile(principal, workspace.getProfileId())
                .map(ProfileSnapshot::displayName)
                .orElse(null);
        String jobTitle = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .map(JobSnapshot::title)
                .orElse(null);
        String companyName = null;
        if (workspace.getCompanyId() != null) {
            companyName = companyQueryPort
                    .findCompany(principal, workspace.getCompanyId())
                    .map(CompanySnapshot::name)
                    .orElse(null);
        }
        return mapper.toWorkspaceResponse(workspace, versionCount, profileName, jobTitle, companyName);
    }

    private CoverLetterTemplate requireTemplate(UserPrincipal principal, UUID templateId) {
        CoverLetterTemplate template = repository
                .findTemplateById(principal.getTenantId(), templateId)
                .orElseThrow(() -> ApiException.notFound("Template not found: " + templateId));
        if (!template.isSystemTemplate()
                && (template.getOwnerUserId() == null
                        || !template.getOwnerUserId().equals(principal.getUserId()))) {
            throw ApiException.forbidden("Not allowed to use this template");
        }
        return template;
    }

    private CoverLetterWorkspace requireOwned(UserPrincipal principal, UUID workspaceId) {
        CoverLetterWorkspace workspace = repository
                .findWorkspaceById(principal.getTenantId(), workspaceId)
                .orElseThrow(() -> ApiException.notFound("Workspace not found: " + workspaceId));
        workspace.assertBelongsTo(principal.getTenantId());
        workspace.assertOwnedBy(principal.getUserId());
        return workspace;
    }

    private void publishDomainEvents(AggregateRoot aggregate) {
        if (aggregate != null) {
            domainEventPublisher.publishAll(aggregate.pullDomainEvents());
        }
    }
}
