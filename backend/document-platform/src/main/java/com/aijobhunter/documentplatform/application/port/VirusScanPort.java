package com.aijobhunter.documentplatform.application.port;

import com.aijobhunter.documentplatform.domain.model.VirusScanStatus;
import java.io.InputStream;

public interface VirusScanPort {

    ScanResult scan(InputStream content, String fileName);

    record ScanResult(VirusScanStatus status, String detail) {
        public static ScanResult clean() {
            return new ScanResult(VirusScanStatus.CLEAN, "ok");
        }

        public static ScanResult skipped(String reason) {
            return new ScanResult(VirusScanStatus.SKIPPED, reason);
        }
    }
}
