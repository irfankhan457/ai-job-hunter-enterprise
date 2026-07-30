package com.aijobhunter.documentplatform.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/**
 * Document aggregate root: metadata + storage pointer. No content parsing.
 */
@Entity
@Table(name = "dp_documents")
public class StoredDocument extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "original_file_name", nullable = false, length = 400)
    private String originalFileName;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(nullable = false, length = 16)
    private String extension;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "checksum_sha256", nullable = false, length = 64)
    private String checksumSha256;

    @Enumerated(EnumType.STRING)
    @Column(name = "storage_provider", nullable = false, length = 32)
    private StorageProviderType storageProvider;

    @Column(name = "storage_key", nullable = false, length = 500)
    private String storageKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "lifecycle_state", nullable = false, length = 32)
    private DocumentLifecycleState lifecycleState = DocumentLifecycleState.UPLOADING;

    @Column(name = "version_number", nullable = false)
    private int versionNumber = 1;

    @Column(nullable = false)
    private boolean encrypted;

    @Column(nullable = false)
    private boolean compressed;

    @Enumerated(EnumType.STRING)
    @Column(name = "virus_scan_status", nullable = false, length = 32)
    private VirusScanStatus virusScanStatus = VirusScanStatus.PENDING;

    @Column(name = "content_hash_dup_of")
    private UUID contentHashDupOf;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @BatchSize(size = 16)
    @OrderBy("versionNumber DESC")
    private List<DocumentVersion> versions = new ArrayList<>();

    protected StoredDocument() {
    }

    public StoredDocument(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            String originalFileName,
            String contentType,
            String extension,
            long sizeBytes,
            String checksumSha256,
            StorageProviderType storageProvider,
            String storageKey) {
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.extension = extension;
        this.sizeBytes = sizeBytes;
        this.checksumSha256 = checksumSha256;
        this.storageProvider = storageProvider;
        this.storageKey = storageKey;
        this.lifecycleState = DocumentLifecycleState.UPLOADING;
        this.versionNumber = 1;
    }

    public void markStored() {
        this.lifecycleState = DocumentLifecycleState.STORED;
    }

    public void markScanning() {
        this.lifecycleState = DocumentLifecycleState.SCANNING;
    }

    public void markAvailable(VirusScanStatus scanStatus) {
        this.virusScanStatus = scanStatus;
        this.lifecycleState = DocumentLifecycleState.AVAILABLE;
    }

    public void markQuarantined() {
        this.virusScanStatus = VirusScanStatus.INFECTED;
        this.lifecycleState = DocumentLifecycleState.QUARANTINED;
    }

    public void markArchived() {
        this.lifecycleState = DocumentLifecycleState.ARCHIVED;
    }

    public void markDuplicateOf(UUID originalDocumentId) {
        this.contentHashDupOf = originalDocumentId;
    }

    public void setEncrypted(boolean encrypted) {
        this.encrypted = encrypted;
    }

    public void setCompressed(boolean compressed) {
        this.compressed = compressed;
    }

    public void addVersionSnapshot(DocumentVersion version) {
        version.setDocument(this);
        versions.add(version);
    }

    public void replaceContent(
            String storageKey,
            long sizeBytes,
            String checksumSha256,
            String contentType,
            UUID actorUserId) {
        DocumentVersion snapshot = new DocumentVersion(
                UUID.randomUUID(),
                this.versionNumber,
                this.storageKey,
                this.sizeBytes,
                this.checksumSha256,
                this.contentType,
                actorUserId,
                java.time.Instant.now());
        addVersionSnapshot(snapshot);
        this.storageKey = storageKey;
        this.sizeBytes = sizeBytes;
        this.checksumSha256 = checksumSha256;
        this.contentType = contentType;
        this.versionNumber = this.versionNumber + 1;
    }

    public void softDeleteLifecycle() {
        softDelete();
        this.lifecycleState = DocumentLifecycleState.DELETED;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public String getExtension() {
        return extension;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public String getChecksumSha256() {
        return checksumSha256;
    }

    public StorageProviderType getStorageProvider() {
        return storageProvider;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public DocumentLifecycleState getLifecycleState() {
        return lifecycleState;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public boolean isEncrypted() {
        return encrypted;
    }

    public boolean isCompressed() {
        return compressed;
    }

    public VirusScanStatus getVirusScanStatus() {
        return virusScanStatus;
    }

    public UUID getContentHashDupOf() {
        return contentHashDupOf;
    }

    public long getRowVersion() {
        return rowVersion;
    }

    public List<DocumentVersion> getVersions() {
        return versions;
    }
}
