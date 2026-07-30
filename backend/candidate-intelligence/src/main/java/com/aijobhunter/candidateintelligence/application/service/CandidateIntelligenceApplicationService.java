package com.aijobhunter.candidateintelligence.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.candidateintelligence.application.dto.CandidateIntelligenceDtos.AnalysisResponse;
import com.aijobhunter.candidateintelligence.application.mapper.IntelligenceReportMapper;
import com.aijobhunter.candidateintelligence.application.pipeline.CandidateAnalysisEngine;
import com.aijobhunter.candidateintelligence.application.port.AnalysisRepositoryPort;
import com.aijobhunter.candidateintelligence.application.port.IntelligenceAIPort;
import com.aijobhunter.candidateintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.candidateintelligence.domain.model.AiAuditEntry;
import com.aijobhunter.candidateintelligence.domain.model.AnalysisStatus;
import com.aijobhunter.candidateintelligence.domain.model.CandidateIntelligenceReport;
import com.aijobhunter.candidateintelligence.domain.model.IntelligenceAnalysisRecord;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateIntelligenceApplicationService {

    private final ProfileQueryPort profileQueryPort;
    private final CandidateAnalysisEngine analysisEngine;
    private final IntelligenceAIPort intelligenceAIPort;
    private final AnalysisRepositoryPort repository;
    private final IntelligenceReportMapper mapper;

    public CandidateIntelligenceApplicationService(
            ProfileQueryPort profileQueryPort,
            CandidateAnalysisEngine analysisEngine,
            IntelligenceAIPort intelligenceAIPort,
            AnalysisRepositoryPort repository,
            IntelligenceReportMapper mapper) {
        this.profileQueryPort = profileQueryPort;
        this.analysisEngine = analysisEngine;
        this.intelligenceAIPort = intelligenceAIPort;
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public AnalysisResponse analyze(UserPrincipal principal, UUID profileId) {
        long start = System.nanoTime();
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, profileId);

        CandidateIntelligenceReport report = analysisEngine.analyze(profile);
        UUID analysisId = UUID.randomUUID();
        report.setAnalysisId(analysisId);

        String snapshot = mapper.toJson(profile);
        var enrichment = intelligenceAIPort.enrich(report, snapshot);
        enrichment.summary().ifPresent(report::setCandidateSummary);
        enrichment.explanation().ifPresent(report::setAiExplanation);
        report.setPromptName(enrichment.promptName());
        report.setPromptVersion(enrichment.promptVersion());
        report.setAiProvider(enrichment.providerId());
        report.audit(enrichment.auditDetail());
        if ("none".equals(enrichment.providerId())) {
            report.setStatus(AnalysisStatus.PARTIAL);
        }

        long durationMs = (System.nanoTime() - start) / 1_000_000L;
        AnalysisResponse response = mapper.toResponse(report, durationMs, java.time.Instant.now());

        IntelligenceAnalysisRecord record = new IntelligenceAnalysisRecord(
                analysisId,
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                report.getStatus(),
                report.getPrimaryDomain().name(),
                report.getPrimaryRole().name(),
                report.getSeniority().name(),
                report.getSpecialization(),
                report.getCareerStrengthScore(),
                report.getProfileQualityScore(),
                report.getResumeCompletenessScore(),
                report.getPromptName(),
                report.getPromptVersion(),
                report.getAiProvider(),
                mapper.toJson(response),
                report.getAiExplanation(),
                mapper.toJson(report.getAuditTrail()),
                durationMs);
        repository.save(record);
        repository.saveAudit(new AiAuditEntry(
                UUID.randomUUID(),
                analysisId,
                principal.getTenantId(),
                "analysis.enrich",
                enrichment.providerId(),
                enrichment.promptName(),
                enrichment.promptVersion(),
                enrichment.requestId(),
                enrichment.tokensUsed(),
                enrichment.auditDetail()));

        return response;
    }

    @Transactional(readOnly = true)
    public AnalysisResponse get(UserPrincipal principal, UUID analysisId) {
        IntelligenceAnalysisRecord record = repository
                .findByIdAndTenant(analysisId, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Analysis not found: " + analysisId));
        boolean elevated = principal.getRoles().contains("ORG_OWNER")
                || principal.getRoles().contains("ORG_ADMIN")
                || principal.getRoles().contains("RECRUITER")
                || principal.getRoles().contains("PLATFORM_ADMIN");
        if (!elevated && !record.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's analysis");
        }
        return mapper.fromRecord(record);
    }
}
