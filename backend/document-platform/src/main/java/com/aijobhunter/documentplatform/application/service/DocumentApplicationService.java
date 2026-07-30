package com.aijobhunter.documentplatform.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DocumentMetadataResponse;
import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DocumentResponse;
import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DownloadDescriptorResponse;
import com.aijobhunter.documentplatform.application.mapper.DocumentMapper;
import com.aijobhunter.documentplatform.application.port.BlobStoragePort;
import com.aijobhunter.documentplatform.application.port.ChecksumPort;
import com.aijobhunter.documentplatform.application.port.CompressionPort;
import com.aijobhunter.documentplatform.application.port.DocumentAuditPort;
import com.aijobhunter.documentplatform.application.port.DocumentRepositoryPort;
import com.aijobhunter.documentplatform.application.port.DownloadUrlPort;
import com.aijobhunter.documentplatform.application.port.EncryptionPort;
import com.aijobhunter.documentplatform.application.port.MimeDetectionPort;
import com.aijobhunter.documentplatform.application.port.StorageMetricsPort;
import com.aijobhunter.documentplatform.application.port.VirusScanPort;
import com.aijobhunter.documentplatform.domain.model.DocumentLifecycleState;
import com.aijobhunter.documentplatform.domain.model.DownloadToken;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import com.aijobhunter.documentplatform.domain.model.VirusScanStatus;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentApplicationService {

    private static final long MAX_BYTES = 25L * 1024 * 1024;

    private final DocumentRepositoryPort repository;
    private final BlobStoragePort blobStorage;
    private final MimeDetectionPort mimeDetection;
    private final ChecksumPort checksumPort;
    private final VirusScanPort virusScanPort;
    private final EncryptionPort encryptionPort;
    private final CompressionPort compressionPort;
    private final DocumentAuditPort auditPort;
    private final StorageMetricsPort metricsPort;
    private final DownloadUrlPort downloadUrlPort;
    private final DocumentMapper mapper;

    public DocumentApplicationService(
            DocumentRepositoryPort repository,
            BlobStoragePort blobStorage,
            MimeDetectionPort mimeDetection,
            ChecksumPort checksumPort,
            VirusScanPort virusScanPort,
            EncryptionPort encryptionPort,
            CompressionPort compressionPort,
            DocumentAuditPort auditPort,
            StorageMetricsPort metricsPort,
            DownloadUrlPort downloadUrlPort,
            DocumentMapper mapper) {
        this.repository = repository;
        this.blobStorage = blobStorage;
        this.mimeDetection = mimeDetection;
        this.checksumPort = checksumPort;
        this.virusScanPort = virusScanPort;
        this.encryptionPort = encryptionPort;
        this.compressionPort = compressionPort;
        this.auditPort = auditPort;
        this.metricsPort = metricsPort;
        this.downloadUrlPort = downloadUrlPort;
        this.mapper = mapper;
    }

    @Transactional
    public DocumentResponse upload(UserPrincipal principal, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("File is required");
        }
        if (file.getSize() > MAX_BYTES) {
            throw ApiException.badRequest("File exceeds maximum size of 25MB");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw ApiException.badRequest("Unable to read upload");
        }

        String originalName = sanitizeDisplayName(file.getOriginalFilename());
        var detection = mimeDetection.detect(originalName, header(bytes), file.getContentType());
        if (!detection.supported()) {
            throw ApiException.badRequest(
                    "Unsupported document type. Allowed: PDF, DOCX, TXT. Detected: " + detection.contentType());
        }

        String checksum = checksumPort.sha256Hex(new ByteArrayInputStream(bytes));
        UUID documentId = UUID.randomUUID();
        String storageKey = principal.getTenantId() + "/" + documentId + "/" + sanitizeStorageSegment(originalName);

        InputStream pipeline = new ByteArrayInputStream(bytes);
        var compressed = compressionPort.compress(pipeline);
        pipeline = compressed.stream();
        var encrypted = encryptionPort.transformOutbound(pipeline);
        pipeline = encrypted.stream();

        try {
            blobStorage.store(storageKey, pipeline, bytes.length, detection.contentType());
            metricsPort.recordUpload(blobStorage.providerType(), bytes.length, true);
        } catch (RuntimeException ex) {
            metricsPort.recordUpload(blobStorage.providerType(), bytes.length, false);
            throw ex;
        }

        StoredDocument doc = new StoredDocument(
                documentId,
                principal.getTenantId(),
                principal.getUserId(),
                originalName,
                detection.contentType(),
                detection.extension(),
                bytes.length,
                checksum,
                blobStorage.providerType(),
                storageKey);
        doc.setCompressed(compressed.transformed());
        doc.setEncrypted(encrypted.transformed());
        doc.markStored();
        doc.markScanning();

        repository
                .findActiveByChecksum(principal.getTenantId(), checksum)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(documentId)) {
                        doc.markDuplicateOf(existing.getId());
                    }
                });

        VirusScanPort.ScanResult scan = virusScanPort.scan(new ByteArrayInputStream(bytes), originalName);
        if (scan.status() == VirusScanStatus.INFECTED) {
            doc.markQuarantined();
        } else {
            doc.markAvailable(scan.status() == VirusScanStatus.CLEAN ? VirusScanStatus.CLEAN : scan.status());
        }

        StoredDocument saved = repository.save(doc);
        auditPort.record(
                saved.getId(),
                principal.getTenantId(),
                principal.getUserId(),
                "document.upload",
                "name=" + originalName + ", size=" + bytes.length + ", checksum=" + checksum);
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DocumentResponse get(UserPrincipal principal, UUID id) {
        return mapper.toResponse(requireAccessible(principal, id));
    }

    @Transactional(readOnly = true)
    public DocumentMetadataResponse metadata(UserPrincipal principal, UUID id) {
        return mapper.toMetadata(requireAccessible(principal, id));
    }

    @Transactional
    public void delete(UserPrincipal principal, UUID id) {
        StoredDocument doc = requireAccessible(principal, id);
        doc.softDeleteLifecycle();
        repository.save(doc);
        // Soft delete keeps blob for retention; hard blob delete is retention-policy driven later.
        metricsPort.recordDelete(doc.getStorageProvider());
        auditPort.record(
                doc.getId(), principal.getTenantId(), principal.getUserId(), "document.delete", "soft-delete");
    }

    @Transactional
    public DownloadDescriptorResponse createDownloadLink(UserPrincipal principal, UUID id, Duration ttl) {
        StoredDocument doc = requireAccessible(principal, id);
        ensureDownloadable(doc);
        var expiring = downloadUrlPort.create(doc, principal.getUserId(), ttl);
        auditPort.record(
                doc.getId(),
                principal.getTenantId(),
                principal.getUserId(),
                "document.download_token",
                "expiresAt=" + expiring.expiresAt());
        return new DownloadDescriptorResponse(doc.getId(), expiring.token(), expiring.url(), expiring.expiresAt());
    }

    @Transactional
    public ResponseEntity<Resource> download(UserPrincipal principal, UUID id, String token) {
        StoredDocument doc = requireAccessible(principal, id);
        ensureDownloadable(doc);
        if (token != null && !token.isBlank()) {
            validateToken(doc, token);
        }
        InputStream raw = blobStorage.open(doc.getStorageKey());
        var decrypted = encryptionPort.transformInbound(raw);
        var decompressed = compressionPort.decompress(decrypted.stream());
        metricsPort.recordDownload(doc.getStorageProvider(), doc.getSizeBytes());
        auditPort.record(
                doc.getId(), principal.getTenantId(), principal.getUserId(), "document.download", "ok");

        InputStreamResource resource = new InputStreamResource(decompressed.stream());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDispositionAttachment(doc.getOriginalFileName()))
                .contentType(MediaType.parseMediaType(doc.getContentType()))
                .contentLength(doc.getSizeBytes())
                .body(resource);
    }

    private void validateToken(StoredDocument doc, String rawToken) {
        String hash = DownloadUrlPort.sha256(rawToken);
        DownloadToken token = repository
                .findTokenByHash(hash)
                .orElseThrow(() -> ApiException.forbidden("Invalid download token"));
        if (!token.getDocumentId().equals(doc.getId()) || !token.getTenantId().equals(doc.getTenantId())) {
            throw ApiException.forbidden("Download token does not match document");
        }
        if (token.isExpired(Instant.now())) {
            throw ApiException.forbidden("Download token expired");
        }
        token.markUsed(Instant.now());
        repository.saveToken(token);
    }

    private StoredDocument requireAccessible(UserPrincipal principal, UUID id) {
        StoredDocument doc = repository
                .findByIdAndTenant(id, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Document not found: " + id));
        if (isCandidateOnly(principal) && !doc.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's document");
        }
        return doc;
    }

    private static void ensureDownloadable(StoredDocument doc) {
        if (doc.getLifecycleState() == DocumentLifecycleState.QUARANTINED) {
            throw ApiException.forbidden("Document is quarantined");
        }
        if (doc.getLifecycleState() == DocumentLifecycleState.DELETED || doc.isDeleted()) {
            throw ApiException.notFound("Document not found");
        }
    }

    private static boolean isCandidateOnly(UserPrincipal principal) {
        var roles = principal.getRoles();
        boolean elevated = roles.contains("ORG_OWNER")
                || roles.contains("ORG_ADMIN")
                || roles.contains("RECRUITER")
                || roles.contains("PLATFORM_ADMIN");
        return !elevated;
    }

    private static byte[] header(byte[] bytes) {
        int n = Math.min(bytes.length, 512);
        byte[] h = new byte[n];
        System.arraycopy(bytes, 0, h, 0, n);
        return h;
    }

    /** Storage key segment: no path separators or odd characters. */
    private static String sanitizeStorageSegment(String name) {
        String base = name == null ? "upload.bin" : name;
        // Drop directory components if a client sends a path-like name
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0 && slash < base.length() - 1) {
            base = base.substring(slash + 1);
        }
        String cleaned = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        return cleaned.isBlank() ? "upload.bin" : cleaned;
    }

    /**
     * Display / persisted file name: strip CR/LF and control chars that could break HTTP headers
     * or logs, keep readable names.
     */
    static String sanitizeDisplayName(String name) {
        if (name == null || name.isBlank()) {
            return "upload.bin";
        }
        String base = name;
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0 && slash < base.length() - 1) {
            base = base.substring(slash + 1);
        }
        StringBuilder sb = new StringBuilder(Math.min(base.length(), 200));
        for (int i = 0; i < base.length() && sb.length() < 200; i++) {
            char c = base.charAt(i);
            if (c == '"' || c == '\'' || Character.isISOControl(c)) {
                continue;
            }
            sb.append(c);
        }
        String out = sb.toString().trim();
        return out.isEmpty() ? "upload.bin" : out;
    }

    /**
     * RFC 5987-friendly Content-Disposition; prevents header injection via crafted filenames.
     */
    static String contentDispositionAttachment(String originalFileName) {
        String safe = sanitizeDisplayName(originalFileName).replace("\\", "_");
        // ASCII fallback: strip non-token characters for the quoted filename
        String ascii = safe.replaceAll("[^\\x20-\\x7E]", "_").replace("\"", "");
        if (ascii.isBlank()) {
            ascii = "download.bin";
        }
        return "attachment; filename=\"" + ascii + "\"";
    }
}
