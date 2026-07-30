# Resume Optimization Engine

**Module:** `backend/resume-optimizer`  
**Package:** `com.aijobhunter.resumeoptimizer`  
**Phase:** 11  

AI-powered, job-specific resume optimization that produces explainable snapshots, scores, and change reports.

- AI only via **ai-platform** (`AIChatGateway` + versioned prompts)  
- Profiles via **profile-intelligence** public APIs only  
- Jobs via **job-intelligence** `JobRepositoryPort`  
- **Never** overwrites the original candidate profile  

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web
application/
  service                 ← ResumeOptimizerApplicationService
  pipeline                ← ResumeScoreEngine, ResumeOptimizationEngine, AtsKeywordCatalog
  dto / mapper
  port                    ← ProfileQueryPort, JobQueryPort, OptimizationRepositoryPort,
                            OptimizationAIPort, ResumeExportPort
domain/model              ← ResumeOptimizationRecord, OptimizedResume, ChangeReport, scores
infrastructure/
  profile / job / ai / export / persistence
config
resources/db/migration    ← Flyway V7 (ro_*)
```

---

## Capabilities (20)

| # | Capability | How |
|---|------------|-----|
| 1 | Resume optimization request | `POST .../optimize/{profileId}/{jobId}` |
| 2 | Job-specific optimization | Job keywords from title/description/skills drive changes |
| 3 | ATS keyword optimization | `AtsKeywordCatalog` + ATS section on snapshot |
| 4 | Missing keyword insertion suggestions | Insert into optimized skills + recommendations |
| 5 | Resume summary optimization | Deterministic + optional AI summary |
| 6 | Experience bullet enhancement | Action verbs + impact + keyword weave |
| 7 | Skills section optimization | Job-relevant reorder + missing keyword insert |
| 8 | Achievement wording improvement | Impact-oriented rewording |
| 9 | Resume score before | `ResumeScoreEngine` on original snapshot |
| 10 | Resume score after | Same engine on optimized snapshot |
| 11 | Change report | Section/type/before/after/rationale items |
| 12 | Explainable optimization | Deterministic explanation + AI explanation |
| 13 | Prompt versioning | `resume.optimizer.enrich@1.0.0` in PromptRegistry |
| 14 | AI audit | `ro_ai_audit` rows |
| 15 | Optimization history | `GET .../history/{profileId}` |
| 16 | Optimization versioning | `version_number` per profile+job |
| 17 | Rollback support | `POST .../{id}/rollback` marks version rolled back |
| 18 | Export abstraction | `ResumeExportPort` → JSON / MARKDOWN / TEXT |
| 19 | Optimization metrics | changeCount, scoreDelta, coverage delta, etc. |
| 20 | Optimization recommendations | Actionable follow-ups on report |

---

## REST

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/resume-optimizer/optimize/{profileId}/{jobId}` | Optimize snapshot for job |
| GET | `/api/v1/resume-optimizer/{optimizationId}` | Get stored report |
| GET | `/api/v1/resume-optimizer/history/{profileId}` | History for profile |
| POST | `/api/v1/resume-optimizer/{optimizationId}/rollback` | Rollback version marker |

Optional body on optimize:

```json
{ "exportFormat": "MARKDOWN", "parentOptimizationId": null }
```

### Output shape (summary)

- **Resume Optimization Report** — full `OptimizationResponse`
- **Optimized Resume** — `optimizedResume` snapshot (not written to profile)
- **Change Report** — `changeReport.changes[]`
- **Optimization Score** — `scores.scoreBefore` / `scoreAfter` / coverages

---

## Sequence: optimize

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant P as Profile Intelligence
  participant J as Job Intelligence
  participant E as OptimizationEngine
  participant SC as ScoreEngine
  participant AI as OptimizationAIPort
  participant AP as AI Platform
  participant X as ExportPort
  participant R as Repository

  C->>API: POST /optimize/{profileId}/{jobId}
  API->>S: optimize
  S->>P: getProfile
  P-->>S: ProfileResponse
  S->>J: findJob
  J-->>S: JobPosting
  S->>E: optimize(profile, job)
  E->>SC: score(original)
  E->>E: skills/summary/bullets/achievements/ATS
  E->>SC: score(optimized)
  E-->>S: ResumeOptimizationReport
  S->>AI: enrich
  AI->>AP: chatWithFailover (versioned prompt)
  AP-->>AI: summary + explanation
  S->>X: export(format)
  S->>R: save optimization + AI audit
  S-->>C: OptimizationResponse
  Note over P: Original profile rows unchanged
```

---

## Sequence: history & rollback

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant R as Repository

  C->>API: GET /history/{profileId}
  API->>S: history
  S->>R: findHistoryByProfile
  R-->>S: versions
  S-->>C: HistoryResponse

  C->>API: POST /{optimizationId}/rollback
  API->>S: rollback
  S->>R: markRolledBack + audit
  S-->>C: OptimizationResponse (ROLLED_BACK)
```

---

## Data model

- `ro_optimizations` — versioned snapshots, scores, change/export/metrics JSON  
- `ro_ai_audit` — provider, prompt name/version, tokens, detail  

---

## Non-goals

- Mutating Profile Intelligence entities  
- Direct OpenAI/Anthropic/Gemini SDK usage  
- Guaranteeing invented employment history is factual (AI instructed not to invent; deterministic path is primary)
