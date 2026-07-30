package com.aijobhunter.resumeparser.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.io.InputStream;
import java.util.UUID;

/**
 * Reads document bytes exclusively via Document Platform (no direct file upload path).
 */
public interface DocumentContentPort {

    DocumentContent load(UserPrincipal principal, UUID documentId);

    record DocumentContent(
            UUID documentId,
            String originalFileName,
            String contentType,
            String extension,
            String storageKey,
            InputStream contentStream,
            long sizeBytes) {
    }
}
