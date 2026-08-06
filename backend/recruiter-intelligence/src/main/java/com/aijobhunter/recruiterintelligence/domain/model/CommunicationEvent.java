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

@Entity(name = "RiCommunicationEvent")
@Table(name = "ri_communications")
public class CommunicationEvent extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "recruiter_id", nullable = false)
    private UUID recruiterId;

    @Column(name = "author_user_id", nullable = false)
    private UUID authorUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CommunicationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private CommunicationDirection direction;

    @Column(length = 500)
    private String subject;

    @Column(columnDefinition = "text")
    private String body;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "application_id")
    private UUID applicationId;

    protected CommunicationEvent() {
    }

    public CommunicationEvent(
            UUID id,
            UUID tenantId,
            UUID recruiterId,
            UUID authorUserId,
            CommunicationChannel channel,
            CommunicationDirection direction,
            String subject,
            String body,
            Instant occurredAt,
            UUID applicationId) {
        if (channel == null || direction == null) {
            throw ApiException.badRequest("channel and direction are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.recruiterId = recruiterId;
        this.authorUserId = authorUserId;
        this.channel = channel;
        this.direction = direction;
        this.subject = subject;
        this.body = body;
        this.occurredAt = occurredAt == null ? Instant.now() : occurredAt;
        this.applicationId = applicationId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRecruiterId() {
        return recruiterId;
    }

    public UUID getAuthorUserId() {
        return authorUserId;
    }

    public CommunicationChannel getChannel() {
        return channel;
    }

    public CommunicationDirection getDirection() {
        return direction;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public UUID getApplicationId() {
        return applicationId;
    }
}
