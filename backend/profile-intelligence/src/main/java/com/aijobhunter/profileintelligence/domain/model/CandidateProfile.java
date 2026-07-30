package com.aijobhunter.profileintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/**
 * Aggregate root for the Candidate Intelligence Engine.
 * Business versioning via {@code profileVersion}; optimistic locking via {@code rowVersion}.
 */
@Entity(name = "PiCandidateProfile")
@Table(name = "pi_profiles")
public class CandidateProfile extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "display_name", nullable = false, length = 200)
    private String displayName;

    @Column(length = 300)
    private String headline;

    @Column(columnDefinition = "text")
    private String summary;

    @Column(length = 320)
    private String email;

    @Column(length = 40)
    private String phone;

    @Column(length = 200)
    private String location;

    @Column(name = "country_code", length = 8)
    private String countryCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SeniorityLevel seniority = SeniorityLevel.MID;

    @Column(name = "years_experience")
    private Integer yearsExperience;

    @Column(name = "open_to_work", nullable = false)
    private boolean openToWork = true;

    /** Monotonic business version (increments on successful updates). */
    @Column(name = "profile_version", nullable = false)
    private int profileVersion = 1;

    /** JPA optimistic lock. */
    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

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

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 32)
    @OrderBy("sortOrder ASC")
    private List<Certification> certifications = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 32)
    @OrderBy("sortOrder ASC")
    private List<Project> projects = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 32)
    @OrderBy("sortOrder ASC")
    private List<LanguageSkill> languages = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 32)
    @OrderBy("sortOrder ASC")
    private List<SocialLink> socialLinks = new ArrayList<>();

    @OneToOne(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private ResumeMetadata resumeMetadata;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 16)
    @OrderBy("versionNumber DESC")
    private List<ProfileVersionRecord> versionHistory = new ArrayList<>();

    protected CandidateProfile() {
    }

    public CandidateProfile(UUID id, UUID tenantId, UUID userId, String displayName) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.userId = userId;
        this.displayName = displayName;
        this.profileVersion = 1;
    }

    public void applyCore(
            String displayName,
            String headline,
            String summary,
            String email,
            String phone,
            String location,
            String countryCode,
            SeniorityLevel seniority,
            Integer yearsExperience,
            boolean openToWork) {
        this.displayName = displayName;
        this.headline = headline;
        this.summary = summary;
        this.email = email;
        this.phone = phone;
        this.location = location;
        this.countryCode = countryCode;
        if (seniority != null) {
            this.seniority = seniority;
        }
        this.yearsExperience = yearsExperience;
        this.openToWork = openToWork;
    }

    public void replaceSkills(List<ProfileSkill> items) {
        skills.clear();
        if (items == null) {
            return;
        }
        for (ProfileSkill item : items) {
            item.setProfile(this);
            skills.add(item);
        }
    }

    public void replaceExperiences(List<WorkExperience> items) {
        experiences.clear();
        if (items == null) {
            return;
        }
        for (WorkExperience item : items) {
            item.setProfile(this);
            experiences.add(item);
        }
    }

    public void replaceEducations(List<Education> items) {
        educations.clear();
        if (items == null) {
            return;
        }
        for (Education item : items) {
            item.setProfile(this);
            educations.add(item);
        }
    }

    public void replaceCertifications(List<Certification> items) {
        certifications.clear();
        if (items == null) {
            return;
        }
        for (Certification item : items) {
            item.setProfile(this);
            certifications.add(item);
        }
    }

    public void replaceProjects(List<Project> items) {
        projects.clear();
        if (items == null) {
            return;
        }
        for (Project item : items) {
            item.setProfile(this);
            projects.add(item);
        }
    }

    public void replaceLanguages(List<LanguageSkill> items) {
        languages.clear();
        if (items == null) {
            return;
        }
        for (LanguageSkill item : items) {
            item.setProfile(this);
            languages.add(item);
        }
    }

    public void replaceSocialLinks(List<SocialLink> items) {
        socialLinks.clear();
        if (items == null) {
            return;
        }
        for (SocialLink item : items) {
            item.setProfile(this);
            socialLinks.add(item);
        }
    }

    public void setResumeMetadata(ResumeMetadata metadata) {
        if (metadata == null) {
            this.resumeMetadata = null;
            return;
        }
        metadata.setProfile(this);
        this.resumeMetadata = metadata;
    }

    public void recordVersionSnapshot(String snapshotJson, String changeSummary, UUID actorUserId) {
        ProfileVersionRecord record = new ProfileVersionRecord(
                UUID.randomUUID(),
                this.profileVersion,
                snapshotJson,
                changeSummary,
                actorUserId,
                java.time.Instant.now());
        record.setProfile(this);
        versionHistory.add(record);
        this.profileVersion = this.profileVersion + 1;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getHeadline() {
        return headline;
    }

    public String getSummary() {
        return summary;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getLocation() {
        return location;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public SeniorityLevel getSeniority() {
        return seniority;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }

    public boolean isOpenToWork() {
        return openToWork;
    }

    public int getProfileVersion() {
        return profileVersion;
    }

    public long getRowVersion() {
        return rowVersion;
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

    public List<Certification> getCertifications() {
        return certifications;
    }

    public List<Project> getProjects() {
        return projects;
    }

    public List<LanguageSkill> getLanguages() {
        return languages;
    }

    public List<SocialLink> getSocialLinks() {
        return socialLinks;
    }

    public ResumeMetadata getResumeMetadata() {
        return resumeMetadata;
    }

    public List<ProfileVersionRecord> getVersionHistory() {
        return versionHistory;
    }
}
