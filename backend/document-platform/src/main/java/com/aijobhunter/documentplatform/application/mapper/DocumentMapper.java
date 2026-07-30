package com.aijobhunter.documentplatform.application.mapper;

import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DocumentMetadataResponse;
import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DocumentResponse;
import com.aijobhunter.documentplatform.application.port.RetentionPolicyPort;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {

    private final RetentionPolicyPort retentionPolicy;

    public DocumentMapper(RetentionPolicyPort retentionPolicy) {
        this.retentionPolicy = retentionPolicy;
    }

    public DocumentResponse toResponse(StoredDocument d) {
        Instant retainUntil = retentionPolicy.retainUntil(d).orElse(null);
        return new DocumentResponse(
                d.getId(),
                d.getTenantId(),
                d.getOwnerUserId(),
                d.getOriginalFileName(),
                d.getContentType(),
                d.getExtension(),
                d.getSizeBytes(),
                d.getChecksumSha256(),
                d.getStorageProvider(),
                d.getStorageKey(),
                d.getLifecycleState(),
                d.getVersionNumber(),
                d.isEncrypted(),
                d.isCompressed(),
                d.getVirusScanStatus(),
                d.getContentHashDupOf(),
                d.getContentHashDupOf() != null,
                d.getCreatedAt(),
                d.getUpdatedAt(),
                retainUntil);
    }

    public DocumentMetadataResponse toMetadata(StoredDocument d) {
        Instant retainUntil = retentionPolicy.retainUntil(d).orElse(null);
        return new DocumentMetadataResponse(
                d.getId(),
                d.getOriginalFileName(),
                d.getContentType(),
                d.getExtension(),
                d.getSizeBytes(),
                d.getChecksumSha256(),
                d.getStorageProvider(),
                d.getLifecycleState(),
                d.getVersionNumber(),
                d.isEncrypted(),
                d.isCompressed(),
                d.getVirusScanStatus(),
                d.getContentHashDupOf(),
                d.getCreatedAt(),
                d.getUpdatedAt(),
                retainUntil);
    }
}
