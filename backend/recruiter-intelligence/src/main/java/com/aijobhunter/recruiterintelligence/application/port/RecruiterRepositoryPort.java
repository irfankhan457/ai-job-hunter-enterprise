package com.aijobhunter.recruiterintelligence.application.port;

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

public interface RecruiterRepositoryPort {

    RecruiterContact save(RecruiterContact contact);

    Optional<RecruiterContact> findById(UUID tenantId, UUID recruiterId);

    List<RecruiterContact> listByOwner(UUID tenantId, UUID ownerUserId);

    List<RecruiterContact> search(UUID tenantId, UUID ownerUserId, String query);

    Optional<RecruiterContact> findByEmailNorm(UUID tenantId, UUID ownerUserId, String emailNorm);

    long countByOwner(UUID tenantId, UUID ownerUserId);

    long countByOwnerAndStatus(UUID tenantId, UUID ownerUserId, RecruiterStatus status);

    long countFavorites(UUID tenantId, UUID ownerUserId);

    long countOpenFollowUps(UUID tenantId, UUID ownerUserId);

    Double averageRelationshipScore(UUID tenantId, UUID ownerUserId);

    RecruiterNote saveNote(RecruiterNote note);

    Optional<RecruiterNote> findNote(UUID tenantId, UUID recruiterId, UUID noteId);

    List<RecruiterNote> listNotes(UUID tenantId, UUID recruiterId);

    CommunicationEvent saveCommunication(CommunicationEvent event);

    List<CommunicationEvent> listCommunications(UUID tenantId, UUID recruiterId);

    long countCommunications(UUID tenantId, UUID recruiterId);

    FollowUpReminder saveFollowUp(FollowUpReminder reminder);

    Optional<FollowUpReminder> findFollowUp(UUID tenantId, UUID recruiterId, UUID followUpId);

    List<FollowUpReminder> listFollowUps(UUID tenantId, UUID recruiterId);

    List<FollowUpReminder> listOpenFollowUpsByOwner(UUID tenantId, UUID ownerUserId);

    FavoriteRecruiter saveFavorite(FavoriteRecruiter favorite);

    void deleteFavorite(UUID tenantId, UUID ownerUserId, UUID recruiterId);

    boolean isFavorite(UUID tenantId, UUID ownerUserId, UUID recruiterId);

    List<FavoriteRecruiter> listFavorites(UUID tenantId, UUID ownerUserId);

    RecruiterApplicationLink saveApplicationLink(RecruiterApplicationLink link);

    void deleteApplicationLink(UUID tenantId, UUID recruiterId, UUID applicationId);

    List<RecruiterApplicationLink> listApplicationLinks(UUID tenantId, UUID recruiterId);

    Optional<RecruiterApplicationLink> findApplicationLink(UUID tenantId, UUID recruiterId, UUID applicationId);

    void saveAudit(RecruiterAiAuditEntry entry);
}
