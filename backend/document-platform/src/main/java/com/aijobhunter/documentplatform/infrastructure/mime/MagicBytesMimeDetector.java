package com.aijobhunter.documentplatform.infrastructure.mime;

import com.aijobhunter.documentplatform.application.port.MimeDetectionPort;
import com.aijobhunter.documentplatform.domain.model.SupportedDocumentType;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class MagicBytesMimeDetector implements MimeDetectionPort {

    @Override
    public DetectionResult detect(String originalFileName, byte[] headerBytes, String clientContentType) {
        Optional<SupportedDocumentType> byName = SupportedDocumentType.fromFileName(originalFileName);
        if (byName.isEmpty()) {
            String ext = extensionOf(originalFileName);
            String ct = clientContentType == null ? "application/octet-stream" : clientContentType;
            return new DetectionResult(ct, ext, false);
        }

        SupportedDocumentType type = byName.get();
        if (!magicCompatible(type, headerBytes)) {
            return new DetectionResult(
                    clientContentType == null ? "application/octet-stream" : clientContentType,
                    type.extension(),
                    false);
        }
        return new DetectionResult(type.contentType(), type.extension(), true);
    }

    private static boolean magicCompatible(SupportedDocumentType type, byte[] header) {
        if (header == null || header.length == 0) {
            // Require real magic for structured formats; empty payload is not a valid PDF/DOCX
            return type == SupportedDocumentType.TXT;
        }
        return switch (type) {
            case PDF -> isPdf(header);
            case DOCX -> isZip(header);
            case TXT -> !isPdf(header) && !isZip(header) && !isPeExecutable(header);
        };
    }

    private static boolean isPdf(byte[] header) {
        return header.length >= 4
                && header[0] == '%'
                && header[1] == 'P'
                && header[2] == 'D'
                && header[3] == 'F';
    }

    private static boolean isZip(byte[] header) {
        return header.length >= 2 && header[0] == 'P' && header[1] == 'K';
    }

    private static boolean isPeExecutable(byte[] header) {
        return header.length >= 2 && header[0] == 'M' && header[1] == 'Z';
    }

    private static String extensionOf(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "bin";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
