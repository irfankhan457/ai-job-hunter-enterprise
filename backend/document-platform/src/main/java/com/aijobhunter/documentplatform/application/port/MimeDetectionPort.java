package com.aijobhunter.documentplatform.application.port;

public interface MimeDetectionPort {

    DetectionResult detect(String originalFileName, byte[] headerBytes, String clientContentType);

    record DetectionResult(String contentType, String extension, boolean supported) {
    }
}
