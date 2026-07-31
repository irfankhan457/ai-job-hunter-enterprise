package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "IiWeaknessItem")
@Table(name = "ii_weaknesses")
public class WeaknessItem extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 200)
    private String topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WeaknessSeverity severity;

    @Column(name = "evidence_json", columnDefinition = "text")
    private String evidenceJson;

    @Column(nullable = false, length = 32)
    private String source;

    protected WeaknessItem() {
    }

    public WeaknessItem(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            String topic,
            WeaknessSeverity severity,
            String source) {
        if (workspaceId == null || topic == null || topic.isBlank() || severity == null) {
            throw new IllegalArgumentException("workspaceId, topic and severity are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.topic = topic.trim();
        this.severity = severity;
        this.source = source == null ? "SYSTEM" : source;
    }

    public void setEvidenceJson(String evidenceJson) {
        this.evidenceJson = evidenceJson;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getTopic() {
        return topic;
    }

    public WeaknessSeverity getSeverity() {
        return severity;
    }

    public String getEvidenceJson() {
        return evidenceJson;
    }

    public String getSource() {
        return source;
    }
}
