package com.aijobhunter.applicationmanagement.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "am_activity")
public class ActivityEntry {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "application_id", nullable = false)
    private UUID applicationId;

    @Column(name = "activity_type", nullable = false, length = 64)
    private String activityType;

    @Column(nullable = false, columnDefinition = "text")
    private String summary;

    @Column(name = "payload_json", columnDefinition = "text")
    private String payloadJson;

    @Column(name = "actor_user_id")
    private UUID actorUserId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ActivityEntry() {
    }

    public ActivityEntry(
            UUID id,
            UUID tenantId,
            UUID applicationId,
            String activityType,
            String summary,
            String payloadJson,
            UUID actorUserId) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.applicationId = applicationId;
        this.activityType = activityType;
        this.summary = summary;
        this.payloadJson = payloadJson;
        this.actorUserId = actorUserId;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getActivityType() {
        return activityType;
    }

    public String getSummary() {
        return summary;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public UUID getActorUserId() {
        return actorUserId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
