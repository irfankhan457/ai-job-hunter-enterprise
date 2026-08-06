# ADR 017: Cover Letter Intelligence bounded context

## Status

Accepted (Parts 1–5 complete; 16.5.1 production remediation applied)

## Context

Phase 16.5 requires a dedicated cover letter capability (profile + job scoped generation, versioning, templates, optimization, review/ATS, approval, audit) without embedding that responsibility into Application Management, Resume Optimizer, or AI Career Coach.

## Decision

1. Add **`backend/cover-letter-intelligence`** as a Gen-2 hexagonal Maven module.  
2. Domain model, domain events, repository ports/adapters, Flyway **V22–V25** (`cl_*`).  
3. Soft-delete + optimistic locking + tenant/owner isolation on the workspace aggregate.  
4. Application services, REST under `/api/v1/cover-letter-intelligence/**`, ACL adapters to Profile/Job/Company/Application.  
5. All generative AI exclusively via **`ai-platform`** (`AIChatGateway` + prompt catalog):  
   - `cover.letter.generate` v1.0.0  
   - `cover.letter.optimize` v1.0.0  
   - `cover.letter.review` v1.0.0 (explanation only; deterministic engines own ATS/quality scores)  
6. **16.5.1 production remediation:**  
   - AI calls outside DB transactions  
   - Dashboard aggregate version count (no N+1)  
   - Optional pagination (`page`/`size`/`sort`) without breaking unpaged list clients  
   - `Idempotency-Key` for generate/regenerate/optimize/review/approve  
   - Retention-ready purge ports (no scheduler)  
   - Version conflicts mapped to HTTP **409**  
7. ArchUnit: application/domain must not import foreign BC packages.

## Consequences

- **Positive:** Clear cover-letter BC; safe ACL integration; production-hardened write paths for AI.  
- **Negative:** History tables can grow; retention must be operated externally until a scheduler exists.  
- **Follow-up:** Angular UI, PDF/DOCX export, optional async generation (202 + poll) if p95 requires it.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Store cover letters only on Application Management | Applications should reference a version id, not own generation/version history |
| Extend Resume Optimizer | Optimizer is resume-specific; cover letters are job-tailored prose with different UX |
| Call OpenAI SDK from this BC | Violates ai-platform centralization (Phase 16 AI rule) |
