package com.aijobhunter.recruiterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "RiFollowUpReminder")
@Table(name = "ri_follow_ups")
public class FollowUpReminder extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "recruiter_id", nullable = false)
    private UUID recruiterId;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @Column(name = "reminder_at")
    private Instant reminderAt;

    @Column(columnDefinition = "text")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private FollowUpStatus status;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected FollowUpReminder() {
    }

    public FollowUpReminder(
            UUID id,
            UUID tenantId,
            UUID recruiterId,
            UUID ownerUserId,
            Instant dueAt,
            Instant reminderAt,
            String message) {
        if (dueAt == null) {
            throw ApiException.badRequest("dueAt is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.recruiterId = recruiterId;
        this.ownerUserId = ownerUserId;
        this.dueAt = dueAt;
        this.reminderAt = reminderAt;
        this.message = message;
        this.status = FollowUpStatus.OPEN;
    }

    public void complete() {
        if (status != FollowUpStatus.OPEN) {
            throw ApiException.badRequest("Only OPEN follow-ups can be completed");
        }
        this.status = FollowUpStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public void cancel() {
        if (status != FollowUpStatus.OPEN) {
            throw ApiException.badRequest("Only OPEN follow-ups can be cancelled");
        }
        this.status = FollowUpStatus.CANCELLED;
    }

    public void reschedule(Instant dueAt, Instant reminderAt) {
        if (status != FollowUpStatus.OPEN) {
            throw ApiException.badRequest("Only OPEN follow-ups can be rescheduled");
        }
        if (dueAt == null) {
            throw ApiException.badRequest("dueAt is required");
        }
        this.dueAt = dueAt;
        if (reminderAt != null) {
            this.reminderAt = reminderAt;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getRecruiterId() {
        return recruiterId;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getReminderAt() {
        return reminderAt;
    }

    public String getMessage() {
        return message;
    }

    public FollowUpStatus getStatus() {
        return status;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
