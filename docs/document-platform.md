# Document Platform

**Module:** `backend/document-platform`  
**Package:** `com.aijobhunter.documentplatform`  
**Phase:** 6  

Production-grade document storage platform: metadata, bytes, lifecycle, and security hooks.  
**No document parsing. No AI. No resume extraction.**

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web          ← DocumentController
application/
  service                   ← DocumentApplicationService
  dto / mapper
  port                      ← storage, mime, checksum, virus, crypto, compression,
                               thumbnail, OCR, retention, audit, metrics, download URL
domain/model                ← StoredDocument aggregate, versions, tokens, audit
infrastructure/
  storage                   ← LocalBlobStorage, S3CompatibleBlobStorage
  mime / checksum / ...     ← default adapters (NoOp where not configured)
  persistence               ← Spring Data JPA
config                      ← DocumentPlatformConfiguration
resources/db/migration      ← Flyway V3 (dp_*)
```

---

## Capabilities (20)

| # | Capability | Implementation |
|---|------------|----------------|
| 1 | Document aggregate | `StoredDocument` |
| 2 | Storage abstraction | `BlobStoragePort` |
| 3 | Storage providers | `LocalBlobStorage`, `S3CompatibleBlobStorage` |
| 4 | File metadata | columns on `dp_documents` |
| 5 | MIME detection | `MagicBytesMimeDetector` |
| 6 | Checksum SHA-256 | `Sha256ChecksumCalculator` |
| 7 | Duplicate detection | same tenant + checksum |
| 8 | Versioning | `dp_document_versions` + `version_number` |
| 9 | Soft delete | `deleted_at` + lifecycle DELETED |
| 10 | Download tokens | `dp_download_tokens` |
| 11 | Expiring URLs | `DownloadUrlPort` / `TokenDownloadUrlService` (+ S3 pre-sign hook) |
| 12 | Virus scan interface | `VirusScanPort` / `NoOpVirusScanner` |
| 13 | Encryption interface | `EncryptionPort` / `NoOpEncryptionPort` |
| 14 | Compression interface | `CompressionPort` / `NoOpCompressionPort` |
| 15 | Thumbnail abstraction | `ThumbnailPort` / NoOp |
| 16 | OCR abstraction | `OcrPort` / NoOp (no extraction) |
| 17 | Document lifecycle | UPLOADING → STORED → SCANNING → AVAILABLE / QUARANTINED / ARCHIVED / DELETED |
| 18 | Audit trail | `DocumentAuditPort` → `dp_document_audit` |
| 19 | Storage metrics | `StorageMetricsPort` / in-memory |
| 20 | Retention policy | `RetentionPolicyPort` / default days |

### Supported uploads

- PDF (`application/pdf`)
- DOCX (OOXML / ZIP magic)
- TXT (`text/plain`)

Max size: 25 MB (service guard).

---

## REST API

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/documents` | multipart upload (`file`) |
| GET | `/api/v1/documents/{id}` | document record |
| DELETE | `/api/v1/documents/{id}` | soft delete |
| GET | `/api/v1/documents/{id}/metadata` | metadata only |
| GET | `/api/v1/documents/{id}/download` | stream bytes (`?token=` optional) |
| POST | `/api/v1/documents/{id}/download-link` | expiring token/URL |

OpenAPI: springdoc tag **Document Platform** + `docs/openapi-document-platform.yaml`.

---

## Sequence: upload

```mermaid
sequenceDiagram
  participant C as Client
  participant API as DocumentController
  participant S as DocumentApplicationService
  participant MIME as MimeDetectionPort
  participant HASH as ChecksumPort
  participant ST as BlobStoragePort
  participant VS as VirusScanPort
  participant R as DocumentRepository
  participant A as DocumentAuditPort
  participant M as StorageMetricsPort

  C->>API: POST /api/v1/documents (multipart)
  API->>S: upload(principal, file)
  S->>MIME: detect(name, header, clientType)
  alt unsupported
    S-->>C: 400
  end
  S->>HASH: sha256
  S->>ST: store(key, stream)
  S->>M: recordUpload
  S->>R: findActiveByChecksum (duplicate?)
  S->>VS: scan
  S->>R: save(StoredDocument)
  S->>A: document.upload
  S-->>C: 201 DocumentResponse
```

---

## Sequence: download

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant R as Repository
  participant ST as BlobStorage
  participant A as Audit
  participant M as Metrics

  C->>API: GET /documents/{id}/download?token=
  API->>S: download
  S->>R: findByIdAndTenant
  opt token present
    S->>R: findTokenByHash / validate expiry
  end
  S->>ST: open(storageKey)
  S->>M: recordDownload
  S->>A: document.download
  S-->>C: 200 application stream
```

---

## Configuration

| Property | Default | Meaning |
|----------|---------|---------|
| `app.documents.storage.provider` | `local` | `local` or `s3` |
| `app.documents.storage.local-root` | `${java.io.tmpdir}/aijh-documents` | local root |
| `app.documents.retention.days` | `365` | retention policy |
| `app.documents.download.base-path` | `/api/v1/documents` | token URL prefix |

---

## Database

Flyway `V3__document_platform_schema.sql`:

- `dp_documents`
- `dp_document_versions`
- `dp_download_tokens`
- `dp_document_audit`

---

## Non-goals

- Resume parsing / skill extraction  
- LLM / AI classification  
- Job matching / ATS  

---

## Tests

```bash
mvn -pl document-platform -am test
```

- Unit: MIME, checksum, domain, application service  
- Integration: H2 + local storage MockMvc  
- Flyway: Testcontainers PostgreSQL when Docker available  

---

## ADR

See [ADR 005](./adr/005-document-platform-bounded-context.md).
