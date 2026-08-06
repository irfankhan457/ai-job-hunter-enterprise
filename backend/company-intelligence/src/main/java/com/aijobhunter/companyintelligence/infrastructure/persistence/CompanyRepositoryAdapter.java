package com.aijobhunter.companyintelligence.infrastructure.persistence;

import com.aijobhunter.companyintelligence.application.port.CompanyRepositoryPort;
import com.aijobhunter.companyintelligence.domain.model.CompanyAiAuditEntry;
import com.aijobhunter.companyintelligence.domain.model.CompanyApplicationLink;
import com.aijobhunter.companyintelligence.domain.model.CompanyJobLink;
import com.aijobhunter.companyintelligence.domain.model.CompanyNote;
import com.aijobhunter.companyintelligence.domain.model.CompanyProfile;
import com.aijobhunter.companyintelligence.domain.model.CompanyWatchlistEntry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CompanyRepositoryAdapter implements CompanyRepositoryPort {

    private final SpringDataCompanyRepository companies;
    private final SpringDataCompanyNoteRepository notes;
    private final SpringDataCompanyWatchlistRepository watchlist;
    private final SpringDataCompanyJobLinkRepository jobLinks;
    private final SpringDataCompanyApplicationLinkRepository applicationLinks;
    private final SpringDataCompanyAiAuditRepository audits;

    public CompanyRepositoryAdapter(
            SpringDataCompanyRepository companies,
            SpringDataCompanyNoteRepository notes,
            SpringDataCompanyWatchlistRepository watchlist,
            SpringDataCompanyJobLinkRepository jobLinks,
            SpringDataCompanyApplicationLinkRepository applicationLinks,
            SpringDataCompanyAiAuditRepository audits) {
        this.companies = companies;
        this.notes = notes;
        this.watchlist = watchlist;
        this.jobLinks = jobLinks;
        this.applicationLinks = applicationLinks;
        this.audits = audits;
    }

    @Override
    public CompanyProfile save(CompanyProfile company) {
        return companies.save(company);
    }

    @Override
    public Optional<CompanyProfile> findById(UUID tenantId, UUID companyId) {
        return companies.findByIdAndTenantIdAndDeletedAtIsNull(companyId, tenantId);
    }

    @Override
    public List<CompanyProfile> listByOwner(UUID tenantId, UUID ownerUserId) {
        return companies.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(tenantId, ownerUserId);
    }

    @Override
    public List<CompanyProfile> search(UUID tenantId, UUID ownerUserId, String query) {
        return companies.search(tenantId, ownerUserId, query);
    }

    @Override
    public CompanyNote saveNote(CompanyNote note) {
        return notes.save(note);
    }

    @Override
    public Optional<CompanyNote> findNote(UUID tenantId, UUID companyId, UUID noteId) {
        return notes.findByIdAndTenantIdAndCompanyIdAndDeletedAtIsNull(noteId, tenantId, companyId);
    }

    @Override
    public List<CompanyNote> listNotes(UUID tenantId, UUID companyId) {
        return notes.findByTenantIdAndCompanyIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId, companyId);
    }

    @Override
    public CompanyWatchlistEntry saveWatchlist(CompanyWatchlistEntry entry) {
        return watchlist.save(entry);
    }

    @Override
    public void deleteWatchlist(UUID tenantId, UUID ownerUserId, UUID companyId) {
        watchlist.deleteByTenantIdAndOwnerUserIdAndCompanyId(tenantId, ownerUserId, companyId);
    }

    @Override
    public boolean isOnWatchlist(UUID tenantId, UUID ownerUserId, UUID companyId) {
        return watchlist.existsByTenantIdAndOwnerUserIdAndCompanyId(tenantId, ownerUserId, companyId);
    }

    @Override
    public List<CompanyWatchlistEntry> listWatchlist(UUID tenantId, UUID ownerUserId) {
        return watchlist.findByTenantIdAndOwnerUserIdOrderByCreatedAtDesc(tenantId, ownerUserId);
    }

    @Override
    public CompanyJobLink saveJobLink(CompanyJobLink link) {
        return jobLinks.save(link);
    }

    @Override
    public void deleteJobLink(UUID tenantId, UUID companyId, UUID jobId) {
        jobLinks.deleteByTenantIdAndCompanyIdAndJobId(tenantId, companyId, jobId);
    }

    @Override
    public List<CompanyJobLink> listJobLinks(UUID tenantId, UUID companyId) {
        return jobLinks.findByTenantIdAndCompanyIdOrderByCreatedAtDesc(tenantId, companyId);
    }

    @Override
    public Optional<CompanyJobLink> findJobLink(UUID tenantId, UUID companyId, UUID jobId) {
        return jobLinks.findByTenantIdAndCompanyIdAndJobId(tenantId, companyId, jobId);
    }

    @Override
    public CompanyApplicationLink saveApplicationLink(CompanyApplicationLink link) {
        return applicationLinks.save(link);
    }

    @Override
    public void deleteApplicationLink(UUID tenantId, UUID companyId, UUID applicationId) {
        applicationLinks.deleteByTenantIdAndCompanyIdAndApplicationId(tenantId, companyId, applicationId);
    }

    @Override
    public List<CompanyApplicationLink> listApplicationLinks(UUID tenantId, UUID companyId) {
        return applicationLinks.findByTenantIdAndCompanyIdOrderByCreatedAtDesc(tenantId, companyId);
    }

    @Override
    public Optional<CompanyApplicationLink> findApplicationLink(UUID tenantId, UUID companyId, UUID applicationId) {
        return applicationLinks.findByTenantIdAndCompanyIdAndApplicationId(tenantId, companyId, applicationId);
    }

    @Override
    public void saveAudit(CompanyAiAuditEntry entry) {
        audits.save(entry);
    }
}
