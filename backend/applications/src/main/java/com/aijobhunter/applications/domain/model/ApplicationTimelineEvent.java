package com.aijobhunter.applications.domain.model;

import com.aijobhunter.applications.domain.ApplicationStage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Audit entity capturing stage history (part of the Application aggregate boundary for persistence).
 */
@Entity
@Table(name = "application_events")
public class ApplicationTimelineEvent {

    @Id
    private UUID id;

    @Column(name = "application_id", nullable = false)
    private UUID applicationId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "actor_user_id", nullable = false)
    private UUID actorUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_stage", length = 32)
    private ApplicationStage fromStage;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_stage", nullable = false, length = 32)
    private ApplicationStage toStage;

    @Column(columnDefinition = "text")
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ApplicationTimelineEvent() {
    }

    public ApplicationTimelineEvent(
            UUID id,
            UUID applicationId,
            UUID tenantId,
            UUID actorUserId,
            ApplicationStage fromStage,
            ApplicationStage toStage,
            String note) {
        this.id = id;
        this.applicationId = applicationId;
        this.tenantId = tenantId;
        this.actorUserId = actorUserId;
        this.fromStage = fromStage;
        this.toStage = toStage;
        this.note = note;
        this.createdAt = Instant.now();
    }

    public static ApplicationTimelineEvent ofCreated(JobApplication application) {
        return new ApplicationTimelineEvent(
                UUID.randomUUID(),
                application.getId(),
                application.getTenantId(),
                application.getUserId(),
                null,
                ApplicationStage.SAVED,
                "Application created");
    }

    public static ApplicationTimelineEvent ofTransition(
            JobApplication application, ApplicationStage from, ApplicationStage to, UUID actor, String note) {
        return new ApplicationTimelineEvent(
                UUID.randomUUID(),
                application.getId(),
                application.getTenantId(),
                actor,
                from,
                to,
                note);
    }

    public UUID getId() {
        return id;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public ApplicationStage getFromStage() {
        return fromStage;
    }

    public ApplicationStage getToStage() {
        return toStage;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getActorUserId() {
        return actorUserId;
    }
}
