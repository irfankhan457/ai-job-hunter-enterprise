package com.aijobhunter.documentplatform.infrastructure.storage;

import com.aijobhunter.documentplatform.application.port.BlobStoragePort;
import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * S3-compatible storage adapter interface implementation (in-memory for unit/IT without AWS SDK).
 * Production deployments replace this bean with a real S3 client adapter implementing {@link BlobStoragePort}.
 */
@Component
@ConditionalOnProperty(name = "app.documents.storage.provider", havingValue = "s3")
public class S3CompatibleBlobStorage implements BlobStoragePort {

    private final Map<String, byte[]> objects = new ConcurrentHashMap<>();
    private final Map<String, String> contentTypes = new ConcurrentHashMap<>();

    @Override
    public StorageProviderType providerType() {
        return StorageProviderType.S3_COMPATIBLE;
    }

    @Override
    public StoredObject store(String key, InputStream content, long sizeBytes, String contentType) {
        try {
            byte[] data = content.readAllBytes();
            objects.put(key, data);
            contentTypes.put(key, contentType);
            return new StoredObject(key, data.length, contentType);
        } catch (IOException e) {
            throw new IllegalStateException("S3 store failed: " + key, e);
        }
    }

    @Override
    public InputStream open(String key) {
        byte[] data = objects.get(key);
        if (data == null) {
            throw new IllegalStateException("Object not found: " + key);
        }
        return new ByteArrayInputStream(data);
    }

    @Override
    public void delete(String key) {
        objects.remove(key);
        contentTypes.remove(key);
    }

    @Override
    public boolean exists(String key) {
        return objects.containsKey(key);
    }

    @Override
    public Optional<String> createExpiringDownloadUrl(String key, Duration ttl) {
        if (!objects.containsKey(key)) {
            return Optional.empty();
        }
        Instant exp = Instant.now().plus(ttl == null ? Duration.ofMinutes(15) : ttl);
        return Optional.of("s3-compatible://bucket/" + key + "?expires=" + exp.toEpochMilli());
    }
}
