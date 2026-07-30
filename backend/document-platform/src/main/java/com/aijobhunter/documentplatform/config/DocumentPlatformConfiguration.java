package com.aijobhunter.documentplatform.config;

import com.aijobhunter.documentplatform.application.mapper.DocumentMapper;
import com.aijobhunter.documentplatform.application.service.DocumentApplicationService;
import com.aijobhunter.documentplatform.infrastructure.audit.JpaDocumentAudit;
import com.aijobhunter.documentplatform.infrastructure.checksum.Sha256ChecksumCalculator;
import com.aijobhunter.documentplatform.infrastructure.compression.NoOpCompressionPort;
import com.aijobhunter.documentplatform.infrastructure.crypto.NoOpEncryptionPort;
import com.aijobhunter.documentplatform.infrastructure.download.TokenDownloadUrlService;
import com.aijobhunter.documentplatform.infrastructure.metrics.InMemoryStorageMetrics;
import com.aijobhunter.documentplatform.infrastructure.mime.MagicBytesMimeDetector;
import com.aijobhunter.documentplatform.infrastructure.ocr.NoOpOcrPort;
import com.aijobhunter.documentplatform.infrastructure.persistence.DocumentRepositoryAdapter;
import com.aijobhunter.documentplatform.infrastructure.retention.DefaultRetentionPolicy;
import com.aijobhunter.documentplatform.infrastructure.scan.NoOpVirusScanner;
import com.aijobhunter.documentplatform.infrastructure.storage.LocalBlobStorage;
import com.aijobhunter.documentplatform.infrastructure.thumbnail.NoOpThumbnailPort;
import com.aijobhunter.documentplatform.infrastructure.web.DocumentController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
        DocumentApplicationService.class,
        DocumentMapper.class,
        DocumentRepositoryAdapter.class,
        DocumentController.class,
        LocalBlobStorage.class,
        MagicBytesMimeDetector.class,
        Sha256ChecksumCalculator.class,
        NoOpVirusScanner.class,
        NoOpEncryptionPort.class,
        NoOpCompressionPort.class,
        NoOpThumbnailPort.class,
        NoOpOcrPort.class,
        DefaultRetentionPolicy.class,
        InMemoryStorageMetrics.class,
        JpaDocumentAudit.class,
        TokenDownloadUrlService.class
})
public class DocumentPlatformConfiguration {
}
