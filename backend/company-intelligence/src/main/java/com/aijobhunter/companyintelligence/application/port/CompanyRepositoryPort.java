package com.aijobhunter.companyintelligence.application.port;

import com.aijobhunter.companyintelligence.domain.model.CompanyAiAuditEntry;
import com.aijobhunter.companyintelligence.domain.model.CompanyApplicationLink;
import com.aijobhunter.companyintelligence.domain.model.CompanyJobLink;
import com.aijobhunter.companyintelligence.domain.model.CompanyNote;
import com.aijobhunter.companyintelligence.domain.model.CompanyProfile;
import com.aijobhunter.companyintelligence.domain.model.CompanyWatchlistEntry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyRepositoryPort {

    CompanyProfile save(CompanyProfile company);

    Optional<CompanyProfile> findById(UUID tenantId, UUID companyId);

    List<CompanyProfile> listByOwner(UUID tenantId, UUID ownerUserId);

    List<CompanyProfile> search(UUID tenantId, UUID ownerUserId, String query);

    CompanyNote saveNote(CompanyNote note);

    Optional<CompanyNote> findNote(UUID tenantId, UUID companyId, UUID noteId);

    List<CompanyNote> listNotes(UUID tenantId, UUID companyId);

    CompanyWatchlistEntry saveWatchlist(CompanyWatchlistEntry entry);

    void deleteWatchlist(UUID tenantId, UUID ownerUserId, UUID companyId);

    boolean isOnWatchlist(UUID tenantId, UUID ownerUserId, UUID companyId);

    List<CompanyWatchlistEntry> listWatchlist(UUID tenantId, UUID ownerUserId);

    CompanyJobLink saveJobLink(CompanyJobLink link);

    void deleteJobLink(UUID tenantId, UUID companyId, UUID jobId);

    List<CompanyJobLink> listJobLinks(UUID tenantId, UUID companyId);

    Optional<CompanyJobLink> findJobLink(UUID tenantId, UUID companyId, UUID jobId);

    CompanyApplicationLink saveApplicationLink(CompanyApplicationLink link);

    void deleteApplicationLink(UUID tenantId, UUID companyId, UUID applicationId);

    List<CompanyApplicationLink> listApplicationLinks(UUID tenantId, UUID companyId);

    Optional<CompanyApplicationLink> findApplicationLink(UUID tenantId, UUID companyId, UUID applicationId);

    void saveAudit(CompanyAiAuditEntry entry);
}
