# Cover Letter Intelligence

**Module:** `backend/cover-letter-intelligence`  
**Package:** `com.aijobhunter.coverletterintelligence`  
**Phase:** 16.5 Parts 1–5 (+ 16.5.1 production remediation)  
**Flyway:** V22–V25 (`cl_*`)

Cover letter workspaces scoped to profile + job (optional company/application), with immutable version bodies, AI generation/optimization via `ai-platform`, quality/ATS scoring, review/approval, and export metadata (no file generation).

---

## Scope by part

| Part | Included |
|------|----------|
| **1** | Domain, events, repository ports/adapters, Flyway V22, ACL port interfaces |
| **2** | Application service, DTOs/mapper, ACL adapters, REST CRUD |
| **3** | AI generation engine (`cover.letter.generate` v1.0.0), generate/regenerate APIs |
| **4** | Optimization engine, quality/comparison, optimize APIs |
| **5** | Review/ATS engine, approve/reject, final + export-metadata, Flyway V24 |
| **16.5.1** | AI outside TX, dashboard aggregate count, pagination, idempotency, retention ports, 409 conflicts, docs |

---

## Architecture

```
application/service       ← CoverLetterApplicationService
application/pipeline      ← Generation / Optimization / Review engines
application/dto, mapper, support
application/port          ← repository + ACL + idempotency + retention ports
domain/model + event
infrastructure/
  persistence             ← Spring Data + adapters
  ai                      ← CoverLetterAIAdapter (AIChatGateway only)
  profile|job|company|application  ← ACL adapters
  web                     ← CoverLetterController
config                    ← CoverLetterIntelligenceConfiguration
resources/db/migration    ← V22–V25
```

### Aggregate root

- **`CoverLetterWorkspace`** — tenant + owner scoped; profileId + jobId required; review lifecycle status; final/approval metadata

### Entities

- `CoverLetterVersion` — immutable body snapshots (new row per generation/optimize)
- `CoverLetterTemplate`, `CoverLetterGeneration`, `CoverLetterFeedback`
- `CoverLetterOptimization`, `CoverLetterReview`, `CoverLetterAtsEvaluation`
- `CoverLetterAiAudit`, `CoverLetterIdempotencyRecord`

### Domain events

- `CoverLetterCreated`, `CoverLetterGenerated`, `CoverLetterUpdated`, `CoverLetterArchived`

---

## ACL ports

| Port | Upstream BC |
|------|-------------|
| `ProfileQueryPort` | Profile Intelligence |
| `JobQueryPort` | Job Intelligence |
| `CompanyQueryPort` | Company Intelligence |
| `ApplicationQueryPort` | Application Management |
| `CoverLetterAIPort` | AI Platform (adapter) |

Local snapshots only — never foreign entities in application/domain.

---

## AI prompts (ai-platform only)

| Prompt | Version | Role |
|--------|---------|------|
| `cover.letter.generate` | 1.0.0 | Wording enrichment of deterministic draft |
| `cover.letter.optimize` | 1.0.0 | Wording optimization of existing letter |
| `cover.letter.review` | 1.0.0 | Explain deterministic ATS/review scores (never calculate scores) |

AI calls run **outside** DB transactions; short write transactions persist after AI returns.

---

## REST

Base: `/api/v1/cover-letter-intelligence`

| Method | Path | Notes |
|--------|------|-------|
| POST | `/workspaces` | Create |
| GET | `/workspaces` | List; optional `page`/`size`/`sort` → `PageResponse` |
| GET/PUT/DELETE | `/workspaces/{id}` | Get / update / archive |
| GET | `/workspaces/{id}/versions` | Optional pagination |
| GET | `/workspaces/{id}/versions/{versionId}` | |
| POST | `/workspaces/{id}/generate` | Header `Idempotency-Key` optional |
| POST | `/workspaces/{id}/regenerate` | Idempotency-Key optional; 409 on version conflict |
| GET | `/workspaces/{id}/generated` | Optional pagination |
| POST | `/workspaces/{id}/optimize` | Idempotency-Key optional |
| GET | `/workspaces/{id}/quality` | |
| GET | `/workspaces/{id}/comparison` | |
| GET | `/workspaces/{id}/optimization-history` | Optional pagination |
| POST | `/workspaces/{id}/review` | Idempotency-Key optional |
| POST | `/workspaces/{id}/approve` | Idempotency-Key optional |
| POST | `/workspaces/{id}/reject` | |
| GET | `/workspaces/{id}/reviews` | Optional pagination |
| GET | `/workspaces/{id}/ats` | Latest |
| GET | `/workspaces/{id}/ats/history` | Paged ATS history |
| GET | `/workspaces/{id}/final` | |
| GET | `/workspaces/{id}/export-metadata` | Metadata only (no PDF/DOCX) |
| GET | `/templates` | |
| GET | `/dashboard` | Aggregate version counts (no N+1) |

Without `page`/`size`, list endpoints keep returning JSON **arrays** (backward compatible).

---

## Tables

`cl_workspaces`, `cl_versions`, `cl_templates`, `cl_generations`, `cl_feedback`, `cl_ai_audit`,  
`cl_optimizations`, `cl_reviews`, `cl_ats_evaluations`, `cl_idempotency_keys`

Soft-delete + optimistic locking (`row_version`) where applicable.

### Retention

`CoverLetterRetentionPort` provides purge-by-age for reviews, ATS evaluations, optimizations, AI audit, and idempotency keys. **No scheduler** is included — ops/jobs call the port.

---

## Security

- `@PreAuthorize` org member
- Tenant + owner validation on every workspace operation
- Approved workspaces block new versions (immutability of final selection)
