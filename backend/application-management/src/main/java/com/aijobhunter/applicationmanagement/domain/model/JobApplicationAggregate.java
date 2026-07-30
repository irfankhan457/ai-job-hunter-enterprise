package com.aijobhunter.applicationmanagement.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Application aggregate root — tracks job applications linked to profile, job, and optional resume optimization.
 */
@Entity
@Table(name = "am_applications")
public class JobApplicationAggregate extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(name = "resume_optimization_id")
    private UUID resumeOptimizationId;

    /** Future cover letter document / generation reference (nullable until Phase cover-letter). */
    @Column(name = "cover_letter_ref")
    private UUID coverLetterRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApplicationStatus status;

    @Column(name = "status_version", nullable = false)
    private int statusVersion;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    @Column(name = "recruiter_name", length = 200)
    private String recruiterName;

    @Column(name = "recruiter_email", length = 320)
    private String recruiterEmail;

    @Column(name = "recruiter_phone", length = 64)
    private String recruiterPhone;

    @Column(name = "recruiter_company", length = 300)
    private String recruiterCompany;

    @Column(name = "applied_at")
    private Instant appliedAt;

    @Column(name = "interview_count", nullable = false)
    private int interviewCount;

    @Column(name = "next_interview_at")
    private Instant nextInterviewAt;

    @Column(name = "next_follow_up_at")
    private Instant nextFollowUpAt;

    @Column(name = "offer_amount")
    private BigDecimal offerAmount;

    @Column(name = "offer_currency", length = 8)
    private String offerCurrency;

    @Column(name = "offer_deadline")
    private Instant offerDeadline;

    @Column(name = "offer_notes", columnDefinition = "text")
    private String offerNotes;

    @Column(name = "rejection_reason", columnDefinition = "text")
    private String rejectionReason;

    @Column(name = "rejected_at")
    private Instant rejectedAt;

    @Column(name = "withdrawal_reason", columnDefinition = "text")
    private String withdrawalReason;

    @Column(name = "withdrawn_at")
    private Instant withdrawnAt;

    @Column(name = "title_snapshot", length = 400)
    private String titleSnapshot;

    @Column(name = "company_snapshot", length = 300)
    private String companySnapshot;

    @Column(name = "metrics_json", columnDefinition = "text")
    private String metricsJson;

    @Column(name = "notes_json", columnDefinition = "text")
    private String notesJson;

    @Column(name = "interviews_json", columnDefinition = "text")
    private String interviewsJson;

    @Column(name = "follow_ups_json", columnDefinition = "text")
    private String followUpsJson;

    protected JobApplicationAggregate() {
    }

    public JobApplicationAggregate(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            UUID profileId,
            UUID jobId,
            UUID resumeOptimizationId,
            UUID coverLetterRef,
            String titleSnapshot,
            String companySnapshot) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.profileId = profileId;
        this.jobId = jobId;
        this.resumeOptimizationId = resumeOptimizationId;
        this.coverLetterRef = coverLetterRef;
        this.status = ApplicationStatus.DRAFT;
        this.statusVersion = 1;
        this.interviewCount = 0;
        this.titleSnapshot = titleSnapshot;
        this.companySnapshot = companySnapshot;
        this.notesJson = "[]";
        this.interviewsJson = "[]";
        this.followUpsJson = "[]";
        this.metricsJson = "{}";
    }

    public ApplicationStatus transitionTo(ApplicationStatus target, String reason) {
        if (!status.canTransitionTo(target)) {
            throw ApiException.badRequest("Cannot transition application from " + status + " to " + target);
        }
        ApplicationStatus from = this.status;
        this.status = target;
        this.statusVersion = this.statusVersion + 1;
        Instant now = Instant.now();
        if (target == ApplicationStatus.APPLIED && this.appliedAt == null) {
            this.appliedAt = now;
        }
        if (target == ApplicationStatus.REJECTED) {
            this.rejectedAt = now;
            this.rejectionReason = reason;
        }
        if (target == ApplicationStatus.WITHDRAWN) {
            this.withdrawnAt = now;
            this.withdrawalReason = reason;
        }
        if (target == ApplicationStatus.OFFER && reason != null && !reason.isBlank()) {
            this.offerNotes = reason;
        }
        return from;
    }

    public void updateRecruiter(String name, String email, String phone, String company) {
        this.recruiterName = name;
        this.recruiterEmail = email;
        this.recruiterPhone = phone;
        this.recruiterCompany = company;
    }

    public void recordOffer(BigDecimal amount, String currency, Instant deadline, String notes) {
        this.offerAmount = amount;
        this.offerCurrency = currency;
        this.offerDeadline = deadline;
        this.offerNotes = notes;
        if (this.status != ApplicationStatus.OFFER && this.status.canTransitionTo(ApplicationStatus.OFFER)) {
            transitionTo(ApplicationStatus.OFFER, notes);
        }
    }

    public void linkResumeOptimization(UUID optimizationId) {
        this.resumeOptimizationId = optimizationId;
    }

    public void linkCoverLetterRef(UUID coverLetterRef) {
        this.coverLetterRef = coverLetterRef;
    }

    public void setNextFollowUpAt(Instant nextFollowUpAt) {
        this.nextFollowUpAt = nextFollowUpAt;
    }

    public void setNextInterviewAt(Instant nextInterviewAt) {
        this.nextInterviewAt = nextInterviewAt;
    }

    public void setInterviewCount(int interviewCount) {
        this.interviewCount = Math.max(0, interviewCount);
    }

    public void setNotesJson(String notesJson) {
        this.notesJson = notesJson;
    }

    public void setInterviewsJson(String interviewsJson) {
        this.interviewsJson = interviewsJson;
    }

    public void setFollowUpsJson(String followUpsJson) {
        this.followUpsJson = followUpsJson;
    }

    public void setMetricsJson(String metricsJson) {
        this.metricsJson = metricsJson;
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

    public UUID getResumeOptimizationId() {
        return resumeOptimizationId;
    }

    public UUID getCoverLetterRef() {
        return coverLetterRef;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public int getStatusVersion() {
        return statusVersion;
    }

    public long getRowVersion() {
        return rowVersion;
    }

    public String getRecruiterName() {
        return recruiterName;
    }

    public String getRecruiterEmail() {
        return recruiterEmail;
    }

    public String getRecruiterPhone() {
        return recruiterPhone;
    }

    public String getRecruiterCompany() {
        return recruiterCompany;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public int getInterviewCount() {
        return interviewCount;
    }

    public Instant getNextInterviewAt() {
        return nextInterviewAt;
    }

    public Instant getNextFollowUpAt() {
        return nextFollowUpAt;
    }

    public BigDecimal getOfferAmount() {
        return offerAmount;
    }

    public String getOfferCurrency() {
        return offerCurrency;
    }

    public Instant getOfferDeadline() {
        return offerDeadline;
    }

    public String getOfferNotes() {
        return offerNotes;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Instant getRejectedAt() {
        return rejectedAt;
    }

    public String getWithdrawalReason() {
        return withdrawalReason;
    }

    public Instant getWithdrawnAt() {
        return withdrawnAt;
    }

    public String getTitleSnapshot() {
        return titleSnapshot;
    }

    public String getCompanySnapshot() {
        return companySnapshot;
    }

    public String getMetricsJson() {
        return metricsJson;
    }

    public String getNotesJson() {
        return notesJson;
    }

    public String getInterviewsJson() {
        return interviewsJson;
    }

    public String getFollowUpsJson() {
        return followUpsJson;
    }
}
