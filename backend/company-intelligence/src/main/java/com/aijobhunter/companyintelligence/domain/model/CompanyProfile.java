package com.aijobhunter.companyintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "CoCompanyProfile")
@Table(name = "co_companies")
public class CompanyProfile extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(nullable = false, length = 300)
    private String name;

    @Column(length = 300)
    private String domain;

    @Column(length = 120)
    private String industry;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_size", length = 32)
    private CompanySize companySize;

    @Column(length = 300)
    private String headquarters;

    @Column(name = "office_locations_json", columnDefinition = "text")
    private String officeLocationsJson;

    @Column(name = "technology_stack_json", columnDefinition = "text")
    private String technologyStackJson;

    @Column(name = "hiring_trends_json", columnDefinition = "text")
    private String hiringTrendsJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "hiring_status", length = 32)
    private HiringStatus hiringStatus;

    @Column(name = "salary_min")
    private Integer salaryMin;

    @Column(name = "salary_max")
    private Integer salaryMax;

    @Column(name = "salary_currency", length = 8)
    private String salaryCurrency;

    @Column(name = "benefits_json", columnDefinition = "text")
    private String benefitsJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_model", length = 32)
    private WorkModel workModel;

    @Column(name = "visa_sponsorship", nullable = false)
    private boolean visaSponsorship;

    @Enumerated(EnumType.STRING)
    @Column(name = "interview_difficulty", length = 32)
    private InterviewDifficulty interviewDifficulty;

    @Column(name = "interview_process_json", columnDefinition = "text")
    private String interviewProcessJson;

    @Column(name = "culture_notes", columnDefinition = "text")
    private String cultureNotes;

    @Column(name = "culture_themes_json", columnDefinition = "text")
    private String cultureThemesJson;

    @Column(name = "website_url", length = 1000)
    private String websiteUrl;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "user_notes_summary", columnDefinition = "text")
    private String userNotesSummary;

    @Column(name = "ai_summary", columnDefinition = "text")
    private String aiSummary;

    @Column(name = "ai_risk_assessment", columnDefinition = "text")
    private String aiRiskAssessment;

    @Column(name = "ai_hiring_insights", columnDefinition = "text")
    private String aiHiringInsights;

    @Column(name = "ai_confidence")
    private Double aiConfidence;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "ai_generated_at")
    private Instant aiGeneratedAt;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CompanyProfile() {
    }

    public CompanyProfile(UUID id, UUID tenantId, UUID ownerUserId, String name) {
        if (tenantId == null || ownerUserId == null) {
            throw new IllegalArgumentException("tenantId and ownerUserId are required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.name = name.trim();
        this.visaSponsorship = false;
        this.companySize = CompanySize.UNKNOWN;
        this.hiringStatus = HiringStatus.UNKNOWN;
        this.workModel = WorkModel.UNKNOWN;
        this.interviewDifficulty = InterviewDifficulty.UNKNOWN;
    }

    public void assertOwnedBy(UUID userId) {
        if (ownerUserId == null || !ownerUserId.equals(userId)) {
            throw ApiException.forbidden("Not allowed to modify this company");
        }
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw ApiException.badRequest("name is required");
        }
        this.name = newName.trim();
    }

    public void applyProfileFields(
            String domain,
            String industry,
            CompanySize companySize,
            String headquarters,
            String officeLocationsJson,
            String technologyStackJson,
            String hiringTrendsJson,
            HiringStatus hiringStatus,
            Integer salaryMin,
            Integer salaryMax,
            String salaryCurrency,
            String benefitsJson,
            WorkModel workModel,
            Boolean visaSponsorship,
            InterviewDifficulty interviewDifficulty,
            String interviewProcessJson,
            String cultureNotes,
            String cultureThemesJson,
            String websiteUrl,
            String description,
            String userNotesSummary) {
        if (domain != null) {
            this.domain = blankToNull(domain);
        }
        if (industry != null) {
            this.industry = blankToNull(industry);
        }
        if (companySize != null) {
            this.companySize = companySize;
        }
        if (headquarters != null) {
            this.headquarters = blankToNull(headquarters);
        }
        if (officeLocationsJson != null) {
            this.officeLocationsJson = officeLocationsJson;
        }
        if (technologyStackJson != null) {
            this.technologyStackJson = technologyStackJson;
        }
        if (hiringTrendsJson != null) {
            this.hiringTrendsJson = hiringTrendsJson;
        }
        if (hiringStatus != null) {
            this.hiringStatus = hiringStatus;
        }
        if (salaryMin != null || salaryMax != null) {
            if (salaryMin != null && salaryMax != null && salaryMin > salaryMax) {
                throw ApiException.badRequest("salaryMin must be <= salaryMax");
            }
            if (salaryMin != null) {
                this.salaryMin = salaryMin;
            }
            if (salaryMax != null) {
                this.salaryMax = salaryMax;
            }
        }
        if (salaryCurrency != null) {
            this.salaryCurrency = blankToNull(salaryCurrency);
        }
        if (benefitsJson != null) {
            this.benefitsJson = benefitsJson;
        }
        if (workModel != null) {
            this.workModel = workModel;
        }
        if (visaSponsorship != null) {
            this.visaSponsorship = visaSponsorship;
        }
        if (interviewDifficulty != null) {
            this.interviewDifficulty = interviewDifficulty;
        }
        if (interviewProcessJson != null) {
            this.interviewProcessJson = interviewProcessJson;
        }
        if (cultureNotes != null) {
            this.cultureNotes = cultureNotes;
        }
        if (cultureThemesJson != null) {
            this.cultureThemesJson = cultureThemesJson;
        }
        if (websiteUrl != null) {
            this.websiteUrl = blankToNull(websiteUrl);
        }
        if (description != null) {
            this.description = description;
        }
        if (userNotesSummary != null) {
            this.userNotesSummary = userNotesSummary;
        }
    }

    public void applyAiInsights(
            String summary,
            String riskAssessment,
            String hiringInsights,
            Double confidence,
            String provider,
            String promptName,
            String promptVersion) {
        this.aiSummary = summary;
        this.aiRiskAssessment = riskAssessment;
        this.aiHiringInsights = hiringInsights;
        this.aiConfidence = confidence;
        this.aiProvider = provider;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.aiGeneratedAt = Instant.now();
    }

    private static String blankToNull(String v) {
        if (v == null) {
            return null;
        }
        String t = v.trim();
        return t.isEmpty() ? null : t;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public String getName() {
        return name;
    }

    public String getDomain() {
        return domain;
    }

    public String getIndustry() {
        return industry;
    }

    public CompanySize getCompanySize() {
        return companySize;
    }

    public String getHeadquarters() {
        return headquarters;
    }

    public String getOfficeLocationsJson() {
        return officeLocationsJson;
    }

    public String getTechnologyStackJson() {
        return technologyStackJson;
    }

    public String getHiringTrendsJson() {
        return hiringTrendsJson;
    }

    public HiringStatus getHiringStatus() {
        return hiringStatus;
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

    public String getBenefitsJson() {
        return benefitsJson;
    }

    public WorkModel getWorkModel() {
        return workModel;
    }

    public boolean isVisaSponsorship() {
        return visaSponsorship;
    }

    public InterviewDifficulty getInterviewDifficulty() {
        return interviewDifficulty;
    }

    public String getInterviewProcessJson() {
        return interviewProcessJson;
    }

    public String getCultureNotes() {
        return cultureNotes;
    }

    public String getCultureThemesJson() {
        return cultureThemesJson;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public String getDescription() {
        return description;
    }

    public String getUserNotesSummary() {
        return userNotesSummary;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public String getAiRiskAssessment() {
        return aiRiskAssessment;
    }

    public String getAiHiringInsights() {
        return aiHiringInsights;
    }

    public Double getAiConfidence() {
        return aiConfidence;
    }

    public String getAiProvider() {
        return aiProvider;
    }

    public String getPromptName() {
        return promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public Instant getAiGeneratedAt() {
        return aiGeneratedAt;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
