package com.aijobhunter.aicareercoach.domain.model;

import com.aijobhunter.aicareercoach.domain.event.CareerMilestoneCompleted;
import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity(name = "CcCareerMilestone")
@Table(name = "cc_milestones")
public class CareerMilestone extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "roadmap_id", nullable = false)
    private UUID roadmapId;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(nullable = false)
    private int ordinal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MilestoneStatus status;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "est_hours")
    private Integer estHours;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CareerMilestone() {
    }

    public CareerMilestone(
            UUID id, UUID tenantId, UUID roadmapId, UUID workspaceId, String title, int ordinal) {
        if (tenantId == null || roadmapId == null || workspaceId == null) {
            throw new IllegalArgumentException("tenantId, roadmapId and workspaceId are required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.roadmapId = roadmapId;
        this.workspaceId = workspaceId;
        this.title = title.trim();
        this.ordinal = Math.max(0, ordinal);
        this.status = MilestoneStatus.PENDING;
    }

    public void start() {
        if (status == MilestoneStatus.COMPLETED) {
            throw ApiException.badRequest("Milestone already completed");
        }
        this.status = MilestoneStatus.IN_PROGRESS;
    }

    public void complete() {
        if (status == MilestoneStatus.COMPLETED) {
            return;
        }
        this.status = MilestoneStatus.COMPLETED;
        this.completedAt = Instant.now();
        registerEvent(new CareerMilestoneCompleted(workspaceId, id, roadmapId, getTenantId()));
    }

    public void skip() {
        if (status == MilestoneStatus.COMPLETED) {
            throw ApiException.badRequest("Cannot skip a completed milestone");
        }
        this.status = MilestoneStatus.SKIPPED;
    }

    public void updateDetails(String title, String description, LocalDate targetDate, Integer estHours) {
        if (title != null) {
            if (title.isBlank()) {
                throw ApiException.badRequest("title is required");
            }
            this.title = title.trim();
        }
        if (description != null) {
            this.description = description;
        }
        if (targetDate != null) {
            this.targetDate = targetDate;
        }
        if (estHours != null) {
            if (estHours < 0) {
                throw ApiException.badRequest("estHours must be >= 0");
            }
            this.estHours = estHours;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getRoadmapId() {
        return roadmapId;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getOrdinal() {
        return ordinal;
    }

    public MilestoneStatus getStatus() {
        return status;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Integer getEstHours() {
        return estHours;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
