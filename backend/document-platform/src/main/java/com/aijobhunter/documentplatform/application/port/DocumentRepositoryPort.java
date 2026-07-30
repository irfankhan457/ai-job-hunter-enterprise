package com.aijobhunter.documentplatform.application.port;

import com.aijobhunter.documentplatform.domain.model.DownloadToken;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepositoryPort {

    StoredDocument save(StoredDocument document);

    Optional<StoredDocument> findByIdAndTenant(UUID id, UUID tenantId);

    Optional<StoredDocument> findActiveByChecksum(UUID tenantId, String checksumSha256);

    DownloadToken saveToken(DownloadToken token);

    Optional<DownloadToken> findTokenByHash(String tokenHash);
}
