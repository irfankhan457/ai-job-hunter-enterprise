package com.aijobhunter.documentplatform.domain.model;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Allowed upload types for this platform (no parsing of content).
 */
public enum SupportedDocumentType {
    PDF("pdf", "application/pdf"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    TXT("txt", "text/plain");

    private final String extension;
    private final String contentType;

    SupportedDocumentType(String extension, String contentType) {
        this.extension = extension;
        this.contentType = contentType;
    }

    public String extension() {
        return extension;
    }

    public String contentType() {
        return contentType;
    }

    public static Optional<SupportedDocumentType> fromFileName(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return Optional.empty();
        }
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        for (SupportedDocumentType t : values()) {
            if (t.extension.equals(ext)) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }

    public static Set<String> allowedContentTypes() {
        return Set.of(PDF.contentType, DOCX.contentType, TXT.contentType, "application/octet-stream");
    }
}
