package com.aijobhunter.profileintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Metadata about an attached resume file. No parsing / extraction logic.
 */
@Entity(name = "PiResumeMetadata")
@Table(name = "pi_resume_metadata")
public class ResumeMetadata {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false, unique = true)
    private CandidateProfile profile;

    @Column(name = "original_file_name", length = 400)
    private String originalFileName;

    @Column(name = "content_type", length = 120)
    private String contentType;

    @Column(name = "storage_key", length = 500)
    private String storageKey;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "checksum_sha256", length = 64)
    private String checksumSha256;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(name = "language_code", length = 16)
    private String languageCode;

    @Column(name = "uploaded_at")
    private Instant uploadedAt;

    @Column(columnDefinition = "text")
    private String notes;

    protected ResumeMetadata() {
    }

    public ResumeMetadata(
            UUID id,
            String originalFileName,
            String contentType,
            String storageKey,
            Long fileSizeBytes,
            String checksumSha256,
            Integer pageCount,
            String languageCode,
            Instant uploadedAt,
            String notes) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.storageKey = storageKey;
        this.fileSizeBytes = fileSizeBytes;
        this.checksumSha256 = checksumSha256;
        this.pageCount = pageCount;
        this.languageCode = languageCode;
        this.uploadedAt = uploadedAt;
        this.notes = notes;
    }

    void setProfile(CandidateProfile profile) {
        this.profile = profile;
    }

    public UUID getId() {
        return id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public String getChecksumSha256() {
        return checksumSha256;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public String getNotes() {
        return notes;
    }
}
