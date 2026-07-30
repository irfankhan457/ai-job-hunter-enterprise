package com.aijobhunter.applications.domain.model;

import com.aijobhunter.applications.domain.ApplicationStage;
import com.aijobhunter.applications.domain.event.ApplicationCreatedEvent;
import com.aijobhunter.applications.domain.event.ApplicationStageChangedEvent;
import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.ddd.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Application aggregate root (DDD).
 * Enforces stage transition invariants and raises domain events.
 */
@Entity
@Table(name = "applications")
public class JobApplication extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApplicationStage stage = ApplicationStage.SAVED;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "applied_at")
    private Instant appliedAt;

    @Column(name = "resume_document_id")
    private UUID resumeDocumentId;

    @Column(name = "cover_letter_document_id")
    private UUID coverLetterDocumentId;

    protected JobApplication() {
    }

    private JobApplication(
            UUID id, UUID tenantId, UUID profileId, UUID userId, UUID jobId, String notes, String jobTitle, String company) {
        this.id = id;
        setTenantId(tenantId);
        this.profileId = profileId;
        this.userId = userId;
        this.jobId = jobId;
        this.notes = notes;
        this.stage = ApplicationStage.SAVED;
        registerEvent(new ApplicationCreatedEvent(tenantId, id, userId, jobId, jobTitle, company));
    }

    public static JobApplication create(
            UUID tenantId,
            UUID profileId,
            UUID userId,
            UUID jobId,
            String notes,
            String jobTitle,
            String company) {
        if (tenantId == null || profileId == null || userId == null || jobId == null) {
            throw new DomainException("Application requires tenant, profile, user, and job identifiers");
        }
        return new JobApplication(
                UUID.randomUUID(), tenantId, profileId, userId, jobId, notes, jobTitle, company);
    }

    public ApplicationStageChangedEvent transitionTo(
            ApplicationStage target, UUID actorUserId, String note, String jobTitle) {
        if (target == null) {
            throw new DomainException("Target stage is required");
        }
        if (!stage.canTransitionTo(target)) {
            throw new DomainException("Cannot transition application from " + stage + " to " + target);
        }
        ApplicationStage from = this.stage;
        this.stage = target;
        if (target == ApplicationStage.APPLIED && appliedAt == null) {
            appliedAt = Instant.now();
        }
        if (note != null) {
            this.notes = note;
        }
        ApplicationStageChangedEvent event = new ApplicationStageChangedEvent(
                getTenantId(), id, actorUserId, jobId, from, target, jobTitle, note);
        registerEvent(event);
        return event;
    }

    public void updateMaterials(String notes, UUID resumeDocumentId, UUID coverLetterDocumentId) {
        if (notes != null) {
            this.notes = notes;
        }
        if (resumeDocumentId != null) {
            this.resumeDocumentId = resumeDocumentId;
        }
        if (coverLetterDocumentId != null) {
            this.coverLetterDocumentId = coverLetterDocumentId;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getJobId() {
        return jobId;
    }

    public ApplicationStage getStage() {
        return stage;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public UUID getResumeDocumentId() {
        return resumeDocumentId;
    }

    public UUID getCoverLetterDocumentId() {
        return coverLetterDocumentId;
    }
}
