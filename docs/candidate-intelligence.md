# Candidate Intelligence

**Module:** `backend/candidate-intelligence`  
**Package:** `com.aijobhunter.candidateintelligence`  
**Phase:** 9  

Transforms structured profile data into intelligent career understanding.

- Reads profiles from **Profile Intelligence** only  
- Calls LLMs **only** via **ai-platform** (never OpenAI/SDKs directly)  
- Does **not** modify the resume parser  

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web          ← CandidateIntelligenceController
application/
  service                   ← CandidateIntelligenceApplicationService
  pipeline                  ← CandidateAnalysisEngine (deterministic)
  dto / mapper
  port                      ← ProfileQueryPort, IntelligenceAIPort, AnalysisRepositoryPort
domain/model                ← CandidateIntelligenceReport, records, enums
infrastructure/
  profile                   ← ProfileIntelligenceQueryAdapter
  ai                        ← AiPlatformIntelligenceAdapter
  persistence               ← Spring Data (ci_analyses, ci_ai_audit)
config
resources/db/migration      ← Flyway V5
```

---

## Capabilities (20)

| # | Capability | Implementation |
|---|------------|----------------|
| 1 | Skill normalization | alias map + lowercase tokens |
| 2 | Technology taxonomy | languages/frameworks/databases/cloud/data/security/soft |
| 3 | Domain classification | from role + skills |
| 4 | Role classification | backend/frontend/fullstack/data/ml/devops/security/… |
| 5 | Seniority estimation | profile seniority + years + experience depth |
| 6 | Missing skill detection | role expected-skill gaps |
| 7 | Duplicate skill removal | set-based after aliasing |
| 8 | Candidate summary | deterministic + optional AI enrich |
| 9 | Career timeline | experiences + education |
| 10 | Career strength score | quality + seniority + skill coverage |
| 11 | Weakness analysis | gaps + incomplete sections |
| 12 | Recommended learning | from missing skills / cloud gaps |
| 13 | ATS keyword suggestions | skills + role + seniority + gaps |
| 14 | Profile quality score | completeness + skill/timeline density |
| 15 | Resume completeness score | section presence weights |
| 16 | Technical stack grouping | backend/frontend/data/cloud |
| 17 | Career specialization | role + stack signals |
| 18 | Prompt versioning | ai-platform `PromptRegistry` (`candidate.intelligence.enrich@1.0.0`) |
| 19 | AI audit trail | in-report events + `ci_ai_audit` |
| 20 | AI explanation | ai-platform enrichment section |

---

## REST

| Method | Path |
|--------|------|
| POST | `/api/v1/candidate-intelligence/analyze/{profileId}` |
| GET | `/api/v1/candidate-intelligence/{analysisId}` |

Output: **Candidate Intelligence Report** (`AnalysisResponse`), persisted in `ci_analyses`.

---

## Sequence: analyze

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant P as ProfileQueryPort
  participant PI as Profile Intelligence
  participant E as CandidateAnalysisEngine
  participant AI as IntelligenceAIPort
  participant AP as AI Platform
  participant R as AnalysisRepository

  C->>API: POST /analyze/{profileId}
  API->>S: analyze
  S->>P: getProfile
  P->>PI: get(profileId)
  PI-->>S: ProfileResponse
  S->>E: analyze(profile)
  E-->>S: deterministic report
  S->>AI: enrich(report)
  AI->>AP: chatWithFailover(prompt v1.0.0)
  AP-->>AI: AIResponse
  AI-->>S: summary + explanation + audit
  S->>R: save analysis + AI audit
  S-->>C: AnalysisResponse
```

---

## AI policy

- Primary provider: `app.candidate-intelligence.ai.provider` (default `stub`)  
- Failover list: `app.candidate-intelligence.ai.failover`  
- Secrets only via ai-platform env vars (`OPENAI_API_KEY`, etc.)  
- If AI unavailable → **PARTIAL** status with deterministic summary  

---

## Database

Flyway `V5__candidate_intelligence_schema.sql`

- `ci_analyses`  
- `ci_ai_audit`  

---

## Tests

```bash
mvn -pl candidate-intelligence -am test
```

- Unit: taxonomy, analysis engine, application service  
- Integration: H2 + profile create → analyze → get (AI stub)  
- Flyway Testcontainers when Docker available  

---

## ADR

See [ADR 008](./adr/008-candidate-intelligence-bounded-context.md).
