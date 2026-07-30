package com.aijobhunter.jobintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

@Entity(name = "JiJobPosting")
@Table(name = "ji_jobs")
public class JobPosting extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "created_by_user_id", nullable = false)
    private UUID createdByUserId;

    @Column(nullable = false, length = 400)
    private String title;

    @Column(nullable = false, length = 300)
    private String company;

    @Column(length = 300)
    private String location;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "apply_url", length = 1000)
    private String applyUrl;

    @Column(name = "external_id", length = 500)
    private String externalId;

    @Column(name = "normalized_title", length = 400)
    private String normalizedTitle;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "skills_json", columnDefinition = "text")
    private String skillsJson;

    @Column(name = "salary_min")
    private Integer salaryMin;

    @Column(name = "salary_max")
    private Integer salaryMax;

    @Column(name = "salary_currency", length = 8)
    private String salaryCurrency;

    @Column(name = "experience_years_min")
    private Integer experienceYearsMin;

    @Column(name = "experience_years_max")
    private Integer experienceYearsMax;

    @Column(name = "remote_allowed", nullable = false)
    private boolean remoteAllowed;

    @Column(name = "visa_sponsorship", nullable = false)
    private boolean visaSponsorship;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private JobSeniority seniority;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_family", length = 64)
    private JobFamily jobFamily;

    @Column(name = "classification_json", columnDefinition = "text")
    private String classificationJson;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "duplicate_of_job_id")
    private UUID duplicateOfJobId;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected JobPosting() {
    }

    public JobPosting(UUID id, UUID tenantId, UUID createdByUserId) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.createdByUserId = createdByUserId;
    }

    public void applyNormalized(NormalizedJob n, String skillsJson, String classificationJson) {
        this.title = n.getTitle();
        this.company = n.getCompany();
        this.location = n.getLocation();
        this.description = n.getDescription();
        this.normalizedTitle = n.getNormalizedTitle();
        this.contentHash = n.getContentHash();
        this.skillsJson = skillsJson;
        this.salaryMin = n.getSalaryMin();
        this.salaryMax = n.getSalaryMax();
        this.salaryCurrency = n.getSalaryCurrency();
        this.experienceYearsMin = n.getExperienceYearsMin();
        this.experienceYearsMax = n.getExperienceYearsMax();
        this.remoteAllowed = n.isRemoteAllowed();
        this.visaSponsorship = n.isVisaSponsorship();
        this.seniority = n.getSeniority();
        this.jobFamily = n.getJobFamily();
        this.classificationJson = classificationJson;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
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

    public String getDescription() {
        return description;
    }

    public String getApplyUrl() {
        return applyUrl;
    }

    public void setApplyUrl(String applyUrl) {
        this.applyUrl = applyUrl;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getNormalizedTitle() {
        return normalizedTitle;
    }

    public String getContentHash() {
        return contentHash;
    }

    public String getSkillsJson() {
        return skillsJson;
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

    public Integer getExperienceYearsMin() {
        return experienceYearsMin;
    }

    public Integer getExperienceYearsMax() {
        return experienceYearsMax;
    }

    public boolean isRemoteAllowed() {
        return remoteAllowed;
    }

    public boolean isVisaSponsorship() {
        return visaSponsorship;
    }

    public JobSeniority getSeniority() {
        return seniority;
    }

    public JobFamily getJobFamily() {
        return jobFamily;
    }

    public String getClassificationJson() {
        return classificationJson;
    }

    public String getAiProvider() {
        return aiProvider;
    }

    public void setAiProvider(String aiProvider) {
        this.aiProvider = aiProvider;
    }

    public String getPromptName() {
        return promptName;
    }

    public void setPromptName(String promptName) {
        this.promptName = promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public void setPromptVersion(String promptVersion) {
        this.promptVersion = promptVersion;
    }

    public UUID getDuplicateOfJobId() {
        return duplicateOfJobId;
    }

    public void setDuplicateOfJobId(UUID duplicateOfJobId) {
        this.duplicateOfJobId = duplicateOfJobId;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
