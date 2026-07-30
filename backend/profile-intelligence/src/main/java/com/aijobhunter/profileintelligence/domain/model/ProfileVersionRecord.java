package com.aijobhunter.profileintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pi_profile_versions")
public class ProfileVersionRecord {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "snapshot_json", nullable = false, columnDefinition = "text")
    private String snapshotJson;

    @Column(name = "change_summary", length = 500)
    private String changeSummary;

    @Column(name = "created_by_user_id")
    private UUID createdByUserId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ProfileVersionRecord() {
    }

    public ProfileVersionRecord(
            UUID id,
            int versionNumber,
            String snapshotJson,
            String changeSummary,
            UUID createdByUserId,
            Instant createdAt) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.versionNumber = versionNumber;
        this.snapshotJson = snapshotJson;
        this.changeSummary = changeSummary;
        this.createdByUserId = createdByUserId;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    void setProfile(CandidateProfile profile) {
        this.profile = profile;
    }

    public UUID getId() {
        return id;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public String getSnapshotJson() {
        return snapshotJson;
    }

    public String getChangeSummary() {
        return changeSummary;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
