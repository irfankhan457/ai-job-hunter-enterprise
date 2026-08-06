package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.application.port.RecruiterRepositoryPort;
import com.aijobhunter.recruiterintelligence.domain.model.CommunicationEvent;
import com.aijobhunter.recruiterintelligence.domain.model.FavoriteRecruiter;
import com.aijobhunter.recruiterintelligence.domain.model.FollowUpReminder;
import com.aijobhunter.recruiterintelligence.domain.model.FollowUpStatus;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterAiAuditEntry;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterApplicationLink;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterContact;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterNote;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class RecruiterRepositoryAdapter implements RecruiterRepositoryPort {

    private final SpringDataRecruiterRepository recruiters;
    private final SpringDataRecruiterNoteRepository notes;
    private final SpringDataCommunicationRepository communications;
    private final SpringDataFollowUpRepository followUps;
    private final SpringDataFavoriteRepository favorites;
    private final SpringDataRecruiterApplicationLinkRepository applicationLinks;
    private final SpringDataRecruiterAiAuditRepository audits;

    public RecruiterRepositoryAdapter(
            SpringDataRecruiterRepository recruiters,
            SpringDataRecruiterNoteRepository notes,
            SpringDataCommunicationRepository communications,
            SpringDataFollowUpRepository followUps,
            SpringDataFavoriteRepository favorites,
            SpringDataRecruiterApplicationLinkRepository applicationLinks,
            SpringDataRecruiterAiAuditRepository audits) {
        this.recruiters = recruiters;
        this.notes = notes;
        this.communications = communications;
        this.followUps = followUps;
        this.favorites = favorites;
        this.applicationLinks = applicationLinks;
        this.audits = audits;
    }

    @Override
    public RecruiterContact save(RecruiterContact contact) {
        return recruiters.save(contact);
    }

    @Override
    public Optional<RecruiterContact> findById(UUID tenantId, UUID recruiterId) {
        return recruiters.findByIdAndTenantIdAndDeletedAtIsNull(recruiterId, tenantId);
    }

    @Override
    public List<RecruiterContact> listByOwner(UUID tenantId, UUID ownerUserId) {
        return recruiters.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(tenantId, ownerUserId);
    }

    @Override
    public List<RecruiterContact> search(UUID tenantId, UUID ownerUserId, String query) {
        return recruiters.search(tenantId, ownerUserId, query);
    }

    @Override
    public Optional<RecruiterContact> findByEmailNorm(UUID tenantId, UUID ownerUserId, String emailNorm) {
        return recruiters.findByTenantIdAndOwnerUserIdAndEmailNormAndDeletedAtIsNull(
                tenantId, ownerUserId, emailNorm);
    }

    @Override
    public long countByOwner(UUID tenantId, UUID ownerUserId) {
        return recruiters.countByTenantIdAndOwnerUserIdAndDeletedAtIsNull(tenantId, ownerUserId);
    }

    @Override
    public long countByOwnerAndStatus(UUID tenantId, UUID ownerUserId, RecruiterStatus status) {
        return recruiters.countByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNull(tenantId, ownerUserId, status);
    }

    @Override
    public long countFavorites(UUID tenantId, UUID ownerUserId) {
        return favorites.countByTenantIdAndOwnerUserId(tenantId, ownerUserId);
    }

    @Override
    public long countOpenFollowUps(UUID tenantId, UUID ownerUserId) {
        return followUps.countByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNull(
                tenantId, ownerUserId, FollowUpStatus.OPEN);
    }

    @Override
    public Double averageRelationshipScore(UUID tenantId, UUID ownerUserId) {
        return recruiters.averageRelationshipScore(tenantId, ownerUserId);
    }

    @Override
    public RecruiterNote saveNote(RecruiterNote note) {
        return notes.save(note);
    }

    @Override
    public Optional<RecruiterNote> findNote(UUID tenantId, UUID recruiterId, UUID noteId) {
        return notes.findByIdAndTenantIdAndRecruiterIdAndDeletedAtIsNull(noteId, tenantId, recruiterId);
    }

    @Override
    public List<RecruiterNote> listNotes(UUID tenantId, UUID recruiterId) {
        return notes.findByTenantIdAndRecruiterIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId, recruiterId);
    }

    @Override
    public CommunicationEvent saveCommunication(CommunicationEvent event) {
        return communications.save(event);
    }

    @Override
    public List<CommunicationEvent> listCommunications(UUID tenantId, UUID recruiterId) {
        return communications.findByTenantIdAndRecruiterIdAndDeletedAtIsNullOrderByOccurredAtDesc(
                tenantId, recruiterId);
    }

    @Override
    public long countCommunications(UUID tenantId, UUID recruiterId) {
        return communications.countByTenantIdAndRecruiterIdAndDeletedAtIsNull(tenantId, recruiterId);
    }

    @Override
    public FollowUpReminder saveFollowUp(FollowUpReminder reminder) {
        return followUps.save(reminder);
    }

    @Override
    public Optional<FollowUpReminder> findFollowUp(UUID tenantId, UUID recruiterId, UUID followUpId) {
        return followUps.findByIdAndTenantIdAndRecruiterIdAndDeletedAtIsNull(followUpId, tenantId, recruiterId);
    }

    @Override
    public List<FollowUpReminder> listFollowUps(UUID tenantId, UUID recruiterId) {
        return followUps.findByTenantIdAndRecruiterIdAndDeletedAtIsNullOrderByDueAtAsc(tenantId, recruiterId);
    }

    @Override
    public List<FollowUpReminder> listOpenFollowUpsByOwner(UUID tenantId, UUID ownerUserId) {
        return followUps.findByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNullOrderByDueAtAsc(
                tenantId, ownerUserId, FollowUpStatus.OPEN);
    }

    @Override
    public FavoriteRecruiter saveFavorite(FavoriteRecruiter favorite) {
        return favorites.save(favorite);
    }

    @Override
    public void deleteFavorite(UUID tenantId, UUID ownerUserId, UUID recruiterId) {
        favorites.deleteByTenantIdAndOwnerUserIdAndRecruiterId(tenantId, ownerUserId, recruiterId);
    }

    @Override
    public boolean isFavorite(UUID tenantId, UUID ownerUserId, UUID recruiterId) {
        return favorites.existsByTenantIdAndOwnerUserIdAndRecruiterId(tenantId, ownerUserId, recruiterId);
    }

    @Override
    public List<FavoriteRecruiter> listFavorites(UUID tenantId, UUID ownerUserId) {
        return favorites.findByTenantIdAndOwnerUserIdOrderByCreatedAtDesc(tenantId, ownerUserId);
    }

    @Override
    public RecruiterApplicationLink saveApplicationLink(RecruiterApplicationLink link) {
        return applicationLinks.save(link);
    }

    @Override
    public void deleteApplicationLink(UUID tenantId, UUID recruiterId, UUID applicationId) {
        applicationLinks.deleteByTenantIdAndRecruiterIdAndApplicationId(tenantId, recruiterId, applicationId);
    }

    @Override
    public List<RecruiterApplicationLink> listApplicationLinks(UUID tenantId, UUID recruiterId) {
        return applicationLinks.findByTenantIdAndRecruiterIdOrderByCreatedAtDesc(tenantId, recruiterId);
    }

    @Override
    public Optional<RecruiterApplicationLink> findApplicationLink(
            UUID tenantId, UUID recruiterId, UUID applicationId) {
        return applicationLinks.findByTenantIdAndRecruiterIdAndApplicationId(tenantId, recruiterId, applicationId);
    }

    @Override
    public void saveAudit(RecruiterAiAuditEntry entry) {
        audits.save(entry);
    }
}
