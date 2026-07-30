package com.aijobhunter.applicationmanagement.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "am_audit")
public class ApplicationAuditEntry {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "application_id", nullable = false)
    private UUID applicationId;

    @Column(nullable = false, length = 64)
    private String action;

    @Column(name = "actor_user_id")
    private UUID actorUserId;

    @Column(columnDefinition = "text")
    private String detail;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ApplicationAuditEntry() {
    }

    public ApplicationAuditEntry(
            UUID id, UUID tenantId, UUID applicationId, String action, UUID actorUserId, String detail) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.applicationId = applicationId;
        this.action = action;
        this.actorUserId = actorUserId;
        this.detail = detail;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getAction() {
        return action;
    }

    public String getDetail() {
        return detail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
