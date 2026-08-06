package com.aijobhunter.recruiterintelligence.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.AiInsightsResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.AnalyticsResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CommunicationResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateCommunicationRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateFollowUpRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateNoteRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateRecruiterRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.FollowUpResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.LinkApplicationResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.NoteResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.RecruiterResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.RecruiterSummaryResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.UpdateFollowUpRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.UpdateRecruiterRequest;
import com.aijobhunter.recruiterintelligence.application.mapper.RecruiterIntelligenceMapper;
import com.aijobhunter.recruiterintelligence.application.port.ApplicationQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.CompanyQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.CompanySnapshot;
import com.aijobhunter.recruiterintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.RecruiterIntelligenceAIPort;
import com.aijobhunter.recruiterintelligence.application.port.RecruiterRepositoryPort;
import com.aijobhunter.recruiterintelligence.domain.model.CommunicationEvent;
import com.aijobhunter.recruiterintelligence.domain.model.FavoriteRecruiter;
import com.aijobhunter.recruiterintelligence.domain.model.FollowUpReminder;
import com.aijobhunter.recruiterintelligence.domain.model.FollowUpStatus;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterAiAuditEntry;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterApplicationLink;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterContact;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterNote;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterPriority;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecruiterIntelligenceApplicationService {

    private final RecruiterRepositoryPort repository;
    private final RecruiterIntelligenceMapper mapper;
    private final RecruiterIntelligenceAIPort aiPort;
    private final CompanyQueryPort companyQueryPort;
    private final ApplicationQueryPort applicationQueryPort;
    private final ProfileQueryPort profileQueryPort;

    public RecruiterIntelligenceApplicationService(
            RecruiterRepositoryPort repository,
            RecruiterIntelligenceMapper mapper,
            RecruiterIntelligenceAIPort aiPort,
            CompanyQueryPort companyQueryPort,
            ApplicationQueryPort applicationQueryPort,
            ProfileQueryPort profileQueryPort) {
        this.repository = repository;
        this.mapper = mapper;
        this.aiPort = aiPort;
        this.companyQueryPort = companyQueryPort;
        this.applicationQueryPort = applicationQueryPort;
        this.profileQueryPort = profileQueryPort;
    }

    @Transactional
    public RecruiterResponse create(UserPrincipal principal, CreateRecruiterRequest request) {
        assertNoEmailDuplicate(principal, request.email(), null);
        RecruiterContact contact = new RecruiterContact(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), request.fullName());
        String companyName = null;
        UUID companyId = request.companyId();
        if (companyId != null) {
            CompanySnapshot company = companyQueryPort
                    .findCompany(principal, companyId)
                    .orElseThrow(() -> ApiException.notFound("Company not found: " + companyId));
            companyName = company.name();
        }
        contact.applyContactFields(
                request.email(),
                request.phone(),
                request.linkedinUrl(),
                request.title(),
                companyId,
                companyName,
                request.status() == null ? RecruiterStatus.ACTIVE : request.status(),
                request.priority() == null ? RecruiterPriority.MEDIUM : request.priority(),
                mapper.toJsonList(request.tags()),
                request.relationshipScore(),
                request.rating(),
                request.nextFollowUpAt(),
                request.notesSummary());
        return mapper.toResponse(repository.save(contact), false);
    }

    @Transactional(readOnly = true)
    public RecruiterResponse get(UserPrincipal principal, UUID recruiterId) {
        RecruiterContact contact = requireContact(principal, recruiterId);
        boolean fav = repository.isFavorite(principal.getTenantId(), principal.getUserId(), recruiterId);
        return mapper.toResponse(contact, fav);
    }

    @Transactional(readOnly = true)
    public List<RecruiterSummaryResponse> list(UserPrincipal principal, String query) {
        List<RecruiterContact> list = (query == null || query.isBlank())
                ? repository.listByOwner(principal.getTenantId(), principal.getUserId())
                : repository.search(principal.getTenantId(), principal.getUserId(), query.trim());
        List<RecruiterSummaryResponse> out = new ArrayList<>();
        for (RecruiterContact c : list) {
            boolean fav = repository.isFavorite(principal.getTenantId(), principal.getUserId(), c.getId());
            out.add(mapper.toSummary(c, fav));
        }
        return out;
    }

    @Transactional
    public RecruiterResponse update(UserPrincipal principal, UUID recruiterId, UpdateRecruiterRequest request) {
        RecruiterContact contact = requireOwned(principal, recruiterId);
        if (request.fullName() != null) {
            contact.rename(request.fullName());
        }
        if (request.email() != null) {
            assertNoEmailDuplicate(principal, request.email(), recruiterId);
        }
        UUID companyId = contact.getCompanyId();
        String companyName = contact.getCompanyNameSnapshot();
        if (Boolean.TRUE.equals(request.clearCompany())) {
            contact.clearCompany();
            companyId = null;
            companyName = null;
        } else if (request.companyId() != null) {
            CompanySnapshot company = companyQueryPort
                    .findCompany(principal, request.companyId())
                    .orElseThrow(() -> ApiException.notFound("Company not found: " + request.companyId()));
            companyId = company.id();
            companyName = company.name();
            contact.associateCompany(companyId, companyName);
        }
        contact.applyContactFields(
                request.email(),
                request.phone(),
                request.linkedinUrl(),
                request.title(),
                companyId,
                companyName,
                request.status(),
                request.priority(),
                request.tags() == null ? null : mapper.toJsonList(request.tags()),
                request.relationshipScore(),
                request.rating(),
                request.nextFollowUpAt(),
                request.notesSummary());
        RecruiterContact saved = repository.save(contact);
        boolean fav = repository.isFavorite(principal.getTenantId(), principal.getUserId(), recruiterId);
        return mapper.toResponse(saved, fav);
    }

    @Transactional
    public void delete(UserPrincipal principal, UUID recruiterId) {
        RecruiterContact contact = requireOwned(principal, recruiterId);
        contact.softDelete();
        repository.save(contact);
    }

    @Transactional
    public RecruiterResponse associateCompany(UserPrincipal principal, UUID recruiterId, UUID companyId) {
        RecruiterContact contact = requireOwned(principal, recruiterId);
        CompanySnapshot company = companyQueryPort
                .findCompany(principal, companyId)
                .orElseThrow(() -> ApiException.notFound("Company not found: " + companyId));
        contact.associateCompany(company.id(), company.name());
        RecruiterContact saved = repository.save(contact);
        boolean fav = repository.isFavorite(principal.getTenantId(), principal.getUserId(), recruiterId);
        return mapper.toResponse(saved, fav);
    }

    @Transactional
    public AiInsightsResponse generateInsights(UserPrincipal principal, UUID recruiterId) {
        RecruiterContact contact = requireOwned(principal, recruiterId);
        var result = aiPort.generateInsights(contact, mapper.toContextJson(contact));
        contact.applyAiInsights(
                result.summary().orElse(null),
                result.communicationInsights().orElse(null),
                result.confidence(),
                result.providerId(),
                result.promptName(),
                result.promptVersion());
        repository.save(contact);
        repository.saveAudit(new RecruiterAiAuditEntry(
                UUID.randomUUID(),
                contact.getId(),
                principal.getTenantId(),
                "recruiter.insights",
                result.providerId(),
                result.promptName(),
                result.promptVersion(),
                result.requestId(),
                result.tokensUsed(),
                result.auditDetail()));
        return mapper.toInsights(contact);
    }

    @Transactional(readOnly = true)
    public AiInsightsResponse getInsights(UserPrincipal principal, UUID recruiterId) {
        return mapper.toInsights(requireContact(principal, recruiterId));
    }

    @Transactional
    public NoteResponse addNote(UserPrincipal principal, UUID recruiterId, CreateNoteRequest request) {
        requireOwned(principal, recruiterId);
        RecruiterNote note = new RecruiterNote(
                UUID.randomUUID(),
                principal.getTenantId(),
                recruiterId,
                principal.getUserId(),
                request.body());
        return mapper.toNote(repository.saveNote(note));
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> listNotes(UserPrincipal principal, UUID recruiterId) {
        requireContact(principal, recruiterId);
        return repository.listNotes(principal.getTenantId(), recruiterId).stream()
                .map(mapper::toNote)
                .toList();
    }

    @Transactional
    public void deleteNote(UserPrincipal principal, UUID recruiterId, UUID noteId) {
        requireOwned(principal, recruiterId);
        RecruiterNote note = repository
                .findNote(principal.getTenantId(), recruiterId, noteId)
                .orElseThrow(() -> ApiException.notFound("Note not found: " + noteId));
        note.softDelete();
        repository.saveNote(note);
    }

    @Transactional
    public CommunicationResponse addCommunication(
            UserPrincipal principal, UUID recruiterId, CreateCommunicationRequest request) {
        RecruiterContact contact = requireOwned(principal, recruiterId);
        if (request.applicationId() != null) {
            applicationQueryPort
                    .findApplication(principal, request.applicationId())
                    .orElseThrow(() -> ApiException.notFound("Application not found: " + request.applicationId()));
        }
        CommunicationEvent event = new CommunicationEvent(
                UUID.randomUUID(),
                principal.getTenantId(),
                recruiterId,
                principal.getUserId(),
                request.channel(),
                request.direction(),
                request.subject(),
                request.body(),
                request.occurredAt(),
                request.applicationId());
        CommunicationEvent saved = repository.saveCommunication(event);
        contact.recordContact(saved.getOccurredAt());
        repository.save(contact);
        return mapper.toCommunication(saved);
    }

    @Transactional(readOnly = true)
    public List<CommunicationResponse> listCommunications(UserPrincipal principal, UUID recruiterId) {
        requireContact(principal, recruiterId);
        return repository.listCommunications(principal.getTenantId(), recruiterId).stream()
                .map(mapper::toCommunication)
                .toList();
    }

    @Transactional
    public FollowUpResponse scheduleFollowUp(
            UserPrincipal principal, UUID recruiterId, CreateFollowUpRequest request) {
        RecruiterContact contact = requireOwned(principal, recruiterId);
        FollowUpReminder reminder = new FollowUpReminder(
                UUID.randomUUID(),
                principal.getTenantId(),
                recruiterId,
                principal.getUserId(),
                request.dueAt(),
                request.reminderAt(),
                request.message());
        FollowUpReminder saved = repository.saveFollowUp(reminder);
        contact.scheduleFollowUp(request.dueAt());
        repository.save(contact);
        return mapper.toFollowUp(saved);
    }

    @Transactional
    public FollowUpResponse updateFollowUp(
            UserPrincipal principal, UUID recruiterId, UUID followUpId, UpdateFollowUpRequest request) {
        requireOwned(principal, recruiterId);
        FollowUpReminder reminder = repository
                .findFollowUp(principal.getTenantId(), recruiterId, followUpId)
                .orElseThrow(() -> ApiException.notFound("Follow-up not found: " + followUpId));
        if (request.status() == FollowUpStatus.COMPLETED) {
            reminder.complete();
        } else if (request.status() == FollowUpStatus.CANCELLED) {
            reminder.cancel();
        } else if (request.dueAt() != null) {
            reminder.reschedule(request.dueAt(), request.reminderAt());
        }
        FollowUpReminder saved = repository.saveFollowUp(reminder);
        if (saved.getStatus() == FollowUpStatus.OPEN) {
            RecruiterContact contact = requireOwned(principal, recruiterId);
            contact.scheduleFollowUp(saved.getDueAt());
            repository.save(contact);
        }
        return mapper.toFollowUp(saved);
    }

    @Transactional(readOnly = true)
    public List<FollowUpResponse> listFollowUps(UserPrincipal principal, UUID recruiterId) {
        requireContact(principal, recruiterId);
        return repository.listFollowUps(principal.getTenantId(), recruiterId).stream()
                .map(mapper::toFollowUp)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FollowUpResponse> listMyOpenFollowUps(UserPrincipal principal) {
        return repository.listOpenFollowUpsByOwner(principal.getTenantId(), principal.getUserId()).stream()
                .map(mapper::toFollowUp)
                .toList();
    }

    @Transactional
    public RecruiterResponse addFavorite(UserPrincipal principal, UUID recruiterId) {
        requireContact(principal, recruiterId);
        if (!repository.isFavorite(principal.getTenantId(), principal.getUserId(), recruiterId)) {
            repository.saveFavorite(new FavoriteRecruiter(
                    UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), recruiterId));
        }
        return get(principal, recruiterId);
    }

    @Transactional
    public void removeFavorite(UserPrincipal principal, UUID recruiterId) {
        repository.deleteFavorite(principal.getTenantId(), principal.getUserId(), recruiterId);
    }

    @Transactional(readOnly = true)
    public List<RecruiterSummaryResponse> listFavorites(UserPrincipal principal) {
        List<RecruiterSummaryResponse> out = new ArrayList<>();
        for (FavoriteRecruiter f : repository.listFavorites(principal.getTenantId(), principal.getUserId())) {
            repository.findById(principal.getTenantId(), f.getRecruiterId()).ifPresent(c -> {
                if (!c.isDeleted()) {
                    out.add(mapper.toSummary(c, true));
                }
            });
        }
        return out;
    }

    @Transactional
    public LinkApplicationResponse linkApplication(
            UserPrincipal principal, UUID recruiterId, UUID applicationId) {
        requireOwned(principal, recruiterId);
        var app = applicationQueryPort
                .findApplication(principal, applicationId)
                .orElseThrow(() -> ApiException.notFound("Application not found: " + applicationId));
        if (app.profileId() != null) {
            profileQueryPort.findProfile(principal, app.profileId());
        }
        if (repository
                .findApplicationLink(principal.getTenantId(), recruiterId, applicationId)
                .isEmpty()) {
            repository.saveApplicationLink(new RecruiterApplicationLink(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    recruiterId,
                    applicationId,
                    principal.getUserId()));
        }
        RecruiterApplicationLink link = repository
                .findApplicationLink(principal.getTenantId(), recruiterId, applicationId)
                .orElseThrow();
        return new LinkApplicationResponse(
                recruiterId, applicationId, app.jobId(), app.status(), link.getCreatedAt());
    }

    @Transactional
    public void unlinkApplication(UserPrincipal principal, UUID recruiterId, UUID applicationId) {
        requireOwned(principal, recruiterId);
        repository.deleteApplicationLink(principal.getTenantId(), recruiterId, applicationId);
    }

    @Transactional(readOnly = true)
    public List<LinkApplicationResponse> listApplicationLinks(UserPrincipal principal, UUID recruiterId) {
        requireContact(principal, recruiterId);
        List<LinkApplicationResponse> out = new ArrayList<>();
        for (RecruiterApplicationLink link :
                repository.listApplicationLinks(principal.getTenantId(), recruiterId)) {
            var app = applicationQueryPort.findApplication(principal, link.getApplicationId());
            out.add(new LinkApplicationResponse(
                    recruiterId,
                    link.getApplicationId(),
                    app.map(a -> a.jobId()).orElse(null),
                    app.map(a -> a.status()).orElse(null),
                    link.getCreatedAt()));
        }
        return out;
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse analytics(UserPrincipal principal) {
        UUID tenantId = principal.getTenantId();
        UUID userId = principal.getUserId();
        long total = repository.countByOwner(tenantId, userId);
        long active = repository.countByOwnerAndStatus(tenantId, userId, RecruiterStatus.ACTIVE);
        long favorites = repository.countFavorites(tenantId, userId);
        long openFollowUps = repository.countOpenFollowUps(tenantId, userId);
        Double avg = repository.averageRelationshipScore(tenantId, userId);
        long comms = 0;
        for (RecruiterContact c : repository.listByOwner(tenantId, userId)) {
            comms += repository.countCommunications(tenantId, c.getId());
        }
        return new AnalyticsResponse(total, active, favorites, openFollowUps, avg == null ? 0 : avg, comms);
    }

    private void assertNoEmailDuplicate(UserPrincipal principal, String email, UUID excludeId) {
        if (email == null || email.isBlank()) {
            return;
        }
        String norm = email.trim().toLowerCase(Locale.ROOT);
        repository
                .findByEmailNorm(principal.getTenantId(), principal.getUserId(), norm)
                .ifPresent(existing -> {
                    if (excludeId == null || !existing.getId().equals(excludeId)) {
                        throw ApiException.conflict("Recruiter already exists with email: " + email);
                    }
                });
    }

    private RecruiterContact requireContact(UserPrincipal principal, UUID recruiterId) {
        RecruiterContact contact = repository
                .findById(principal.getTenantId(), recruiterId)
                .orElseThrow(() -> ApiException.notFound("Recruiter not found: " + recruiterId));
        contact.assertBelongsTo(principal.getTenantId());
        return contact;
    }

    private RecruiterContact requireOwned(UserPrincipal principal, UUID recruiterId) {
        RecruiterContact contact = requireContact(principal, recruiterId);
        contact.assertOwnedBy(principal.getUserId());
        return contact;
    }
}
