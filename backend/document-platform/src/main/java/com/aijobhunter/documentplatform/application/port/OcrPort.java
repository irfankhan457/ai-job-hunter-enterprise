package com.aijobhunter.documentplatform.application.port;

import java.io.InputStream;
import java.util.Optional;

/**
 * OCR abstraction — intentionally no extraction implementation.
 */
public interface OcrPort {

    Optional<String> extractText(InputStream content, String contentType);
}
