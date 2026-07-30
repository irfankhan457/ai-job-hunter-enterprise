package com.aijobhunter.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.util.UUID;

@MappedSuperclass
public abstract class TenantScopedEntity extends AuditableEntity {

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void assertBelongsTo(UUID expectedTenantId) {
        if (tenantId == null || !tenantId.equals(expectedTenantId)) {
            throw new IllegalStateException("Entity does not belong to the current tenant");
        }
    }
}
