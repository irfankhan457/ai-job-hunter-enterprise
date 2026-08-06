package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.coverletterintelligence.domain.event.CoverLetterGenerated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

/**
 * Immutable snapshot of a cover letter body (per generation or user edit).
 */
@Entity(name = "ClCoverLetterVersion")
@Table(name = "cl_versions")
public class CoverLetterVersion extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(nullable = false, columnDefinition = "text")
    private String body;

    @Column(columnDefinition = "text")
    private String bodyMarkdown;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Tone tone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Language language;

    @Column(name = "source", length = 64)
    private String source;

    @Column(name = "alignment_score")
    private Double alignmentScore;

    @Column(name = "generation_id")
    private UUID generationId;

    @Column(name = "parent_version_id")
    private UUID parentVersionId;

    @Column(name = "generated_at")
    private Instant generatedAt;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CoverLetterVersion() {
    }

    public CoverLetterVersion(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            int versionNumber,
            String body,
            Tone tone,
            Language language) {
        if (tenantId == null || workspaceId == null) {
            throw new IllegalArgumentException("tenantId and workspaceId are required");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("body is required");
        }
        if (versionNumber <= 0) {
            throw new IllegalArgumentException("versionNumber must be > 0");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.versionNumber = versionNumber;
        this.body = body;
        this.tone = tone == null ? Tone.PROFESSIONAL : tone;
        this.language = language == null ? Language.EN : language;
        this.generatedAt = Instant.now();
        this.source = "USER";
        registerEvent(new CoverLetterGenerated(workspaceId, this.id, tenantId, versionNumber));
    }

    public void markAiGenerated(UUID generationId, Double alignmentScore) {
        this.generationId = generationId;
        this.source = "AI";
        this.alignmentScore = alignmentScore;
        this.generatedAt = Instant.now();
    }

    public void linkParent(UUID parentVersionId) {
        this.parentVersionId = parentVersionId;
    }

    public void setBodyMarkdown(String bodyMarkdown) {
        this.bodyMarkdown = bodyMarkdown;
    }

    public void applyAlignmentScore(Double alignmentScore) {
        if (alignmentScore != null && (alignmentScore < 0 || alignmentScore > 1)) {
            throw ApiException.badRequest("alignmentScore must be between 0 and 1");
        }
        this.alignmentScore = alignmentScore;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public String getBody() {
        return body;
    }

    public String getBodyMarkdown() {
        return bodyMarkdown;
    }

    public Tone getTone() {
        return tone;
    }

    public Language getLanguage() {
        return language;
    }

    public String getSource() {
        return source;
    }

    public Double getAlignmentScore() {
        return alignmentScore;
    }

    public UUID getGenerationId() {
        return generationId;
    }

    public UUID getParentVersionId() {
        return parentVersionId;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
