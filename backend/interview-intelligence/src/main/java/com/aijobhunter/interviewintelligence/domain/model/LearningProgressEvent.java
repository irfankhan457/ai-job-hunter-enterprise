package com.aijobhunter.interviewintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "IiLearningProgressEvent")
@Table(name = "ii_learning_progress")
public class LearningProgressEvent {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "learning_item_id")
    private UUID learningItemId;

    @Column(name = "event_type", nullable = false, length = 32)
    private String eventType;

    @Column(name = "detail_json", columnDefinition = "text")
    private String detailJson;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LearningProgressEvent() {
    }

    public LearningProgressEvent(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            UUID learningItemId,
            String eventType,
            String detailJson) {
        if (tenantId == null || workspaceId == null || eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException("tenantId, workspaceId and eventType are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.workspaceId = workspaceId;
        this.learningItemId = learningItemId;
        this.eventType = eventType.trim();
        this.detailJson = detailJson;
        this.createdAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getLearningItemId() {
        return learningItemId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getDetailJson() {
        return detailJson;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
