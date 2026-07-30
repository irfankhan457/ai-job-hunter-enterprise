package com.aijobhunter.documentplatform.application.port;

import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import java.io.InputStream;
import java.util.Optional;

/**
 * Storage abstraction for document bytes.
 */
public interface BlobStoragePort {

    StorageProviderType providerType();

    StoredObject store(String key, InputStream content, long sizeBytes, String contentType);

    InputStream open(String key);

    void delete(String key);

    boolean exists(String key);

    record StoredObject(String key, long sizeBytes, String contentType) {
    }

    /**
     * Optional pre-signed / expiring URL for clients that can fetch directly from object storage.
     */
    default Optional<String> createExpiringDownloadUrl(String key, java.time.Duration ttl) {
        return Optional.empty();
    }
}
