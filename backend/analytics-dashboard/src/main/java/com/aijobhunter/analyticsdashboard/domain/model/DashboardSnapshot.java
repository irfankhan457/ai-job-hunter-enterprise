package com.aijobhunter.analyticsdashboard.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "AdDashboardSnapshot")
@Table(name = "ad_dashboard_snapshots")
public class DashboardSnapshot extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "snapshot_type", nullable = false, length = 64)
    private String snapshotType;

    @Column(length = 300)
    private String title;

    @Column(name = "payload_json", nullable = false, columnDefinition = "text")
    private String payloadJson;

    @Column(name = "period_from")
    private Instant periodFrom;

    @Column(name = "period_to")
    private Instant periodTo;

    protected DashboardSnapshot() {
    }

    public DashboardSnapshot(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            String snapshotType,
            String title,
            String payloadJson,
            Instant periodFrom,
            Instant periodTo) {
        if (tenantId == null || ownerUserId == null) {
            throw new IllegalArgumentException("tenantId and ownerUserId are required");
        }
        if (snapshotType == null || snapshotType.isBlank()) {
            throw ApiException.badRequest("snapshotType is required");
        }
        if (payloadJson == null || payloadJson.isBlank()) {
            throw ApiException.badRequest("payloadJson is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.snapshotType = snapshotType.trim();
        this.title = title;
        this.payloadJson = payloadJson;
        this.periodFrom = periodFrom;
        this.periodTo = periodTo;
    }

    public void assertOwnedBy(UUID userId) {
        if (ownerUserId == null || !ownerUserId.equals(userId)) {
            throw ApiException.forbidden("Not allowed to access this snapshot");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public String getSnapshotType() {
        return snapshotType;
    }

    public String getTitle() {
        return title;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public Instant getPeriodFrom() {
        return periodFrom;
    }

    public Instant getPeriodTo() {
        return periodTo;
    }
}
