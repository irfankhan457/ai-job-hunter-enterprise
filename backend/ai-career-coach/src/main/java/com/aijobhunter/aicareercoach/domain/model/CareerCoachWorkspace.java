package com.aijobhunter.aicareercoach.domain.model;

import com.aijobhunter.aicareercoach.domain.event.CareerWorkspaceCreated;
import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

/**
 * Aggregate root for an AI Career Coach workspace (tenant + owner scoped).
 */
@Entity(name = "CcCareerCoachWorkspace")
@Table(name = "cc_workspaces")
public class CareerCoachWorkspace extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "profile_id")
    private UUID profileId;

    @Column(nullable = false, length = 300)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CoachWorkspaceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private CareerHorizon horizon;

    @Column(name = "target_roles_json", columnDefinition = "text")
    private String targetRolesJson;

    @Column(name = "preferences_json", columnDefinition = "text")
    private String preferencesJson;

    @Column(name = "insights_json", columnDefinition = "text")
    private String insightsJson;

    @Column(name = "overall_progress_pct", nullable = false)
    private double overallProgressPct;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CareerCoachWorkspace() {
    }

    public CareerCoachWorkspace(UUID id, UUID tenantId, UUID ownerUserId, String title) {
        if (tenantId == null || ownerUserId == null) {
            throw new IllegalArgumentException("tenantId and ownerUserId are required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.title = title.trim();
        this.status = CoachWorkspaceStatus.DRAFT;
        this.horizon = CareerHorizon.OPEN;
        this.overallProgressPct = 0;
        registerEvent(new CareerWorkspaceCreated(this.id, tenantId, ownerUserId));
    }

    public void assertOwnedBy(UUID userId) {
        if (ownerUserId == null || !ownerUserId.equals(userId)) {
            throw ApiException.forbidden("Not allowed to modify this career coach workspace");
        }
    }

    public void rename(String title) {
        assertNotArchived();
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("title is required");
        }
        this.title = title.trim();
    }

    public void linkProfile(UUID profileId) {
        assertNotArchived();
        this.profileId = profileId;
    }

    public void updateHorizon(CareerHorizon horizon) {
        assertNotArchived();
        if (horizon != null) {
            this.horizon = horizon;
        }
    }

    public void updateTargetRolesJson(String targetRolesJson) {
        assertNotArchived();
        this.targetRolesJson = targetRolesJson;
    }

    public void updatePreferencesJson(String preferencesJson) {
        assertNotArchived();
        this.preferencesJson = preferencesJson;
    }

    public void updateInsightsJson(String insightsJson) {
        assertNotArchived();
        this.insightsJson = insightsJson;
    }

    public void activate() {
        assertNotArchived();
        this.status = CoachWorkspaceStatus.ACTIVE;
    }

    public void pause() {
        assertNotArchived();
        this.status = CoachWorkspaceStatus.PAUSED;
    }

    public void complete() {
        assertNotArchived();
        this.status = CoachWorkspaceStatus.COMPLETED;
    }

    public void archive() {
        this.status = CoachWorkspaceStatus.ARCHIVED;
        softDelete();
    }

    public void updateOverallProgress(double pct) {
        assertNotArchived();
        if (pct < 0 || pct > 100) {
            throw ApiException.badRequest("overallProgressPct must be between 0 and 100");
        }
        this.overallProgressPct = pct;
    }

    private void assertNotArchived() {
        if (status == CoachWorkspaceStatus.ARCHIVED || isDeleted()) {
            throw ApiException.badRequest("Workspace is archived");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public String getTitle() {
        return title;
    }

    public CoachWorkspaceStatus getStatus() {
        return status;
    }

    public CareerHorizon getHorizon() {
        return horizon;
    }

    public String getTargetRolesJson() {
        return targetRolesJson;
    }

    public String getPreferencesJson() {
        return preferencesJson;
    }

    public String getInsightsJson() {
        return insightsJson;
    }

    public double getOverallProgressPct() {
        return overallProgressPct;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
