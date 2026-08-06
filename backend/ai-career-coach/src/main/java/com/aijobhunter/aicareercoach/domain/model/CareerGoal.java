package com.aijobhunter.aicareercoach.domain.model;

import com.aijobhunter.aicareercoach.domain.event.CareerGoalUpdated;
import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDate;
import java.util.UUID;

@Entity(name = "CcCareerGoal")
@Table(name = "cc_goals")
public class CareerGoal extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "target_role", length = 200)
    private String targetRole;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private GoalPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private GoalStatus status;

    @Column(name = "success_criteria_json", columnDefinition = "text")
    private String successCriteriaJson;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CareerGoal() {
    }

    public CareerGoal(UUID id, UUID tenantId, UUID workspaceId, String title) {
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
        this.priority = GoalPriority.MEDIUM;
        this.status = GoalStatus.OPEN;
        registerEvent(new CareerGoalUpdated(workspaceId, this.id, tenantId));
    }

    public void update(
            String title,
            String description,
            String targetRole,
            LocalDate targetDate,
            GoalPriority priority,
            GoalStatus status,
            String successCriteriaJson) {
        if (title != null) {
            if (title.isBlank()) {
                throw ApiException.badRequest("title is required");
            }
            this.title = title.trim();
        }
        if (description != null) {
            this.description = description;
        }
        if (targetRole != null) {
            this.targetRole = targetRole.isBlank() ? null : targetRole.trim();
        }
        if (targetDate != null) {
            this.targetDate = targetDate;
        }
        if (priority != null) {
            this.priority = priority;
        }
        if (status != null) {
            this.status = status;
        }
        if (successCriteriaJson != null) {
            this.successCriteriaJson = successCriteriaJson;
        }
        registerEvent(new CareerGoalUpdated(workspaceId, id, getTenantId()));
    }

    public UUID getId() {
        return id;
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

    public String getTargetRole() {
        return targetRole;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public GoalPriority getPriority() {
        return priority;
    }

    public GoalStatus getStatus() {
        return status;
    }

    public String getSuccessCriteriaJson() {
        return successCriteriaJson;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
