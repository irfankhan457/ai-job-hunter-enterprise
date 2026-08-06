package com.aijobhunter.recruiterintelligence.domain.model;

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
import java.util.Locale;
import java.util.UUID;

@Entity(name = "RiRecruiterContact")
@Table(name = "ri_recruiters")
public class RecruiterContact extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "full_name", nullable = false, length = 300)
    private String fullName;

    @Column(length = 320)
    private String email;

    @Column(name = "email_norm", length = 320)
    private String emailNorm;

    @Column(length = 64)
    private String phone;

    @Column(name = "linkedin_url", length = 1000)
    private String linkedinUrl;

    @Column(length = 300)
    private String title;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "company_name_snapshot", length = 300)
    private String companyNameSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RecruiterStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RecruiterPriority priority;

    @Column(name = "tags_json", columnDefinition = "text")
    private String tagsJson;

    @Column(name = "relationship_score", nullable = false)
    private double relationshipScore;

    @Column
    private Integer rating;

    @Column(name = "last_contacted_at")
    private Instant lastContactedAt;

    @Column(name = "next_follow_up_at")
    private Instant nextFollowUpAt;

    @Column(name = "notes_summary", columnDefinition = "text")
    private String notesSummary;

    @Column(name = "ai_summary", columnDefinition = "text")
    private String aiSummary;

    @Column(name = "communication_insights", columnDefinition = "text")
    private String communicationInsights;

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

    protected RecruiterContact() {
    }

    public RecruiterContact(UUID id, UUID tenantId, UUID ownerUserId, String fullName) {
        if (tenantId == null || ownerUserId == null) {
            throw new IllegalArgumentException("tenantId and ownerUserId are required");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("fullName is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.fullName = fullName.trim();
        this.status = RecruiterStatus.ACTIVE;
        this.priority = RecruiterPriority.MEDIUM;
        this.relationshipScore = 0;
    }

    public void assertOwnedBy(UUID userId) {
        if (ownerUserId == null || !ownerUserId.equals(userId)) {
            throw ApiException.forbidden("Not allowed to modify this recruiter");
        }
    }

    public void rename(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw ApiException.badRequest("fullName is required");
        }
        this.fullName = fullName.trim();
    }

    public void applyContactFields(
            String email,
            String phone,
            String linkedinUrl,
            String title,
            UUID companyId,
            String companyNameSnapshot,
            RecruiterStatus status,
            RecruiterPriority priority,
            String tagsJson,
            Double relationshipScore,
            Integer rating,
            Instant nextFollowUpAt,
            String notesSummary) {
        if (email != null) {
            String t = blankToNull(email);
            this.email = t;
            this.emailNorm = t == null ? null : t.toLowerCase(Locale.ROOT);
        }
        if (phone != null) {
            this.phone = blankToNull(phone);
        }
        if (linkedinUrl != null) {
            this.linkedinUrl = blankToNull(linkedinUrl);
        }
        if (title != null) {
            this.title = blankToNull(title);
        }
        if (companyId != null || companyNameSnapshot != null) {
            this.companyId = companyId;
            this.companyNameSnapshot = blankToNull(companyNameSnapshot);
        }
        if (status != null) {
            this.status = status;
        }
        if (priority != null) {
            this.priority = priority;
        }
        if (tagsJson != null) {
            this.tagsJson = tagsJson;
        }
        if (relationshipScore != null) {
            if (relationshipScore < 0 || relationshipScore > 100) {
                throw ApiException.badRequest("relationshipScore must be between 0 and 100");
            }
            this.relationshipScore = relationshipScore;
        }
        if (rating != null) {
            if (rating < 1 || rating > 5) {
                throw ApiException.badRequest("rating must be between 1 and 5");
            }
            this.rating = rating;
        }
        if (nextFollowUpAt != null) {
            this.nextFollowUpAt = nextFollowUpAt;
        }
        if (notesSummary != null) {
            this.notesSummary = notesSummary;
        }
    }

    public void clearCompany() {
        this.companyId = null;
        this.companyNameSnapshot = null;
    }

    public void associateCompany(UUID companyId, String companyName) {
        if (companyId == null) {
            throw ApiException.badRequest("companyId is required");
        }
        this.companyId = companyId;
        this.companyNameSnapshot = blankToNull(companyName);
    }

    public void recordContact(Instant at) {
        Instant when = at == null ? Instant.now() : at;
        if (lastContactedAt == null || when.isAfter(lastContactedAt)) {
            lastContactedAt = when;
        }
        // small relationship bump on each recorded communication
        relationshipScore = Math.min(100, relationshipScore + 2);
    }

    public void scheduleFollowUp(Instant dueAt) {
        this.nextFollowUpAt = dueAt;
    }

    public void applyAiInsights(
            String summary,
            String communicationInsights,
            Double confidence,
            String provider,
            String promptName,
            String promptVersion) {
        this.aiSummary = summary;
        this.communicationInsights = communicationInsights;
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

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getEmailNorm() {
        return emailNorm;
    }

    public String getPhone() {
        return phone;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public String getTitle() {
        return title;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public String getCompanyNameSnapshot() {
        return companyNameSnapshot;
    }

    public RecruiterStatus getStatus() {
        return status;
    }

    public RecruiterPriority getPriority() {
        return priority;
    }

    public String getTagsJson() {
        return tagsJson;
    }

    public double getRelationshipScore() {
        return relationshipScore;
    }

    public Integer getRating() {
        return rating;
    }

    public Instant getLastContactedAt() {
        return lastContactedAt;
    }

    public Instant getNextFollowUpAt() {
        return nextFollowUpAt;
    }

    public String getNotesSummary() {
        return notesSummary;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public String getCommunicationInsights() {
        return communicationInsights;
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
