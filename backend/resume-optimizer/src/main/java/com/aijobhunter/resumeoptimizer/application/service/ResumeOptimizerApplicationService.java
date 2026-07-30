package com.aijobhunter.resumeoptimizer.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.resumeoptimizer.application.port.JobSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.HistoryResponse;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizationResponse;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizeRequest;
import com.aijobhunter.resumeoptimizer.application.mapper.ResumeOptimizerMapper;
import com.aijobhunter.resumeoptimizer.application.pipeline.ResumeOptimizationEngine;
import com.aijobhunter.resumeoptimizer.application.port.JobQueryPort;
import com.aijobhunter.resumeoptimizer.application.port.OptimizationAIPort;
import com.aijobhunter.resumeoptimizer.application.port.OptimizationRepositoryPort;
import com.aijobhunter.resumeoptimizer.application.port.ProfileQueryPort;
import com.aijobhunter.resumeoptimizer.application.port.ResumeExportPort;
import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizationAiAuditEntry;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizationStatus;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationRecord;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationReport;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeOptimizerApplicationService {

    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final ResumeOptimizationEngine optimizationEngine;
    private final OptimizationAIPort optimizationAIPort;
    private final ResumeExportPort exportPort;
    private final OptimizationRepositoryPort repository;
    private final ResumeOptimizerMapper mapper;

    public ResumeOptimizerApplicationService(
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            ResumeOptimizationEngine optimizationEngine,
            OptimizationAIPort optimizationAIPort,
            ResumeExportPort exportPort,
            OptimizationRepositoryPort repository,
            ResumeOptimizerMapper mapper) {
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.optimizationEngine = optimizationEngine;
        this.optimizationAIPort = optimizationAIPort;
        this.exportPort = exportPort;
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public OptimizationResponse optimize(
            UserPrincipal principal, UUID profileId, UUID jobId, OptimizeRequest request) {
        long start = System.nanoTime();
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, profileId);
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), jobId)
                .orElseThrow(() -> ApiException.notFound("Job not found: " + jobId));

        ExportFormat format = request != null && request.exportFormat() != null
                ? request.exportFormat()
                : ExportFormat.MARKDOWN;
        UUID parentId = request == null ? null : request.parentOptimizationId();

        ResumeOptimizationReport report = optimizationEngine.optimize(profile, job, format);
        UUID optimizationId = UUID.randomUUID();
        report.setOptimizationId(optimizationId);

        int version = repository.nextVersionNumber(principal.getTenantId(), profileId, jobId);
        report.setVersionNumber(version);
        report.setParentOptimizationId(parentId);

        String profileSnapshot = mapper.toJson(profile);
        String jobSummary = job.title() + " @ " + job.company() + " | " + job.description();
        var enrichment = optimizationAIPort.enrich(report, profileSnapshot, jobSummary);
        enrichment.enhancedSummary().ifPresent(s -> {
            if (report.getOptimizedResume() != null) {
                String before = report.getOptimizedResume().getSummary();
                report.getOptimizedResume().setSummary(s);
                report.getChangeReport()
                        .add("summary", "AI_ENHANCE", before, s, "AI-assisted summary optimization via ai-platform");
            }
        });
        enrichment.explanation().ifPresent(report::setExplanation);
        report.setPromptName(enrichment.promptName());
        report.setPromptVersion(enrichment.promptVersion());
        report.setAiProvider(enrichment.providerId());
        report.audit(enrichment.auditDetail());
        if ("none".equals(enrichment.providerId())) {
            report.setStatus(OptimizationStatus.PARTIAL);
        }

        String exportPayload = exportPort.export(report.getOptimizedResume(), format);
        report.setExportPayload(exportPayload);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("changeCount", report.getChangeReport().size());
        metrics.put("scoreDelta", report.scoreDelta());
        metrics.put("keywordCoverageDelta", report.getKeywordCoverageAfter() - report.getKeywordCoverageBefore());
        metrics.put("missingKeywordCount", report.getMissingKeywords().size());
        metrics.put("recommendationCount", report.getRecommendations().size());
        metrics.put("versionNumber", version);
        metrics.put("exportFormat", format.name());
        report.getMetrics().putAll(metrics);

        long durationMs = (System.nanoTime() - start) / 1_000_000L;
        report.setDurationMs(durationMs);

        Instant now = Instant.now();
        OptimizationResponse response = mapper.toResponse(report, now);

        ResumeOptimizationRecord record = new ResumeOptimizationRecord(
                optimizationId,
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                version,
                parentId,
                report.getStatus(),
                report.getScoreBefore(),
                report.getScoreAfter(),
                report.getKeywordCoverageBefore(),
                report.getKeywordCoverageAfter(),
                report.getPromptName(),
                report.getPromptVersion(),
                report.getAiProvider(),
                mapper.toJson(report.getOriginalSnapshot() == null
                        ? null
                        : mapper.toResumeDto(report.getOriginalSnapshot())),
                mapper.toJson(report.getOptimizedResume() == null
                        ? null
                        : mapper.toResumeDto(report.getOptimizedResume())),
                mapper.toJson(mapper.toChangeReportDto(report.getChangeReport())),
                mapper.toJson(report.getRecommendations()),
                report.getExplanation(),
                format.name(),
                exportPayload,
                mapper.toJson(metrics),
                durationMs);
        repository.save(record);
        repository.saveAudit(new OptimizationAiAuditEntry(
                UUID.randomUUID(),
                principal.getTenantId(),
                optimizationId,
                "optimization.enrich",
                enrichment.providerId(),
                enrichment.promptName(),
                enrichment.promptVersion(),
                enrichment.requestId(),
                enrichment.tokensUsed(),
                enrichment.auditDetail()));

        return response;
    }

    @Transactional(readOnly = true)
    public OptimizationResponse get(UserPrincipal principal, UUID optimizationId) {
        ResumeOptimizationRecord record = loadAuthorized(principal, optimizationId);
        return mapper.fromRecord(record);
    }

    @Transactional(readOnly = true)
    public HistoryResponse history(UserPrincipal principal, UUID profileId) {
        // authorize via profile ownership through profile service
        profileQueryPort.getProfile(principal, profileId);
        List<ResumeOptimizationRecord> records =
                repository.findHistoryByProfile(principal.getTenantId(), profileId);
        boolean elevated = isElevated(principal);
        if (!elevated) {
            records = records.stream()
                    .filter(r -> r.getOwnerUserId().equals(principal.getUserId()))
                    .toList();
        }
        return mapper.toHistory(profileId, records);
    }

    /**
     * Marks an optimization version as rolled back. Does not mutate the original profile.
     * Clients can re-optimize with parentOptimizationId for a new version lineage.
     */
    @Transactional
    public OptimizationResponse rollback(UserPrincipal principal, UUID optimizationId) {
        ResumeOptimizationRecord record = loadAuthorized(principal, optimizationId);
        if (record.isRolledBack()) {
            return mapper.fromRecord(record);
        }
        record.markRolledBack();
        repository.save(record);
        repository.saveAudit(new OptimizationAiAuditEntry(
                UUID.randomUUID(),
                principal.getTenantId(),
                optimizationId,
                "optimization.rollback",
                null,
                null,
                null,
                null,
                null,
                "Rolled back version " + record.getVersionNumber() + "; original profile untouched"));
        return mapper.fromRecord(record);
    }

    private ResumeOptimizationRecord loadAuthorized(UserPrincipal principal, UUID optimizationId) {
        ResumeOptimizationRecord record = repository
                .findByIdAndTenant(optimizationId, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Optimization not found: " + optimizationId));
        if (!isElevated(principal) && !record.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's optimization");
        }
        return record;
    }

    private static boolean isElevated(UserPrincipal principal) {
        return principal.getRoles().contains("ORG_OWNER")
                || principal.getRoles().contains("ORG_ADMIN")
                || principal.getRoles().contains("RECRUITER")
                || principal.getRoles().contains("PLATFORM_ADMIN");
    }
}
