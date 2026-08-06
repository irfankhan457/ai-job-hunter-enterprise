package com.aijobhunter.aicareercoach.domain.model;

import com.aijobhunter.aicareercoach.domain.event.CareerRoadmapGenerated;
import com.aijobhunter.common.ddd.AggregateRoot;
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

@Entity(name = "CcCareerRoadmap")
@Table(name = "cc_roadmaps")
public class CareerRoadmap extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "text")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RoadmapStatus status;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "generated_at")
    private Instant generatedAt;

    @Column(name = "ai_provider", length = 64)
    private String aiProvider;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CareerRoadmap() {
    }

    public CareerRoadmap(UUID id, UUID tenantId, UUID workspaceId, String title, int versionNumber) {
        if (tenantId == null || workspaceId == null) {
            throw new IllegalArgumentException("tenantId and workspaceId are required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.title = title.trim();
        this.status = RoadmapStatus.DRAFT;
        this.versionNumber = versionNumber <= 0 ? 1 : versionNumber;
    }

    public void markGenerated(String summary, String aiProvider, String promptName, String promptVersion) {
        this.summary = summary;
        this.aiProvider = aiProvider;
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.generatedAt = Instant.now();
        this.status = RoadmapStatus.GENERATED;
        registerEvent(new CareerRoadmapGenerated(workspaceId, id, getTenantId(), versionNumber));
    }

    public void activate() {
        if (status != RoadmapStatus.GENERATED && status != RoadmapStatus.ACTIVE) {
            throw ApiException.badRequest("Roadmap must be GENERATED before activation");
        }
        this.status = RoadmapStatus.ACTIVE;
    }

    public void supersede() {
        this.status = RoadmapStatus.SUPERSEDED;
    }

    /** Metadata-only update (no AI generation). */
    public void updateMetadata(String title, String summary) {
        if (title != null) {
            if (title.isBlank()) {
                throw ApiException.badRequest("title is required");
            }
            this.title = title.trim();
        }
        if (summary != null) {
            this.summary = summary;
        }
    }


    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public RoadmapStatus getStatus() {
        return status;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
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

    public long getRowVersion() {
        return rowVersion;
    }
}
