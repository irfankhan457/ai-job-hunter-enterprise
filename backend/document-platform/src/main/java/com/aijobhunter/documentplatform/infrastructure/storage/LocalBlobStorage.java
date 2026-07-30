package com.aijobhunter.documentplatform.infrastructure.storage;

import com.aijobhunter.documentplatform.application.port.BlobStoragePort;
import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.documents.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalBlobStorage implements BlobStoragePort {

    private final Path root;

    public LocalBlobStorage(
            @Value("${app.documents.storage.local-root:${java.io.tmpdir}/aijh-documents}") String rootPath) {
        this.root = Path.of(rootPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.root);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create local storage root: " + root, e);
        }
    }

    @Override
    public StorageProviderType providerType() {
        return StorageProviderType.LOCAL;
    }

    @Override
    public StoredObject store(String key, InputStream content, long sizeBytes, String contentType) {
        Path target = resolve(key);
        try {
            Files.createDirectories(target.getParent());
            try (OutputStream out = Files.newOutputStream(target)) {
                content.transferTo(out);
            }
            long size = Files.size(target);
            return new StoredObject(key, size, contentType);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store blob: " + key, e);
        }
    }

    @Override
    public InputStream open(String key) {
        try {
            return Files.newInputStream(resolve(key));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to open blob: " + key, e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to delete blob: " + key, e);
        }
    }

    @Override
    public boolean exists(String key) {
        return Files.isRegularFile(resolve(key));
    }

    @Override
    public Optional<String> createExpiringDownloadUrl(String key, Duration ttl) {
        // Local storage cannot mint external pre-signed URLs; application uses download tokens instead.
        return Optional.empty();
    }

    private Path resolve(String key) {
        Path resolved = root.resolve(key).normalize();
        if (!resolved.startsWith(root)) {
            throw new IllegalArgumentException("Storage key escapes root: " + key);
        }
        return resolved;
    }
}
