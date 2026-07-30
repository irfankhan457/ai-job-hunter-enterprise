package com.aijobhunter.ai.domain;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "generated_documents")
public class GeneratedDocument extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "job_id")
    private UUID jobId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DocumentType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DocumentStatus status;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(nullable = false)
    private int version;

    @Column(name = "model_used", length = 128)
    private String modelUsed;

    protected GeneratedDocument() {
    }

    public GeneratedDocument(
            UUID id,
            UUID tenantId,
            UUID profileId,
            UUID userId,
            UUID jobId,
            DocumentType type,
            String content,
            int version,
            String modelUsed) {
        this.id = id;
        setTenantId(tenantId);
        this.profileId = profileId;
        this.userId = userId;
        this.jobId = jobId;
        this.type = type;
        this.status = DocumentStatus.DRAFT;
        this.content = content;
        this.version = version;
        this.modelUsed = modelUsed;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getJobId() {
        return jobId;
    }

    public DocumentType getType() {
        return type;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public void accept() {
        this.status = DocumentStatus.ACCEPTED;
    }

    public void discard() {
        this.status = DocumentStatus.DISCARDED;
    }

    public String getContent() {
        return content;
    }

    public int getVersion() {
        return version;
    }

    public String getModelUsed() {
        return modelUsed;
    }
}
