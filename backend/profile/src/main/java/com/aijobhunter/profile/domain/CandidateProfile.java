package com.aijobhunter.profile.domain;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@Table(name = "candidate_profiles")
public class CandidateProfile extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(length = 300)
    private String headline;

    @Column(columnDefinition = "text")
    private String summary;

    @Column(length = 200)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "remote_preference", nullable = false, length = 32)
    private RemotePreference remotePreference = RemotePreference.ANY;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SeniorityLevel seniority = SeniorityLevel.MID;

    @Column(name = "desired_salary_min")
    private Integer desiredSalaryMin;

    @Column(name = "desired_salary_max")
    private Integer desiredSalaryMax;

    @Column(name = "salary_currency", length = 8)
    private String salaryCurrency = "USD";

    @Column(name = "resume_text", columnDefinition = "text")
    private String resumeText;

    /**
     * Multiple bag collections cannot be JOIN-fetched together (MultipleBagFetchException).
     * SUBSELECT + BatchSize loads each collection with a separate query while staying LAZY-safe.
     */
    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 32)
    @OrderBy("sortOrder ASC")
    private List<ProfileSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 32)
    @OrderBy("sortOrder ASC")
    private List<WorkExperience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 32)
    @OrderBy("sortOrder ASC")
    private List<Education> educations = new ArrayList<>();

    protected CandidateProfile() {
    }

    public CandidateProfile(UUID id, UUID tenantId, UUID userId) {
        this.id = id;
        setTenantId(tenantId);
        this.userId = userId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public RemotePreference getRemotePreference() {
        return remotePreference;
    }

    public void setRemotePreference(RemotePreference remotePreference) {
        this.remotePreference = remotePreference;
    }

    public SeniorityLevel getSeniority() {
        return seniority;
    }

    public void setSeniority(SeniorityLevel seniority) {
        this.seniority = seniority;
    }

    public Integer getDesiredSalaryMin() {
        return desiredSalaryMin;
    }

    public void setDesiredSalaryMin(Integer desiredSalaryMin) {
        this.desiredSalaryMin = desiredSalaryMin;
    }

    public Integer getDesiredSalaryMax() {
        return desiredSalaryMax;
    }

    public void setDesiredSalaryMax(Integer desiredSalaryMax) {
        this.desiredSalaryMax = desiredSalaryMax;
    }

    public String getSalaryCurrency() {
        return salaryCurrency;
    }

    public void setSalaryCurrency(String salaryCurrency) {
        this.salaryCurrency = salaryCurrency;
    }

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public List<ProfileSkill> getSkills() {
        return skills;
    }

    public List<WorkExperience> getExperiences() {
        return experiences;
    }

    public List<Education> getEducations() {
        return educations;
    }

    public void replaceSkills(List<ProfileSkill> newSkills) {
        skills.clear();
        for (ProfileSkill skill : newSkills) {
            skill.setProfile(this);
            skills.add(skill);
        }
    }

    public void replaceExperiences(List<WorkExperience> newExperiences) {
        experiences.clear();
        for (WorkExperience exp : newExperiences) {
            exp.setProfile(this);
            experiences.add(exp);
        }
    }

    public void replaceEducations(List<Education> newEducations) {
        educations.clear();
        for (Education education : newEducations) {
            education.setProfile(this);
            educations.add(education);
        }
    }
}
