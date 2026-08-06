package com.aijobhunter.companyintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "CoCompanyWatchlistEntry")
@Table(name = "co_watchlist")
public class CompanyWatchlistEntry {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "owner_user_id", nullable = false, updatable = false)
    private UUID ownerUserId;

    @Column(name = "company_id", nullable = false, updatable = false)
    private UUID companyId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CompanyWatchlistEntry() {
    }

    public CompanyWatchlistEntry(UUID id, UUID tenantId, UUID ownerUserId, UUID companyId) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.ownerUserId = ownerUserId;
        this.companyId = companyId;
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

    public UUID getCompanyId() {
        return companyId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
