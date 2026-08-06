package com.aijobhunter.recruiterintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "RiFavoriteRecruiter")
@Table(name = "ri_favorites")
public class FavoriteRecruiter {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "owner_user_id", nullable = false, updatable = false)
    private UUID ownerUserId;

    @Column(name = "recruiter_id", nullable = false, updatable = false)
    private UUID recruiterId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected FavoriteRecruiter() {
    }

    public FavoriteRecruiter(UUID id, UUID tenantId, UUID ownerUserId, UUID recruiterId) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.ownerUserId = ownerUserId;
        this.recruiterId = recruiterId;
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

    public UUID getRecruiterId() {
        return recruiterId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
