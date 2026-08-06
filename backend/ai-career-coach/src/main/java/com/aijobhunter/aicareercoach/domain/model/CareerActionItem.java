package com.aijobhunter.aicareercoach.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "CcCareerActionItem")
@Table(name = "cc_action_items")
public class CareerActionItem extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "milestone_id")
    private UUID milestoneId;

    @Column(name = "recommendation_id")
    private UUID recommendationId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ActionItemStatus status;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(nullable = false)
    private int ordinal;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CareerActionItem() {
    }

    public CareerActionItem(UUID id, UUID tenantId, UUID workspaceId, String title, int ordinal) {
        if (tenantId == null || workspaceId == null) {
            throw new IllegalArgumentException("tenantId and workspaceId are required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.title = title.trim();
        this.ordinal = Math.max(0, ordinal);
        this.status = ActionItemStatus.TODO;
    }

    public void linkMilestone(UUID milestoneId) {
        this.milestoneId = milestoneId;
    }

    public void linkRecommendation(UUID recommendationId) {
        this.recommendationId = recommendationId;
    }

    public void updateDetails(String title, String description, Instant dueAt) {
        if (title != null) {
            if (title.isBlank()) {
                throw ApiException.badRequest("title is required");
            }
            this.title = title.trim();
        }
        if (description != null) {
            this.description = description;
        }
        if (dueAt != null) {
            this.dueAt = dueAt;
        }
    }

    public void start() {
        if (status == ActionItemStatus.DONE || status == ActionItemStatus.CANCELLED) {
            throw ApiException.badRequest("Cannot start a closed action item");
        }
        this.status = ActionItemStatus.IN_PROGRESS;
    }

    public void complete() {
        this.status = ActionItemStatus.DONE;
        this.completedAt = Instant.now();
    }

    public void cancel() {
        this.status = ActionItemStatus.CANCELLED;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getMilestoneId() {
        return milestoneId;
    }

    public UUID getRecommendationId() {
        return recommendationId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ActionItemStatus getStatus() {
        return status;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public int getOrdinal() {
        return ordinal;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
