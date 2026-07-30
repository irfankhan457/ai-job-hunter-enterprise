package com.aijobhunter.jobintelligence.domain.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * In-memory normalization result for a job posting.
 */
public final class NormalizedJob {

    private String title;
    private String company;
    private String location;
    private String description;
    private String normalizedTitle;
    private final Set<String> skills = new LinkedHashSet<>();
    private Integer salaryMin;
    private Integer salaryMax;
    private String salaryCurrency = "USD";
    private Integer experienceYearsMin;
    private Integer experienceYearsMax;
    private boolean remoteAllowed;
    private boolean visaSponsorship;
    private JobSeniority seniority = JobSeniority.UNKNOWN;
    private JobFamily jobFamily = JobFamily.OTHER;
    private String contentHash;
    private String classificationNotes;
    private final List<String> audit = new ArrayList<>();

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNormalizedTitle() {
        return normalizedTitle;
    }

    public void setNormalizedTitle(String normalizedTitle) {
        this.normalizedTitle = normalizedTitle;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public Integer getSalaryMin() {
        return salaryMin;
    }

    public void setSalaryMin(Integer salaryMin) {
        this.salaryMin = salaryMin;
    }

    public Integer getSalaryMax() {
        return salaryMax;
    }

    public void setSalaryMax(Integer salaryMax) {
        this.salaryMax = salaryMax;
    }

    public String getSalaryCurrency() {
        return salaryCurrency;
    }

    public void setSalaryCurrency(String salaryCurrency) {
        this.salaryCurrency = salaryCurrency;
    }

    public Integer getExperienceYearsMin() {
        return experienceYearsMin;
    }

    public void setExperienceYearsMin(Integer experienceYearsMin) {
        this.experienceYearsMin = experienceYearsMin;
    }

    public Integer getExperienceYearsMax() {
        return experienceYearsMax;
    }

    public void setExperienceYearsMax(Integer experienceYearsMax) {
        this.experienceYearsMax = experienceYearsMax;
    }

    public boolean isRemoteAllowed() {
        return remoteAllowed;
    }

    public void setRemoteAllowed(boolean remoteAllowed) {
        this.remoteAllowed = remoteAllowed;
    }

    public boolean isVisaSponsorship() {
        return visaSponsorship;
    }

    public void setVisaSponsorship(boolean visaSponsorship) {
        this.visaSponsorship = visaSponsorship;
    }

    public JobSeniority getSeniority() {
        return seniority;
    }

    public void setSeniority(JobSeniority seniority) {
        this.seniority = seniority;
    }

    public JobFamily getJobFamily() {
        return jobFamily;
    }

    public void setJobFamily(JobFamily jobFamily) {
        this.jobFamily = jobFamily;
    }

    public String getContentHash() {
        return contentHash;
    }

    public void setContentHash(String contentHash) {
        this.contentHash = contentHash;
    }

    public String getClassificationNotes() {
        return classificationNotes;
    }

    public void setClassificationNotes(String classificationNotes) {
        this.classificationNotes = classificationNotes;
    }

    public List<String> getAudit() {
        return audit;
    }

    public void audit(String event) {
        if (event != null && !event.isBlank()) {
            audit.add(event);
        }
    }
}
