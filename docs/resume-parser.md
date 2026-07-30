# Resume Parser Engine

**Module:** `backend/resume-parser`  
**Package:** `com.aijobhunter.resumeparser`  
**Phase:** 7  

Deterministic resume parsing engine.  
**No AI. No LLM. No OpenAI.**  
Documents are loaded **only** from the Document Platform.

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web              ← ResumeParserController
application/
  service                       ← ResumeParserApplicationService
  pipeline                      ← Normalize → Sections → Entities → Confidence
  dto / mapper
  port                          ← DocumentContentPort, TextExtractionPort,
                                  ResumeParseRepositoryPort, ProfileSyncPort
domain/model                    ← CandidateResumeModel, ResumeParseResult, record
infrastructure/
  document                      ← DocumentPlatformContentAdapter
  extract                       ← PDFBox, POI DOCX, UTF-8 TXT
  profile                       ← ProfileIntelligenceSyncAdapter
  persistence                   ← Spring Data JPA (rp_parse_results)
config
resources/db/migration          ← Flyway V4
```

---

## Pipeline

```
Document Platform (dp_documents + blob)
        ↓  DocumentContentPort
   Extract Text (PDFBox / POI / UTF-8)
        ↓
   Normalize
        ↓
   Section Detection
        ↓
   Entity Extraction (regex/heuristics)
        ↓
   CandidateResumeModel + confidence + warnings + metadata
        ↓
   Persist rp_parse_results
        ↓ (optional)
   Profile Intelligence sync
```

---

## Extracted fields

Full name, email, phone, location, LinkedIn, GitHub, portfolio, summary, skills, technical skills, soft skills, experience (company, designation, dates, description), education, certifications, languages, projects, awards, publications, patents, achievements.

---

## Output

`ResumeParseResult` / API `ParseResponse`:

| Field | Description |
|-------|-------------|
| parseId | Stored result id |
| documentId | Document Platform id |
| status | SUCCEEDED / PARTIAL / FAILED |
| confidenceScore | 0–1 deterministic score |
| warnings | Missing-field / quality notes |
| parsingMetadata | adapter, durations, lengths |
| resume | structured model |
| profileId | set when synced |

---

## REST

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/resume-parser/parse/{documentId}` | Parse document (`syncProfile` default true) |
| GET | `/api/v1/resume-parser/{parseId}` | Fetch prior result |

---

## Sequence: parse + profile sync

```mermaid
sequenceDiagram
  participant C as Client
  participant API as ResumeParserController
  participant S as ResumeParserApplicationService
  participant DP as DocumentContentPort
  participant Doc as Document Platform
  participant P as ResumeParsingPipeline
  participant R as ResumeParseRepository
  participant PI as ProfileSyncPort

  C->>API: POST /resume-parser/parse/{documentId}
  API->>S: parseDocument
  S->>DP: load(principal, documentId)
  DP->>Doc: find + open blob
  Doc-->>DP: stream + metadata
  DP-->>S: DocumentContent
  S->>P: parse(bytes, contentType)
  P-->>S: ResumeParseResult
  opt syncProfile
    S->>PI: syncToProfile
    PI-->>S: profileId
  end
  S->>R: save(parse record)
  S-->>C: ParseResponse
```

---

## Integration rules

1. **Never** accept raw multipart uploads in this module.  
2. **Never** implement storage; use `BlobStoragePort` via Document Platform only.  
3. Profile mapping uses public Profile Intelligence services/DTOs without modifying that module.

---

## Performance

Target: parse a ~5-page resume in **&lt; 500 ms** on a typical developer machine  
(excluding upload and remote DB/network). Covered by unit performance assertion on long TXT.

---

## Database

Flyway `V4__resume_parser_schema.sql` → `rp_parse_results`.

---

## Tests

```bash
mvn -pl resume-parser -am test
```

- Pipeline unit tests (normalize, sections, entities, performance)  
- Service unit test (mocked Document Platform + profile sync)  
- H2 integration: upload via Document Platform → parse → get  
- Flyway Testcontainers when Docker available  

---

## ADR

See [ADR 006](./adr/006-resume-parser-bounded-context.md).
