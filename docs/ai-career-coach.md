# AI Career Coach

**Module:** `backend/ai-career-coach`  
**Package:** `com.aijobhunter.aicareercoach`  
**Phase:** 16.4 Part 6 (Production Hardening / Release Certification)  
**Flyway:** V21 (`cc_*`)  
**Status:** Production-ready for backend integration (Angular UI deferred)

Guided career growth workspace: goals, multi-horizon roadmaps, milestones, continuous progress tracking, coaching tips, deterministic engines + AI narrative enrichment via ai-platform.

---

## Scope by part

| Part | Included |
|------|----------|
| **1** | Domain, events, repository ports/adapters, Flyway V21, ACL port interfaces |
| **2** | Application service, DTOs/mapper, ACL adapters, REST `/api/v1/ai-career-coach`, tests |
| **3** | `CareerCoachingEngine` (deterministic), `CareerCoachAIPort` / adapter, prompt `career.coach.analysis` v1.0.0 |
| **4** | `CareerRoadmapEngine` + `CareerGoalEngine`, prompt `career.coach.roadmap` v1.0.0 |
| **5** | `CareerProgressEngine`, continuous coaching, prompt `career.coach.progress` v1.0.0 |
| **6** | Architecture audit, domain-event publication, docs/ops certification (no new features) |
| Later | Angular UI; optional async AI outside long DB transactions |

---

## Architecture

```
application/service       ← CareerCoachApplicationService
application/pipeline      ← CareerCoachingEngine, CareerRoadmapEngine, CareerGoalEngine, CareerProgressEngine
application/dto, mapper
application/port          ← repository ports + ACL ports
domain/model + event
infrastructure/
  persistence             ← Spring Data + adapters
  profile|candidate|job|interview|analytics  ← ACL adapters
  ai                      ← CareerCoachAIAdapter + CareerCoachPromptFactory
  web                     ← CareerCoachController
config                    ← AiCareerCoachConfiguration
resources/db/migration    ← V21
```

### Aggregate root

- **`CareerCoachWorkspace`** — tenant + owner scoped coach workspace

### Entities

- `CareerGoal`, `CareerRoadmap`, `CareerMilestone`, `CareerRecommendation`, `CareerActionItem`, `CareerProgress`, `CareerAiAuditEntry`

### Value object

- `CareerInsight` (JSON on workspace)

### Domain events

- `CareerWorkspaceCreated`
- `CareerGoalUpdated`
- `CareerRoadmapGenerated`
- `CareerMilestoneCompleted`
- `CareerRecommendationGenerated`

Published after persistence via `DomainEventPublisher` (same pattern as Interview Intelligence).

### Production invariants

- Tenant isolation on all repository reads; owner checks on workspace mutations
- Soft-delete on workspace archive; child rows cascade from Flyway FKs
- AI only through `AIChatGateway` + versioned prompts; audit rows in `cc_ai_audit`
- Application/domain never import foreign BC packages (ArchUnit)

---

## ACL ports

| Port | Upstream BC |
|------|-------------|
| `ProfileQueryPort` | Profile Intelligence |
| `CandidateIntelligenceQueryPort` | Candidate Intelligence |
| `JobQueryPort` | Job Intelligence |
| `InterviewIntelligenceQueryPort` | Interview Intelligence |
| `AnalyticsDashboardQueryPort` | Analytics Dashboard |
| `CareerCoachAIPort` | AI Platform (`AIChatGateway` only) |

Local snapshots only — never foreign entities. Source profiles are never mutated by coaching analysis.

## Coaching analysis

1. **Deterministic** — `CareerCoachingEngine` analyzes profile, CI, interview readiness, analytics, goals.
2. **AI enrich** — `CareerCoachAIAdapter` uses prompt `career.coach.analysis` **v1.0.0** to enrich summary/explanation only.
3. **Persist** — insights JSON on workspace, recommendations, next actions, `cc_ai_audit` (provider, prompt, version, request id, confidence, generatedAt).

### REST (Parts 3–4)

| Method | Path |
|--------|------|
| POST | `/api/v1/ai-career-coach/workspaces/{id}/analyze` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/analysis` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/recommendations` |
| POST | `/api/v1/ai-career-coach/workspaces/{id}/roadmap/generate` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/roadmap` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/goals` |
| PUT | `/api/v1/ai-career-coach/workspaces/{id}/goals/{goalId}` |
| POST | `/api/v1/ai-career-coach/workspaces/{id}/milestones/{milestoneId}/complete` |
| POST | `/api/v1/ai-career-coach/workspaces/{id}/progress/refresh` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/progress/history` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/coach` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/health` |
| GET | `/api/v1/ai-career-coach/workspaces/{id}/momentum` |

---

## Tables

`cc_workspaces`, `cc_goals`, `cc_roadmaps`, `cc_milestones`, `cc_recommendations`, `cc_action_items`, `cc_progress`, `cc_ai_audit`

Soft-delete + optimistic locking (`row_version`) on aggregates/entities where applicable.
