package com.aijobhunter.companyintelligence.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.AiInsightsResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CompanyResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CompanySummaryResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CreateCompanyRequest;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CreateNoteRequest;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.LinkApplicationResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.LinkJobResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.NoteResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.UpdateCompanyRequest;
import com.aijobhunter.companyintelligence.application.mapper.CompanyIntelligenceMapper;
import com.aijobhunter.companyintelligence.application.port.ApplicationQueryPort;
import com.aijobhunter.companyintelligence.application.port.CompanyIntelligenceAIPort;
import com.aijobhunter.companyintelligence.application.port.CompanyRepositoryPort;
import com.aijobhunter.companyintelligence.application.port.JobQueryPort;
import com.aijobhunter.companyintelligence.application.port.JobSnapshot;
import com.aijobhunter.companyintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.companyintelligence.domain.model.CompanyAiAuditEntry;
import com.aijobhunter.companyintelligence.domain.model.CompanyApplicationLink;
import com.aijobhunter.companyintelligence.domain.model.CompanyJobLink;
import com.aijobhunter.companyintelligence.domain.model.CompanyNote;
import com.aijobhunter.companyintelligence.domain.model.CompanyProfile;
import com.aijobhunter.companyintelligence.domain.model.CompanyWatchlistEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyIntelligenceApplicationService {

    private final CompanyRepositoryPort repository;
    private final CompanyIntelligenceMapper mapper;
    private final CompanyIntelligenceAIPort aiPort;
    private final JobQueryPort jobQueryPort;
    private final ApplicationQueryPort applicationQueryPort;
    private final ProfileQueryPort profileQueryPort;

    public CompanyIntelligenceApplicationService(
            CompanyRepositoryPort repository,
            CompanyIntelligenceMapper mapper,
            CompanyIntelligenceAIPort aiPort,
            JobQueryPort jobQueryPort,
            ApplicationQueryPort applicationQueryPort,
            ProfileQueryPort profileQueryPort) {
        this.repository = repository;
        this.mapper = mapper;
        this.aiPort = aiPort;
        this.jobQueryPort = jobQueryPort;
        this.applicationQueryPort = applicationQueryPort;
        this.profileQueryPort = profileQueryPort;
    }

    @Transactional
    public CompanyResponse create(UserPrincipal principal, CreateCompanyRequest request) {
        CompanyProfile company = new CompanyProfile(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), request.name());
        company.applyProfileFields(
                request.domain(),
                request.industry(),
                request.companySize(),
                request.headquarters(),
                mapper.toJsonList(request.officeLocations()),
                mapper.toJsonList(request.technologyStack()),
                mapper.toJsonList(request.hiringTrends()),
                request.hiringStatus(),
                request.salaryMin(),
                request.salaryMax(),
                request.salaryCurrency(),
                mapper.toJsonList(request.benefits()),
                request.workModel(),
                request.visaSponsorship(),
                request.interviewDifficulty(),
                mapper.toJsonList(request.interviewProcess()),
                request.cultureNotes(),
                mapper.toJsonList(request.cultureThemes()),
                request.websiteUrl(),
                request.description(),
                request.userNotesSummary());
        CompanyProfile saved = repository.save(company);
        return mapper.toResponse(saved, false);
    }

    @Transactional(readOnly = true)
    public CompanyResponse get(UserPrincipal principal, UUID companyId) {
        CompanyProfile company = requireCompany(principal, companyId);
        boolean watched = repository.isOnWatchlist(principal.getTenantId(), principal.getUserId(), companyId);
        return mapper.toResponse(company, watched);
    }

    @Transactional(readOnly = true)
    public List<CompanySummaryResponse> list(UserPrincipal principal, String query) {
        List<CompanyProfile> companies = (query == null || query.isBlank())
                ? repository.listByOwner(principal.getTenantId(), principal.getUserId())
                : repository.search(principal.getTenantId(), principal.getUserId(), query.trim());
        List<CompanySummaryResponse> out = new ArrayList<>();
        for (CompanyProfile c : companies) {
            boolean watched = repository.isOnWatchlist(principal.getTenantId(), principal.getUserId(), c.getId());
            out.add(mapper.toSummary(c, watched));
        }
        return out;
    }

    @Transactional
    public CompanyResponse update(UserPrincipal principal, UUID companyId, UpdateCompanyRequest request) {
        CompanyProfile company = requireOwnedCompany(principal, companyId);
        if (request.name() != null) {
            company.rename(request.name());
        }
        company.applyProfileFields(
                request.domain(),
                request.industry(),
                request.companySize(),
                request.headquarters(),
                request.officeLocations() == null ? null : mapper.toJsonList(request.officeLocations()),
                request.technologyStack() == null ? null : mapper.toJsonList(request.technologyStack()),
                request.hiringTrends() == null ? null : mapper.toJsonList(request.hiringTrends()),
                request.hiringStatus(),
                request.salaryMin(),
                request.salaryMax(),
                request.salaryCurrency(),
                request.benefits() == null ? null : mapper.toJsonList(request.benefits()),
                request.workModel(),
                request.visaSponsorship(),
                request.interviewDifficulty(),
                request.interviewProcess() == null ? null : mapper.toJsonList(request.interviewProcess()),
                request.cultureNotes(),
                request.cultureThemes() == null ? null : mapper.toJsonList(request.cultureThemes()),
                request.websiteUrl(),
                request.description(),
                request.userNotesSummary());
        CompanyProfile saved = repository.save(company);
        boolean watched = repository.isOnWatchlist(principal.getTenantId(), principal.getUserId(), companyId);
        return mapper.toResponse(saved, watched);
    }

    @Transactional
    public void delete(UserPrincipal principal, UUID companyId) {
        CompanyProfile company = requireOwnedCompany(principal, companyId);
        company.softDelete();
        repository.save(company);
    }

    @Transactional
    public AiInsightsResponse generateInsights(UserPrincipal principal, UUID companyId) {
        CompanyProfile company = requireOwnedCompany(principal, companyId);
        var result = aiPort.generateInsights(company, mapper.toContextJson(company));
        company.applyAiInsights(
                result.summary().orElse(null),
                result.riskAssessment().orElse(null),
                result.hiringInsights().orElse(null),
                result.confidence(),
                result.providerId(),
                result.promptName(),
                result.promptVersion());
        repository.save(company);
        repository.saveAudit(new CompanyAiAuditEntry(
                UUID.randomUUID(),
                company.getId(),
                principal.getTenantId(),
                "company.insights",
                result.providerId(),
                result.promptName(),
                result.promptVersion(),
                result.requestId(),
                result.tokensUsed(),
                result.auditDetail()));
        return mapper.toInsights(company);
    }

    @Transactional(readOnly = true)
    public AiInsightsResponse getInsights(UserPrincipal principal, UUID companyId) {
        return mapper.toInsights(requireCompany(principal, companyId));
    }

    @Transactional
    public NoteResponse addNote(UserPrincipal principal, UUID companyId, CreateNoteRequest request) {
        requireOwnedCompany(principal, companyId);
        CompanyNote note = new CompanyNote(
                UUID.randomUUID(),
                principal.getTenantId(),
                companyId,
                principal.getUserId(),
                request.body());
        return mapper.toNote(repository.saveNote(note));
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> listNotes(UserPrincipal principal, UUID companyId) {
        requireCompany(principal, companyId);
        return repository.listNotes(principal.getTenantId(), companyId).stream()
                .map(mapper::toNote)
                .toList();
    }

    @Transactional
    public void deleteNote(UserPrincipal principal, UUID companyId, UUID noteId) {
        requireOwnedCompany(principal, companyId);
        CompanyNote note = repository
                .findNote(principal.getTenantId(), companyId, noteId)
                .orElseThrow(() -> ApiException.notFound("Note not found: " + noteId));
        note.softDelete();
        repository.saveNote(note);
    }

    @Transactional
    public CompanyResponse addToWatchlist(UserPrincipal principal, UUID companyId) {
        requireCompany(principal, companyId);
        if (!repository.isOnWatchlist(principal.getTenantId(), principal.getUserId(), companyId)) {
            repository.saveWatchlist(new CompanyWatchlistEntry(
                    UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), companyId));
        }
        return get(principal, companyId);
    }

    @Transactional
    public void removeFromWatchlist(UserPrincipal principal, UUID companyId) {
        repository.deleteWatchlist(principal.getTenantId(), principal.getUserId(), companyId);
    }

    @Transactional(readOnly = true)
    public List<CompanySummaryResponse> listWatchlist(UserPrincipal principal) {
        List<CompanySummaryResponse> out = new ArrayList<>();
        for (CompanyWatchlistEntry e : repository.listWatchlist(principal.getTenantId(), principal.getUserId())) {
            repository.findById(principal.getTenantId(), e.getCompanyId()).ifPresent(c -> {
                if (!c.isDeleted()) {
                    out.add(mapper.toSummary(c, true));
                }
            });
        }
        return out;
    }

    @Transactional
    public LinkJobResponse linkJob(UserPrincipal principal, UUID companyId, UUID jobId) {
        requireOwnedCompany(principal, companyId);
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), jobId)
                .orElseThrow(() -> ApiException.notFound("Job not found: " + jobId));
        if (repository.findJobLink(principal.getTenantId(), companyId, jobId).isEmpty()) {
            repository.saveJobLink(new CompanyJobLink(
                    UUID.randomUUID(), principal.getTenantId(), companyId, jobId, principal.getUserId()));
        }
        CompanyJobLink link = repository
                .findJobLink(principal.getTenantId(), companyId, jobId)
                .orElseThrow();
        return new LinkJobResponse(companyId, jobId, job.title(), link.getCreatedAt());
    }

    @Transactional
    public void unlinkJob(UserPrincipal principal, UUID companyId, UUID jobId) {
        requireOwnedCompany(principal, companyId);
        repository.deleteJobLink(principal.getTenantId(), companyId, jobId);
    }

    @Transactional(readOnly = true)
    public List<LinkJobResponse> listJobLinks(UserPrincipal principal, UUID companyId) {
        requireCompany(principal, companyId);
        List<LinkJobResponse> out = new ArrayList<>();
        for (CompanyJobLink link : repository.listJobLinks(principal.getTenantId(), companyId)) {
            String title = jobQueryPort
                    .findJob(principal.getTenantId(), link.getJobId())
                    .map(JobSnapshot::title)
                    .orElse(null);
            out.add(new LinkJobResponse(companyId, link.getJobId(), title, link.getCreatedAt()));
        }
        return out;
    }

    @Transactional
    public LinkApplicationResponse linkApplication(UserPrincipal principal, UUID companyId, UUID applicationId) {
        requireOwnedCompany(principal, companyId);
        var app = applicationQueryPort
                .findApplication(principal, applicationId)
                .orElseThrow(() -> ApiException.notFound("Application not found: " + applicationId));
        if (repository
                .findApplicationLink(principal.getTenantId(), companyId, applicationId)
                .isEmpty()) {
            repository.saveApplicationLink(new CompanyApplicationLink(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    companyId,
                    applicationId,
                    principal.getUserId()));
        }
        // Optional profile presence check (ACL) — ensures profile BC is reachable for linked apps
        if (app.profileId() != null) {
            profileQueryPort.findProfile(principal, app.profileId());
        }
        CompanyApplicationLink link = repository
                .findApplicationLink(principal.getTenantId(), companyId, applicationId)
                .orElseThrow();
        return new LinkApplicationResponse(
                companyId, applicationId, app.jobId(), app.status(), link.getCreatedAt());
    }

    @Transactional
    public void unlinkApplication(UserPrincipal principal, UUID companyId, UUID applicationId) {
        requireOwnedCompany(principal, companyId);
        repository.deleteApplicationLink(principal.getTenantId(), companyId, applicationId);
    }

    @Transactional(readOnly = true)
    public List<LinkApplicationResponse> listApplicationLinks(UserPrincipal principal, UUID companyId) {
        requireCompany(principal, companyId);
        List<LinkApplicationResponse> out = new ArrayList<>();
        for (CompanyApplicationLink link : repository.listApplicationLinks(principal.getTenantId(), companyId)) {
            var app = applicationQueryPort.findApplication(principal, link.getApplicationId());
            out.add(new LinkApplicationResponse(
                    companyId,
                    link.getApplicationId(),
                    app.map(a -> a.jobId()).orElse(null),
                    app.map(a -> a.status()).orElse(null),
                    link.getCreatedAt()));
        }
        return out;
    }

    private CompanyProfile requireCompany(UserPrincipal principal, UUID companyId) {
        CompanyProfile company = repository
                .findById(principal.getTenantId(), companyId)
                .orElseThrow(() -> ApiException.notFound("Company not found: " + companyId));
        company.assertBelongsTo(principal.getTenantId());
        return company;
    }

    private CompanyProfile requireOwnedCompany(UserPrincipal principal, UUID companyId) {
        CompanyProfile company = requireCompany(principal, companyId);
        company.assertOwnedBy(principal.getUserId());
        return company;
    }
}
