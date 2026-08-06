package com.aijobhunter.recruiterintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "RiRecruiterApplicationLink")
@Table(name = "ri_application_links")
public class RecruiterApplicationLink {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "recruiter_id", nullable = false, updatable = false)
    private UUID recruiterId;

    @Column(name = "application_id", nullable = false, updatable = false)
    private UUID applicationId;

    @Column(name = "created_by", nullable = false, updatable = false)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RecruiterApplicationLink() {
    }

    public RecruiterApplicationLink(
            UUID id, UUID tenantId, UUID recruiterId, UUID applicationId, UUID createdBy) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.recruiterId = recruiterId;
        this.applicationId = applicationId;
        this.createdBy = createdBy;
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

    public UUID getRecruiterId() {
        return recruiterId;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
