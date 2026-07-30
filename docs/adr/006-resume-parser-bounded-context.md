# ADR 006: Resume Parser bounded context

## Status

Accepted

## Context

The platform needs structured resume data for profiles without coupling parsing to storage or AI providers. Document Platform already owns blobs; Profile Intelligence owns the canonical profile.

## Decision

1. Add **`resume-parser`** as a hexagonal Maven module.  
2. **Do not modify** agent modules, document-platform, or profile-intelligence source in this phase.  
3. Load bytes only through **`DocumentContentPort`** implemented by **`DocumentPlatformContentAdapter`** (repository + blob + crypto/compression ports).  
4. Support **PDF (PDFBox), DOCX (POI), TXT (UTF-8)** with pluggable `TextExtractionPort` adapters.  
5. Use a **deterministic** pipeline: extract → normalize → section detect → entity extract → confidence score.  
6. Persist parse results in **`rp_parse_results`** (Flyway V4).  
7. Optionally **sync** into Profile Intelligence via `ProfileSyncPort`.  
8. **Forbid** LLM/AI dependencies and direct file upload endpoints in this BC.

## Consequences

- **Positive:** Clear separation; storage remains single-sourced; profiles stay consistent.  
- **Negative:** Heuristic extraction will miss edge-case layouts (acceptable without AI).  
- **Follow-up:** Improve section heuristics; optional OCR via document-platform abstraction later.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Parse on upload in document-platform | Couples storage to NLP |
| Call OpenAI for extraction | Explicitly forbidden |
| Duplicate file storage in resume-parser | Violates architecture |
