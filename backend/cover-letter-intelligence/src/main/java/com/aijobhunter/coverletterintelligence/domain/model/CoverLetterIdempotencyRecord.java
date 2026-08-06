package com.aijobhunter.coverletterintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "ClCoverLetterIdempotency")
@Table(name = "cl_idempotency_keys")
public class CoverLetterIdempotencyRecord {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(nullable = false, length = 64)
    private String operation;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "workspace_id")
    private UUID workspaceId;

    @Column(name = "response_json", nullable = false, columnDefinition = "text")
    private String responseJson;

    @Column(name = "http_status", nullable = false)
    private int httpStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CoverLetterIdempotencyRecord() {
    }

    public CoverLetterIdempotencyRecord(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            String operation,
            String idempotencyKey,
            UUID workspaceId,
            String responseJson,
            int httpStatus) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.ownerUserId = ownerUserId;
        this.operation = operation;
        this.idempotencyKey = idempotencyKey;
        this.workspaceId = workspaceId;
        this.responseJson = responseJson;
        this.httpStatus = httpStatus;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public String getOperation() {
        return operation;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getResponseJson() {
        return responseJson;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
