package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.interviewintelligence.domain.event.InterviewAiDegraded;
import com.aijobhunter.interviewintelligence.domain.event.InterviewPrepCreated;
import com.aijobhunter.interviewintelligence.domain.event.InterviewPrepReady;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

/**
 * Aggregate root for interview preparation workspace (profile + job scoped).
 */
@Entity(name = "IiInterviewPrepWorkspace")
@Table(name = "ii_prep_workspaces")
public class InterviewPrepWorkspace extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(name = "application_id")
    private UUID applicationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PrepWorkspaceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_status", nullable = false, length = 16)
    private AiStatus aiStatus;

    @Column(name = "readiness_score", nullable = false)
    private double readinessScore;

    @Column(name = "readiness_breakdown_json", columnDefinition = "text")
    private String readinessBreakdownJson;

    @Column(name = "company_context_json", columnDefinition = "text")
    private String companyContextJson;

    @Column(name = "interview_meta_json", columnDefinition = "text")
    private String interviewMetaJson;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected InterviewPrepWorkspace() {
    }

    public InterviewPrepWorkspace(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            UUID profileId,
            UUID jobId,
            UUID applicationId) {
        if (tenantId == null || ownerUserId == null || profileId == null || jobId == null) {
            throw new IllegalArgumentException("tenantId, ownerUserId, profileId and jobId are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.profileId = profileId;
        this.jobId = jobId;
        this.applicationId = applicationId;
        this.status = PrepWorkspaceStatus.DRAFT;
        this.aiStatus = AiStatus.NONE;
        this.readinessScore = 0.0;
        registerEvent(new InterviewPrepCreated(this.id, tenantId, profileId, jobId));
    }

    public void markGenerating() {
        assertNotArchived();
        if (status == PrepWorkspaceStatus.COMPLETED) {
            throw new IllegalStateException("Cannot regenerate a completed workspace without archive");
        }
        this.status = PrepWorkspaceStatus.GENERATING;
    }

    public void markReady(AiStatus aiStatus) {
        assertNotArchived();
        this.status = PrepWorkspaceStatus.READY;
        this.aiStatus = aiStatus == null ? AiStatus.NONE : aiStatus;
        registerEvent(new InterviewPrepReady(id, getTenantId(), this.aiStatus));
    }

    public void markAiDegraded(String reason) {
        this.aiStatus = AiStatus.DEGRADED;
        registerEvent(new InterviewAiDegraded(id, getTenantId(), reason));
    }

    public void markInProgress() {
        assertNotArchived();
        if (status != PrepWorkspaceStatus.READY && status != PrepWorkspaceStatus.IN_PROGRESS) {
            throw new IllegalStateException("Workspace must be READY before practice/mock progress");
        }
        this.status = PrepWorkspaceStatus.IN_PROGRESS;
    }

    public void markCompleted() {
        assertNotArchived();
        this.status = PrepWorkspaceStatus.COMPLETED;
    }

    public void archive() {
        this.status = PrepWorkspaceStatus.ARCHIVED;
        softDelete();
    }

    public void updateReadiness(double score, String breakdownJson) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("readiness score must be between 0 and 100");
        }
        this.readinessScore = score;
        this.readinessBreakdownJson = breakdownJson;
    }

    public void setCompanyContextJson(String companyContextJson) {
        this.companyContextJson = companyContextJson;
    }

    public void setInterviewMetaJson(String interviewMetaJson) {
        this.interviewMetaJson = interviewMetaJson;
    }

    private void assertNotArchived() {
        if (status == PrepWorkspaceStatus.ARCHIVED || isDeleted()) {
            throw new IllegalStateException("Workspace is archived");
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

    public UUID getApplicationId() {
        return applicationId;
    }

    public PrepWorkspaceStatus getStatus() {
        return status;
    }

    public AiStatus getAiStatus() {
        return aiStatus;
    }

    public double getReadinessScore() {
        return readinessScore;
    }

    public String getReadinessBreakdownJson() {
        return readinessBreakdownJson;
    }

    public String getCompanyContextJson() {
        return companyContextJson;
    }

    public String getInterviewMetaJson() {
        return interviewMetaJson;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
