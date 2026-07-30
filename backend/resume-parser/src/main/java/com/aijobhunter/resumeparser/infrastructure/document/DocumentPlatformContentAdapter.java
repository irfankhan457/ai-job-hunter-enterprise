package com.aijobhunter.resumeparser.infrastructure.document;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.documentplatform.application.port.BlobStoragePort;
import com.aijobhunter.documentplatform.application.port.CompressionPort;
import com.aijobhunter.documentplatform.application.port.DocumentRepositoryPort;
import com.aijobhunter.documentplatform.application.port.EncryptionPort;
import com.aijobhunter.documentplatform.domain.model.DocumentLifecycleState;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import com.aijobhunter.resumeparser.application.port.DocumentContentPort;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Consumes documents exclusively through Document Platform ports (no local upload/storage).
 */
@Component
public class DocumentPlatformContentAdapter implements DocumentContentPort {

    private final DocumentRepositoryPort documentRepository;
    private final BlobStoragePort blobStorage;
    private final EncryptionPort encryptionPort;
    private final CompressionPort compressionPort;

    public DocumentPlatformContentAdapter(
            DocumentRepositoryPort documentRepository,
            BlobStoragePort blobStorage,
            EncryptionPort encryptionPort,
            CompressionPort compressionPort) {
        this.documentRepository = documentRepository;
        this.blobStorage = blobStorage;
        this.encryptionPort = encryptionPort;
        this.compressionPort = compressionPort;
    }

    @Override
    public DocumentContent load(UserPrincipal principal, UUID documentId) {
        StoredDocument doc = documentRepository
                .findByIdAndTenant(documentId, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Document not found: " + documentId));

        if (doc.getLifecycleState() == DocumentLifecycleState.QUARANTINED) {
            throw ApiException.forbidden("Document is quarantined and cannot be parsed");
        }
        if (doc.getLifecycleState() == DocumentLifecycleState.DELETED || doc.isDeleted()) {
            throw ApiException.notFound("Document not found: " + documentId);
        }

        boolean elevated = principal.getRoles().contains("ORG_OWNER")
                || principal.getRoles().contains("ORG_ADMIN")
                || principal.getRoles().contains("RECRUITER")
                || principal.getRoles().contains("PLATFORM_ADMIN");
        if (!elevated && !doc.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to parse another user's document");
        }

        InputStream raw = blobStorage.open(doc.getStorageKey());
        InputStream stream = encryptionPort.transformInbound(raw).stream();
        stream = compressionPort.decompress(stream).stream();

        return new DocumentContent(
                doc.getId(),
                doc.getOriginalFileName(),
                doc.getContentType(),
                doc.getExtension(),
                doc.getStorageKey(),
                stream,
                doc.getSizeBytes());
    }
}
