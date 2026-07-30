# ADR 005: Document Platform bounded context

## Status

Accepted

## Context

AI Job Hunter needs a reusable place to store candidate/resume and other files with production controls (checksums, MIME validation, soft delete, audit, retention hooks) without coupling storage to resume parsing or AI.

## Decision

1. Add Maven module **`document-platform`** as a hexagonal bounded context.  
2. Do **not** modify agent modules or `profile-intelligence` in this phase.  
3. Persist metadata in **`dp_*`** tables via Flyway **V3**.  
4. Expose REST under **`/api/v1/documents`**.  
5. Provide **`BlobStoragePort`** with **local** default and **S3-compatible** adapter interface (swappable implementation).  
6. Offer **interfaces** for virus scan, encryption, compression, thumbnail, OCR, and retention—default NoOp/skip adapters.  
7. **Do not** parse document content or extract resume fields here.

## Consequences

- **Positive:** Clear storage BC; future OCR/AI can consume blobs via ports without rewriting storage.  
- **Negative:** Real S3/virus/encryption products require later adapters.  
- **Follow-up:** Wire profile resume metadata `storage_key` to document IDs; hard-delete worker using retention policy.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Store only on profile aggregate | Mixes concerns; harder multi-file and retention |
| Full AWS SDK now | Extra ops cost; in-memory S3-compatible interface suffices for contract |
| Parse on upload | Out of scope; Phase explicitly forbids parsing/AI |
