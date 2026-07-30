package com.aijobhunter.documentplatform.application.port;

import java.io.InputStream;
import java.util.Optional;

/**
 * Abstraction only — no real thumbnail generation in this phase.
 */
public interface ThumbnailPort {

    Optional<byte[]> generateThumbnail(InputStream content, String contentType);
}
