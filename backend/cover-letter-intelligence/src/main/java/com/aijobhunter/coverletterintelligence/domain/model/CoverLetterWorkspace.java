package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.coverletterintelligence.domain.event.CoverLetterArchived;
import com.aijobhunter.coverletterintelligence.domain.event.CoverLetterCreated;
import com.aijobhunter.coverletterintelligence.domain.event.CoverLetterUpdated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root for a cover letter workspace (tenant + owner scoped).
 * Scoped to profile + job (+ optional company/application).
 */
@Entity(name = "ClCoverLetterWorkspace")
@Table(name = "cl_workspaces")
public class CoverLetterWorkspace extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "application_id")
    private UUID applicationId;

    @Column(nullable = false, length = 300)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CoverLetterStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Tone tone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Language language;

    @Column(name = "target_length", length = 32)
    private String targetLength;

    @Column(name = "structure_prefs_json", columnDefinition = "text")
    private String structurePrefsJson;

    @Column(name = "active_version_id")
    private UUID activeVersionId;

    @Column(name = "latest_version_number", nullable = false)
    private int latestVersionNumber;

    @Column(name = "final_version_id")
    private UUID finalVersionId;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "approval_reason", columnDefinition = "text")
    private String approvalReason;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CoverLetterWorkspace() {
    }

    public CoverLetterWorkspace(
            UUID id, UUID tenantId, UUID ownerUserId, UUID profileId, UUID jobId, String title) {
        if (tenantId == null || ownerUserId == null) {
            throw new IllegalArgumentException("tenantId and ownerUserId are required");
        }
        if (profileId == null || jobId == null) {
            throw new IllegalArgumentException("profileId and jobId are required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.profileId = profileId;
        this.jobId = jobId;
        this.title = title.trim();
        this.status = CoverLetterStatus.DRAFT;
        this.tone = Tone.PROFESSIONAL;
        this.language = Language.EN;
        this.latestVersionNumber = 0;
        registerEvent(new CoverLetterCreated(this.id, tenantId, ownerUserId));
    }

    public void assertOwnedBy(UUID userId) {
        if (ownerUserId == null || !ownerUserId.equals(userId)) {
            throw ApiException.forbidden("Not allowed to modify this cover letter workspace");
        }
    }

    public void rename(String title) {
        assertNotArchived();
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("title is required");
        }
        this.title = title.trim();
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void linkCompany(UUID companyId) {
        assertNotArchived();
        this.companyId = companyId;
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void linkApplication(UUID applicationId) {
        assertNotArchived();
        this.applicationId = applicationId;
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void updatePreferences(Tone tone, Language language, String targetLength, String structurePrefsJson) {
        assertNotArchived();
        if (tone != null) {
            this.tone = tone;
        }
        if (language != null) {
            this.language = language;
        }
        if (targetLength != null) {
            this.targetLength = targetLength.isBlank() ? null : targetLength.trim();
        }
        if (structurePrefsJson != null) {
            this.structurePrefsJson = structurePrefsJson;
        }
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void activate() {
        assertNotArchived();
        this.status = CoverLetterStatus.ACTIVE;
    }

    public void setActiveVersion(UUID versionId, int versionNumber) {
        assertNotArchived();
        assertNotApproved();
        this.activeVersionId = versionId;
        if (versionNumber > this.latestVersionNumber) {
            this.latestVersionNumber = versionNumber;
        }
        if (this.status == CoverLetterStatus.DRAFT) {
            this.status = CoverLetterStatus.ACTIVE;
        }
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void markGenerated() {
        assertNotArchived();
        assertNotApproved();
        this.status = CoverLetterStatus.GENERATED;
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void markOptimized() {
        assertNotArchived();
        assertNotApproved();
        this.status = CoverLetterStatus.OPTIMIZED;
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void markUnderReview() {
        assertNotArchived();
        assertNotApproved();
        this.status = CoverLetterStatus.UNDER_REVIEW;
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void approve(UUID versionId, UUID approverUserId, String reason) {
        assertNotArchived();
        if (versionId == null) {
            throw ApiException.badRequest("versionId is required for approval");
        }
        if (approverUserId == null) {
            throw ApiException.badRequest("approver is required");
        }
        this.finalVersionId = versionId;
        this.activeVersionId = versionId;
        this.approvedBy = approverUserId;
        this.approvedAt = Instant.now();
        this.approvalReason = reason == null || reason.isBlank() ? null : reason.trim();
        this.status = CoverLetterStatus.APPROVED;
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public void reject(UUID versionId, UUID reviewerUserId, String reason) {
        assertNotArchived();
        if (this.status == CoverLetterStatus.APPROVED) {
            throw ApiException.badRequest("Cannot reject an approved cover letter; archive instead");
        }
        this.status = CoverLetterStatus.REJECTED;
        this.approvedBy = reviewerUserId;
        this.approvedAt = Instant.now();
        this.approvalReason = reason == null || reason.isBlank() ? "Rejected" : reason.trim();
        if (versionId != null) {
            this.activeVersionId = versionId;
        }
        registerEvent(new CoverLetterUpdated(id, getTenantId()));
    }

    public int nextVersionNumber() {
        return latestVersionNumber + 1;
    }

    public void archive() {
        this.status = CoverLetterStatus.ARCHIVED;
        softDelete();
        registerEvent(new CoverLetterArchived(id, getTenantId()));
    }

    private void assertNotArchived() {
        if (status == CoverLetterStatus.ARCHIVED || isDeleted()) {
            throw ApiException.badRequest("Cover letter workspace is archived");
        }
    }

    private void assertNotApproved() {
        if (status == CoverLetterStatus.APPROVED) {
            throw ApiException.badRequest("Cover letter is approved and finalized; previous versions are immutable");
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

    public UUID getJobId() {
        return jobId;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public String getTitle() {
        return title;
    }

    public CoverLetterStatus getStatus() {
        return status;
    }

    public Tone getTone() {
        return tone;
    }

    public Language getLanguage() {
        return language;
    }

    public String getTargetLength() {
        return targetLength;
    }

    public String getStructurePrefsJson() {
        return structurePrefsJson;
    }

    public UUID getActiveVersionId() {
        return activeVersionId;
    }

    public int getLatestVersionNumber() {
        return latestVersionNumber;
    }

    public UUID getFinalVersionId() {
        return finalVersionId;
    }

    public UUID getApprovedBy() {
        return approvedBy;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public String getApprovalReason() {
        return approvalReason;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
