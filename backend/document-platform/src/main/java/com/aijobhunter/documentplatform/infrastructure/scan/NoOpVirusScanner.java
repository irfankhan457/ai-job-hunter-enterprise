package com.aijobhunter.documentplatform.infrastructure.scan;

import com.aijobhunter.documentplatform.application.port.VirusScanPort;
import java.io.InputStream;
import org.springframework.stereotype.Component;

@Component
public class NoOpVirusScanner implements VirusScanPort {

    @Override
    public ScanResult scan(InputStream content, String fileName) {
        return ScanResult.skipped("virus scanner not configured");
    }
}
