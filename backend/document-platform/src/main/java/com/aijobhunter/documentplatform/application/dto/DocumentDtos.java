package com.aijobhunter.documentplatform.application.dto;

import com.aijobhunter.documentplatform.domain.model.DocumentLifecycleState;
import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import com.aijobhunter.documentplatform.domain.model.VirusScanStatus;
import java.time.Instant;
import java.util.UUID;

public final class DocumentDtos {

    private DocumentDtos() {
    }

    public record DocumentResponse(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            String originalFileName,
            String contentType,
            String extension,
            long sizeBytes,
            String checksumSha256,
            StorageProviderType storageProvider,
            String storageKey,
            DocumentLifecycleState lifecycleState,
            int versionNumber,
            boolean encrypted,
            boolean compressed,
            VirusScanStatus virusScanStatus,
            UUID contentHashDupOf,
            boolean duplicate,
            Instant createdAt,
            Instant updatedAt,
            Instant retainUntil) {
    }

    public record DocumentMetadataResponse(
            UUID id,
            String originalFileName,
            String contentType,
            String extension,
            long sizeBytes,
            String checksumSha256,
            StorageProviderType storageProvider,
            DocumentLifecycleState lifecycleState,
            int versionNumber,
            boolean encrypted,
            boolean compressed,
            VirusScanStatus virusScanStatus,
            UUID contentHashDupOf,
            Instant createdAt,
            Instant updatedAt,
            Instant retainUntil) {
    }

    public record DownloadDescriptorResponse(
            UUID documentId, String token, String url, Instant expiresAt) {
    }
}
