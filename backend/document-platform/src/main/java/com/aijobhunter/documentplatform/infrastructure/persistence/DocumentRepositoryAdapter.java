package com.aijobhunter.documentplatform.infrastructure.persistence;

import com.aijobhunter.documentplatform.application.port.DocumentRepositoryPort;
import com.aijobhunter.documentplatform.domain.model.DownloadToken;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DocumentRepositoryAdapter implements DocumentRepositoryPort {

    private final SpringDataDocumentRepository documents;
    private final SpringDataDownloadTokenRepository tokens;

    public DocumentRepositoryAdapter(
            SpringDataDocumentRepository documents, SpringDataDownloadTokenRepository tokens) {
        this.documents = documents;
        this.tokens = tokens;
    }

    @Override
    public StoredDocument save(StoredDocument document) {
        return documents.save(document);
    }

    @Override
    public Optional<StoredDocument> findByIdAndTenant(UUID id, UUID tenantId) {
        return documents.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId);
    }

    @Override
    public Optional<StoredDocument> findActiveByChecksum(UUID tenantId, String checksumSha256) {
        return documents.findFirstByTenantIdAndChecksumSha256AndDeletedAtIsNullOrderByCreatedAtAsc(
                tenantId, checksumSha256);
    }

    @Override
    public DownloadToken saveToken(DownloadToken token) {
        return tokens.save(token);
    }

    @Override
    public Optional<DownloadToken> findTokenByHash(String tokenHash) {
        return tokens.findByTokenHash(tokenHash);
    }
}
