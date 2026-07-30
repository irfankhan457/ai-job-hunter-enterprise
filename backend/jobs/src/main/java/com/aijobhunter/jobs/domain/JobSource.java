package com.aijobhunter.jobs.domain;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "job_sources")
public class JobSource extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private JobSourceType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private JobSourceStatus status = JobSourceStatus.ACTIVE;

    @Column(name = "config_json", nullable = false, columnDefinition = "text")
    private String configJson = "{}";

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    @Column(name = "last_import_count")
    private Integer lastImportCount;

    protected JobSource() {
    }

    public JobSource(UUID id, UUID tenantId, String name, JobSourceType type, String configJson) {
        this.id = id;
        setTenantId(tenantId);
        this.name = name;
        this.type = type;
        this.configJson = configJson == null ? "{}" : configJson;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public JobSourceType getType() {
        return type;
    }

    public JobSourceStatus getStatus() {
        return status;
    }

    public void setStatus(JobSourceStatus status) {
        this.status = status;
    }

    public String getConfigJson() {
        return configJson;
    }

    public void setConfigJson(String configJson) {
        this.configJson = configJson;
    }

    public Instant getLastSyncedAt() {
        return lastSyncedAt;
    }

    public String getLastError() {
        return lastError;
    }

    public Integer getLastImportCount() {
        return lastImportCount;
    }

    public void markSynced(int count) {
        this.lastSyncedAt = Instant.now();
        this.lastImportCount = count;
        this.lastError = null;
        this.status = JobSourceStatus.ACTIVE;
    }

    public void markError(String error) {
        this.lastSyncedAt = Instant.now();
        this.lastError = error;
        this.status = JobSourceStatus.ERROR;
    }
}
