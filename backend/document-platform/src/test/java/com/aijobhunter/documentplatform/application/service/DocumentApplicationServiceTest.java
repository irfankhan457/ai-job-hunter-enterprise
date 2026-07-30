package com.aijobhunter.documentplatform.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.documentplatform.application.mapper.DocumentMapper;
import com.aijobhunter.documentplatform.application.port.BlobStoragePort;
import com.aijobhunter.documentplatform.application.port.ChecksumPort;
import com.aijobhunter.documentplatform.application.port.CompressionPort;
import com.aijobhunter.documentplatform.application.port.DocumentAuditPort;
import com.aijobhunter.documentplatform.application.port.DocumentRepositoryPort;
import com.aijobhunter.documentplatform.application.port.DownloadUrlPort;
import com.aijobhunter.documentplatform.application.port.EncryptionPort;
import com.aijobhunter.documentplatform.application.port.MimeDetectionPort;
import com.aijobhunter.documentplatform.application.port.RetentionPolicyPort;
import com.aijobhunter.documentplatform.application.port.StorageMetricsPort;
import com.aijobhunter.documentplatform.application.port.VirusScanPort;
import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DocumentApplicationServiceTest {

    @Mock
    DocumentRepositoryPort repository;
    @Mock
    BlobStoragePort blobStorage;
    @Mock
    MimeDetectionPort mimeDetection;
    @Mock
    ChecksumPort checksumPort;
    @Mock
    VirusScanPort virusScanPort;
    @Mock
    EncryptionPort encryptionPort;
    @Mock
    CompressionPort compressionPort;
    @Mock
    DocumentAuditPort auditPort;
    @Mock
    StorageMetricsPort metricsPort;
    @Mock
    DownloadUrlPort downloadUrlPort;
    @Mock
    RetentionPolicyPort retentionPolicy;

    DocumentApplicationService service;
    UserPrincipal principal;

    @BeforeEach
    void setUp() {
        when(retentionPolicy.retainUntil(any())).thenReturn(Optional.of(Instant.now().plus(Duration.ofDays(30))));
        DocumentMapper mapper = new DocumentMapper(retentionPolicy);
        service = new DocumentApplicationService(
                repository,
                blobStorage,
                mimeDetection,
                checksumPort,
                virusScanPort,
                encryptionPort,
                compressionPort,
                auditPort,
                metricsPort,
                downloadUrlPort,
                mapper);
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@ex.com", "x", true, Set.of("CANDIDATE"));
    }

    @Test
    void uploadStoresAndAudits() {
        byte[] body = "hello resume".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "notes.txt", "text/plain", body);

        when(mimeDetection.detect(anyString(), any(), anyString()))
                .thenReturn(new MimeDetectionPort.DetectionResult("text/plain", "txt", true));
        when(checksumPort.sha256Hex(any())).thenReturn("abc123");
        when(compressionPort.compress(any())).thenReturn(new CompressionPort.TransformResult(new ByteArrayInputStream(body), false));
        when(encryptionPort.transformOutbound(any()))
                .thenReturn(new EncryptionPort.TransformResult(new ByteArrayInputStream(body), false));
        when(blobStorage.providerType()).thenReturn(StorageProviderType.LOCAL);
        when(blobStorage.store(anyString(), any(), anyLong(), anyString()))
                .thenReturn(new BlobStoragePort.StoredObject("key", body.length, "text/plain"));
        when(repository.findActiveByChecksum(any(), anyString())).thenReturn(Optional.empty());
        when(virusScanPort.scan(any(), anyString())).thenReturn(VirusScanPort.ScanResult.skipped("noop"));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.upload(principal, file);
        assertEquals("notes.txt", response.originalFileName());
        assertEquals("text/plain", response.contentType());
        assertEquals("abc123", response.checksumSha256());
        verify(auditPort).record(any(), any(), any(), org.mockito.ArgumentMatchers.eq("document.upload"), anyString());
        verify(metricsPort).recordUpload(StorageProviderType.LOCAL, body.length, true);
    }

    @Test
    void uploadRejectsUnsupported() {
        MockMultipartFile file =
                new MockMultipartFile("file", "x.exe", "application/octet-stream", new byte[] {1, 2, 3});
        when(mimeDetection.detect(anyString(), any(), anyString()))
                .thenReturn(new MimeDetectionPort.DetectionResult("application/octet-stream", "exe", false));
        ApiException ex = assertThrows(ApiException.class, () -> service.upload(principal, file));
        assertEquals(400, ex.getStatus().value());
    }

    @Test
    void marksDuplicateWhenChecksumExists() {
        byte[] body = "same".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", body);
        UUID existingId = UUID.randomUUID();
        StoredDocument existing = new StoredDocument(
                existingId,
                principal.getTenantId(),
                principal.getUserId(),
                "old.txt",
                "text/plain",
                "txt",
                4,
                "hash",
                StorageProviderType.LOCAL,
                "old");

        when(mimeDetection.detect(anyString(), any(), anyString()))
                .thenReturn(new MimeDetectionPort.DetectionResult("text/plain", "txt", true));
        when(checksumPort.sha256Hex(any())).thenReturn("hash");
        when(compressionPort.compress(any()))
                .thenReturn(new CompressionPort.TransformResult(new ByteArrayInputStream(body), false));
        when(encryptionPort.transformOutbound(any()))
                .thenReturn(new EncryptionPort.TransformResult(new ByteArrayInputStream(body), false));
        when(blobStorage.providerType()).thenReturn(StorageProviderType.LOCAL);
        when(blobStorage.store(anyString(), any(), anyLong(), anyString()))
                .thenReturn(new BlobStoragePort.StoredObject("k", 4, "text/plain"));
        when(repository.findActiveByChecksum(principal.getTenantId(), "hash")).thenReturn(Optional.of(existing));
        when(virusScanPort.scan(any(), anyString())).thenReturn(VirusScanPort.ScanResult.clean());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.upload(principal, file);
        assertTrue(response.duplicate());
        assertEquals(existingId, response.contentHashDupOf());
    }
}
