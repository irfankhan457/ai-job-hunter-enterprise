package com.aijobhunter.resumeparser.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "rp_parse_results")
public class ResumeParseRecord extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "document_id", nullable = false)
    private UUID documentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ParseStatus status;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(name = "parser_adapter", nullable = false, length = 64)
    private String parserAdapter;

    @Column(name = "confidence_score", nullable = false)
    private double confidenceScore;

    @Column(name = "raw_text_length", nullable = false)
    private int rawTextLength;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    @Column(name = "warnings_json", columnDefinition = "text")
    private String warningsJson;

    @Column(name = "metadata_json", columnDefinition = "text")
    private String metadataJson;

    @Column(name = "result_json", nullable = false, columnDefinition = "text")
    private String resultJson;

    @Column(name = "profile_id")
    private UUID profileId;

    protected ResumeParseRecord() {
    }

    public ResumeParseRecord(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            UUID documentId,
            ParseStatus status,
            String contentType,
            String parserAdapter,
            double confidenceScore,
            int rawTextLength,
            long durationMs,
            String warningsJson,
            String metadataJson,
            String resultJson) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.documentId = documentId;
        this.status = status;
        this.contentType = contentType;
        this.parserAdapter = parserAdapter;
        this.confidenceScore = confidenceScore;
        this.rawTextLength = rawTextLength;
        this.durationMs = durationMs;
        this.warningsJson = warningsJson;
        this.metadataJson = metadataJson;
        this.resultJson = resultJson;
    }

    public void setProfileId(UUID profileId) {
        this.profileId = profileId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public ParseStatus getStatus() {
        return status;
    }

    public String getContentType() {
        return contentType;
    }

    public String getParserAdapter() {
        return parserAdapter;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public int getRawTextLength() {
        return rawTextLength;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public String getWarningsJson() {
        return warningsJson;
    }

    public String getMetadataJson() {
        return metadataJson;
    }

    public String getResultJson() {
        return resultJson;
    }

    public UUID getProfileId() {
        return profileId;
    }
}
