# Job Intelligence Engine

**Module:** `backend/job-intelligence`  
**Package:** `com.aijobhunter.jobintelligence`  
**Phase:** 10  

Normalizes job postings and produces explainable, ranked matches for Profile Intelligence candidates.

- AI only via **ai-platform**  
- Profiles only via **profile-intelligence** public APIs  
- Does **not** modify previous modules  

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web
application/
  service                 ← JobIntelligenceApplicationService
  pipeline                ← JobNormalizationEngine, JobMatchEngine
  dto / mapper
  port                    ← JobRepositoryPort, ProfileQueryPort, JobIntelligenceAIPort
domain/model              ← JobPosting, JobMatch, NormalizedJob, audits
infrastructure/
  profile / ai / persistence
config
resources/db/migration    ← Flyway V6 (ji_*)
```

---

## Capabilities (20)

| # | Capability | How |
|---|------------|-----|
| 1 | Job aggregate | `JobPosting` entity |
| 2 | Job normalization | title cleanup + content hash |
| 3 | Skill extraction | known-skill dictionary + aliases |
| 4 | Company extraction | request field + description heuristics |
| 5 | Salary extraction | regex ranges ($/USD/EUR/GBP, k) |
| 6 | Experience extraction | “N years experience” patterns |
| 7 | Remote detection | remote/WFH keywords |
| 8 | Visa detection | sponsorship / H1B keywords |
| 9 | Seniority detection | title + years heuristics |
| 10 | AI job classification | ai-platform prompt `job.intelligence.classify@1.0.0` |
| 11 | Candidate match score | weighted skills/seniority/experience/family/remote |
| 12 | Explainable match | deterministic breakdown + optional AI explanation |
| 13 | Missing skills | job skills − profile skills |
| 14 | Recommended learning | from missing skills |
| 15 | Interview probability | derived from match + skill/seniority |
| 16 | Priority score | match + remote + salary signal + interview |
| 17 | Job ranking | sort by priority, store `rank_position` |
| 18 | Duplicate detection | SHA-256 of title\|company\|description per tenant |
| 19 | Recommendation engine | batch match + ranked list |
| 20 | AI audit | `ji_ai_audit` rows |

---

## REST

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/job-intelligence/jobs` | Ingest/normalize job |
| POST | `/api/v1/job-intelligence/match/{profileId}` | Match + rank all tenant jobs |
| GET | `/api/v1/job-intelligence/matches/{profileId}` | List stored ranked matches |

---

## Sequence: ingest job

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant N as NormalizationEngine
  participant AI as JobIntelligenceAIPort
  participant AP as AI Platform
  participant R as Repository

  C->>API: POST /jobs
  API->>S: createJob
  S->>N: normalize(title, company, description)
  N-->>S: NormalizedJob + hash
  S->>R: findByContentHash
  alt duplicate
    S-->>C: existing JobResponse (duplicate=true)
  else new
    S->>AI: classify
    AI->>AP: chatWithFailover
    AP-->>AI: notes
    S->>R: saveJob + audit
    S-->>C: 201 JobResponse
  end
```

---

## Sequence: match profile

```mermaid
sequenceDiagram
  participant C as Client
  participant S as ApplicationService
  participant P as Profile Intelligence
  participant M as JobMatchEngine
  participant AI as AI Platform
  participant R as Repository

  C->>S: match(profileId)
  S->>P: getProfile
  S->>R: listActiveJobs
  loop each job
    S->>M: match(profile, job)
    S->>AI: explainMatch (optional)
    S->>R: saveMatch
  end
  S->>R: rank by priorityScore
  S-->>C: MatchBatchResponse
```

---

## Database

Flyway `V6__job_intelligence_schema.sql`

- `ji_jobs`
- `ji_job_matches`
- `ji_ai_audit`

---

## Tests

```bash
mvn -pl job-intelligence -am test
```

---

## ADR

See [ADR 009](./adr/009-job-intelligence-bounded-context.md).
