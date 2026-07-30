package com.aijobhunter.jobs.domain;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "job_postings")
public class JobPosting extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "source_id")
    private UUID sourceId;

    @Column(name = "external_id", length = 500)
    private String externalId;

    @Column(nullable = false, length = 400)
    private String title;

    @Column(nullable = false, length = 300)
    private String company;

    @Column(length = 300)
    private String location;

    @Column(name = "remote_allowed", nullable = false)
    private boolean remoteAllowed;

    @Column(name = "seniority", length = 64)
    private String seniority;

    @Column(name = "employment_type", length = 64)
    private String employmentType;

    @Column(name = "salary_min")
    private Integer salaryMin;

    @Column(name = "salary_max")
    private Integer salaryMax;

    @Column(name = "salary_currency", length = 8)
    private String salaryCurrency;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "apply_url", length = 1000)
    private String applyUrl;

    @Column(name = "skills_text", columnDefinition = "text")
    private String skillsText;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "posted_at")
    private Instant postedAt;

    @Column(name = "raw_payload", columnDefinition = "text")
    private String rawPayload;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    protected JobPosting() {
    }

    public JobPosting(
            UUID id,
            UUID tenantId,
            UUID sourceId,
            String externalId,
            String title,
            String company,
            String location,
            boolean remoteAllowed,
            String seniority,
            String employmentType,
            Integer salaryMin,
            Integer salaryMax,
            String salaryCurrency,
            String description,
            String applyUrl,
            String skillsText,
            String contentHash,
            Instant postedAt,
            String rawPayload) {
        this.id = id;
        setTenantId(tenantId);
        this.sourceId = sourceId;
        this.externalId = externalId;
        this.title = title;
        this.company = company;
        this.location = location;
        this.remoteAllowed = remoteAllowed;
        this.seniority = seniority;
        this.employmentType = employmentType;
        this.salaryMin = salaryMin;
        this.salaryMax = salaryMax;
        this.salaryCurrency = salaryCurrency;
        this.description = description;
        this.applyUrl = applyUrl;
        this.skillsText = skillsText;
        this.contentHash = contentHash;
        this.postedAt = postedAt;
        this.rawPayload = rawPayload;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSourceId() {
        return sourceId;
    }

    public String getExternalId() {
        return externalId;
    }

    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public String getLocation() {
        return location;
    }

    public boolean isRemoteAllowed() {
        return remoteAllowed;
    }

    public String getSeniority() {
        return seniority;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public Integer getSalaryMin() {
        return salaryMin;
    }

    public Integer getSalaryMax() {
        return salaryMax;
    }

    public String getSalaryCurrency() {
        return salaryCurrency;
    }

    public String getDescription() {
        return description;
    }

    public String getApplyUrl() {
        return applyUrl;
    }

    public String getSkillsText() {
        return skillsText;
    }

    public String getContentHash() {
        return contentHash;
    }

    public Instant getPostedAt() {
        return postedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void updateFrom(JobPosting other) {
        this.title = other.title;
        this.company = other.company;
        this.location = other.location;
        this.remoteAllowed = other.remoteAllowed;
        this.seniority = other.seniority;
        this.employmentType = other.employmentType;
        this.salaryMin = other.salaryMin;
        this.salaryMax = other.salaryMax;
        this.salaryCurrency = other.salaryCurrency;
        this.description = other.description;
        this.applyUrl = other.applyUrl;
        this.skillsText = other.skillsText;
        this.contentHash = other.contentHash;
        this.postedAt = other.postedAt;
        this.rawPayload = other.rawPayload;
        this.active = true;
    }

    public String toMatchText() {
        return String.join(
                "\n",
                title,
                company,
                location == null ? "" : location,
                seniority == null ? "" : seniority,
                skillsText == null ? "" : skillsText,
                description == null ? "" : description);
    }
}
