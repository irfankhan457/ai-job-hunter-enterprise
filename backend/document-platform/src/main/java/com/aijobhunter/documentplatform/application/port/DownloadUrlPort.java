package com.aijobhunter.documentplatform.application.port;

import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.UUID;

public interface DownloadUrlPort {

    /**
     * Creates an expiring download descriptor (token and/or absolute/relative URL).
     */
    ExpiringDownload create(StoredDocument document, UUID actorUserId, Duration ttl);

    record ExpiringDownload(String token, String url, java.time.Instant expiresAt) {
    }

    /** Token hashing used by application service and download adapter. */
    static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
