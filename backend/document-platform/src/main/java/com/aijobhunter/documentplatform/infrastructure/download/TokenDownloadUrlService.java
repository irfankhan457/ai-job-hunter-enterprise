package com.aijobhunter.documentplatform.infrastructure.download;

import com.aijobhunter.documentplatform.application.port.BlobStoragePort;
import com.aijobhunter.documentplatform.application.port.DocumentRepositoryPort;
import com.aijobhunter.documentplatform.application.port.DownloadUrlPort;
import com.aijobhunter.documentplatform.domain.model.DownloadToken;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TokenDownloadUrlService implements DownloadUrlPort {

    private final DocumentRepositoryPort repository;
    private final BlobStoragePort blobStorage;
    private final String publicBasePath;

    public TokenDownloadUrlService(
            DocumentRepositoryPort repository,
            BlobStoragePort blobStorage,
            @Value("${app.documents.download.base-path:/api/v1/documents}") String publicBasePath) {
        this.repository = repository;
        this.blobStorage = blobStorage;
        this.publicBasePath = publicBasePath.endsWith("/")
                ? publicBasePath.substring(0, publicBasePath.length() - 1)
                : publicBasePath;
    }

    @Override
    public ExpiringDownload create(StoredDocument document, UUID actorUserId, Duration ttl) {
        Duration effective = ttl == null || ttl.isNegative() || ttl.isZero() ? Duration.ofMinutes(15) : ttl;
        Instant expiresAt = Instant.now().plus(effective);

        // Prefer native storage pre-signed URL when available (S3-compatible)
        var nativeUrl = blobStorage.createExpiringDownloadUrl(document.getStorageKey(), effective);
        if (nativeUrl.isPresent()) {
            String token = UUID.randomUUID().toString().replace("-", "");
            repository.saveToken(new DownloadToken(
                    UUID.randomUUID(),
                    document.getId(),
                    document.getTenantId(),
                    DownloadUrlPort.sha256(token),
                    expiresAt,
                    actorUserId));
            return new ExpiringDownload(token, nativeUrl.get(), expiresAt);
        }

        String rawToken = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        repository.saveToken(new DownloadToken(
                UUID.randomUUID(),
                document.getId(),
                document.getTenantId(),
                DownloadUrlPort.sha256(rawToken),
                expiresAt,
                actorUserId));
        String url = publicBasePath + "/" + document.getId() + "/download?token=" + rawToken;
        return new ExpiringDownload(rawToken, url, expiresAt);
    }
}
