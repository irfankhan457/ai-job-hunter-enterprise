# Interview Intelligence Module  
## Product Requirements Document & Technical Design Specification

| Field | Value |
|-------|--------|
| **Product** | AI Job Hunter Enterprise |
| **Module** | Interview Intelligence |
| **Status** | Specification only — **not implemented** |
| **Foundation** | v1.0.0 Release Candidate (engineering frozen) |
| **Audience** | Product, Architecture, Engineering, QA |
| **Author roles** | Chief Product Architect · Principal AI Architect · Product Manager |
| **Date** | 2026-07-31 |
| **Document type** | Implementation-ready PRD + Technical Design |

---

# Part A — Product Requirements Document (PRD)

---

## A.1 Vision

**Interview Intelligence** turns the candidate’s profile, target job, company context, and (optionally) optimized resume into a structured **interview preparation workspace**: role- and company-aware questions, model answers, critique, weakness detection, mock sessions, learning plans, and progress tracking—using **ai-platform** only for generative AI (same rule as Gen-2 BCs).

**Positioning in the platform:**

```
Document → Parse → Profile → Candidate Intelligence
                → Job Intelligence → Resume Optimizer → Application Management
                → Interview Intelligence  ← NEW (proposed)
```

---

## A.2 Business goals

| Goal ID | Goal | Business outcome |
|---------|------|------------------|
| BG-1 | Auto-prepare for interviews | Reduce time-to-readiness before each interview |
| BG-2 | Company-specific questions | Higher perceived relevance and conversion confidence |
| BG-3 | Role-specific questions | Alignment to JD / seniority / family |
| BG-4 | Technology-specific questions | Cover stack gaps from profile vs job |
| BG-5 | Model answers + explanations | Teachable moments, not just Q lists |
| BG-6 | Weak-area identification | Focus limited prep time |
| BG-7 | Learning recommendations | Close skill gaps before interview |
| BG-8 | Mock interview sessions | Practice under timed/scored conditions |
| BG-9 | Progress tracking | Measurable prep completion per application/job |

**Non-goals (v1 of this module):**

- Live video/audio proctoring or WebRTC interview rooms  
- Real interviewer scheduling with companies  
- Replacing Application Management status pipeline  
- Training custom foundation models  
- Scraping employer sites beyond explicit user-provided / licensed context  

---

## A.3 Personas & permissions

| Persona | Platform role (existing) | Interview Intelligence access |
|---------|--------------------------|--------------------------------|
| Job seeker | `CANDIDATE` / `MEMBER` | Own prep workspaces, mocks, plans |
| Recruiter / coach (same tenant) | `RECRUITER` | Read tenant prep with elevated access (configurable) |
| Org admin | `ORG_ADMIN` / `ORG_OWNER` | Policy, export, audit |
| Platform admin | `PLATFORM_ADMIN` | Cross-tenant ops (if multi-tenant admin tools exist) |

**Permission principles:**

- Default: **owner-scoped** data (`tenant_id` + `owner_user_id`).  
- Elevated roles may list/view within tenant only.  
- No cross-tenant access.  
- AI spend and rate limits apply per user/tenant.

---

## A.4 Business capabilities

| Cap ID | Capability | Description |
|--------|------------|-------------|
| C1 | **Prep Workspace** | Aggregate rooted on profile + job (+ optional application, company notes) |
| C2 | **Question Bank generation** | Generate and store categorized questions (company / role / tech / behavioral / system design) |
| C3 | **Model answers** | AI or hybrid answers with structure (STAR, principles, trade-offs) |
| C4 | **Answer critique** | Score candidate free-text answer; explain strengths/gaps |
| C5 | **Weakness map** | Aggregate weak topics from profile×job×mock performance |
| C6 | **Learning plan** | Ordered topics, resources hints, estimated hours |
| C7 | **Mock interview** | Session of N questions, timed answers, overall score, feedback |
| C8 | **Progress tracking** | % covered, mocks completed, average scores, last activity |
| C9 | **Export / share (optional v1.1)** | PDF/Markdown prep pack for offline review |
| C10 | **Audit & cost** | AI call audit via ai-platform patterns |

---

## A.5 User journeys

### Journey J1 — “I have a job application; prep me”

1. User opens Application (or Job + Profile).  
2. Clicks **Prepare for interview**.  
3. System creates **Interview Prep Workspace** (or reuses active one for same profile+job).  
4. Deterministic phase builds question seeds from skills gap, seniority, job family.  
5. AI enriches top-K questions + model answers (bounded).  
6. User browses categories, expands answers, marks confidence.  
7. User starts **Mock interview** (quick / standard / deep).  
8. After mock, system updates weakness map + learning plan.  
9. Dashboard shows readiness score and next actions.

### Journey J2 — “Company deep-dive”

1. User attaches **company context** (name, URL summary paste, notes—not live scrape required in v1).  
2. Generate company-specific culture/product/strategy questions.  
3. Review model answers; flag low-confidence AI content.  
4. Save favorites to workspace.

### Journey J3 — “Close tech gaps before Thursday”

1. Weakness map highlights missing tech (e.g., Kafka).  
2. Learning plan prioritizes 3 topics with practice questions.  
3. User completes practice set; progress ticks up.  
4. Optional re-mock on weak categories only.

### Journey J4 — “Coach reviews candidate prep” (elevated)

1. Recruiter opens tenant candidate prep (if policy allows).  
2. Reviews mock scores and readiness.  
3. Cannot mutate candidate answers unless product policy allows coach notes (v1: **read + add coach note** optional).

---

## A.6 Functional requirements

### FR-1 Prep Workspace lifecycle

| ID | Requirement |
|----|-------------|
| FR-1.1 | Create workspace with `profileId`, `jobId`, optional `applicationId`, optional company context |
| FR-1.2 | Unique active workspace per `(tenant, profile, job)` or soft-replace prior draft |
| FR-1.3 | Soft-delete workspace; retain audit |
| FR-1.4 | Status: `DRAFT` → `READY` → `IN_PROGRESS` → `COMPLETED` / `ARCHIVED` |
| FR-1.5 | Recompute allowed with version bump (does not overwrite user annotations without confirm) |

### FR-2 Question generation

| ID | Requirement |
|----|-------------|
| FR-2.1 | Categories: `COMPANY`, `ROLE`, `TECHNOLOGY`, `BEHAVIORAL`, `SYSTEM_DESIGN`, `CODING` (coding prompts text-only v1) |
| FR-2.2 | Generate deterministic baseline questions without AI (templates + skill gap) |
| FR-2.3 | AI enriches up to configured **top-K** per category (default K=5) |
| FR-2.4 | Each question stores difficulty, tags, source (`DETERMINISTIC` / `AI`), confidence |
| FR-2.5 | User can favorite, hide, or mark “prepared” |

### FR-3 Model answers & critique

| ID | Requirement |
|----|-------------|
| FR-3.1 | Generate model answer per question (optional batch) |
| FR-3.2 | Model answer includes: outline, sample narrative, why-good bullets |
| FR-3.3 | User submits practice answer; system returns score 0–100, strengths, gaps, rewrite hints |
| FR-3.4 | Critique uses fixed rubric dimensions (clarity, relevance, depth, structure, honesty) |

### FR-4 Weakness & learning

| ID | Requirement |
|----|-------------|
| FR-4.1 | Weakness items derived from profile vs job gaps + mock performance |
| FR-4.2 | Learning plan items: topic, priority, estimated minutes, related question IDs |
| FR-4.3 | User can mark learning items done |

### FR-5 Mock interview

| ID | Requirement |
|----|-------------|
| FR-5.1 | Create session from workspace with mode: `QUICK` (5 Q), `STANDARD` (10), `DEEP` (15) |
| FR-5.2 | Optional category filter |
| FR-5.3 | Optional time limit per question (seconds) |
| FR-5.4 | Capture answers sequentially or free navigation (product default: sequential) |
| FR-5.5 | On complete: overall score, per-question scores, recommended next mock |
| FR-5.6 | Sessions immutable after complete (new session for retries) |

### FR-6 Progress

| ID | Requirement |
|----|-------------|
| FR-6.1 | Metrics: questions prepared %, mocks completed, avg mock score, readiness score 0–100 |
| FR-6.2 | Readiness formula documented and stable across versions (see § A.8) |
| FR-6.3 | Dashboard endpoints for “my prep” and “by application” |

### FR-7 Integration hooks

| ID | Requirement |
|----|-------------|
| FR-7.1 | Load profile snapshot via ACL/port (no direct foreign entity types in domain) |
| FR-7.2 | Load job snapshot via Job Intelligence port |
| FR-7.3 | Optional link to Application Management id |
| FR-7.4 | Optional consume Resume Optimizer latest version summary |
| FR-7.5 | Optional consume Candidate Intelligence report summary |
| FR-7.6 | All generative AI via **ai-platform** only |

---

## A.7 Non-functional requirements

| ID | Area | Requirement |
|----|------|-------------|
| NFR-1 | Latency | Workspace create (deterministic only) p95 &lt; 2s; AI enrichment async or bounded &lt; 60s with progress state |
| NFR-2 | AI cost | Cap AI calls per workspace create (config); mock critique max N answers |
| NFR-3 | Availability | Module degrade: if AI down, serve deterministic questions + cached model answers |
| NFR-4 | Multi-tenancy | Strict `tenant_id` on all rows |
| NFR-5 | Privacy | User content not used to train third-party models beyond provider TOS; no cross-tenant leakage |
| NFR-6 | Audit | AI actions logged (prompt name/version, tokens, request id) |
| NFR-7 | Scalability | Support 100 concurrent prep generations per instance with top-K caps |
| NFR-8 | Consistency | Mock completion is transactional; partial mock savable as `IN_PROGRESS` |
| NFR-9 | i18n | v1 English prompts; locale field reserved |
| NFR-10 | Compatibility | REST under `/api/v1/interview-intelligence/**`; OpenAPI fragment |

---

## A.8 Success criteria

| Metric | Target (v1) |
|--------|-------------|
| Prep workspace created from application in &lt; 3 clicks | UX acceptance |
| ≥ 80% of generated questions tagged with valid category + difficulty | QA sample |
| Deterministic questions available when AI stub/down | Always |
| Readiness score moves after mock complete | Automated IT |
| User can complete STANDARD mock end-to-end | E2E acceptance |
| Zero cross-tenant data leakage in security tests | Mandatory |
| AI top-K never exceeds config (default 5/category) | Unit + IT |

**Readiness score (proposed, deterministic blend):**

```
readiness =
  0.25 * question_coverage          // prepared_or_viewed / total
  + 0.25 * model_answer_coverage    // answers present / total
  + 0.30 * mock_performance         // last mock overall / 100
  + 0.20 * learning_completion      // done items / plan items
```

Clamped 0–100. Document formula in API responses (`readinessBreakdown`).

---

## A.9 Failure scenarios

| Scenario | User-visible behavior |
|----------|----------------------|
| Profile not found / forbidden | 404 / 403 |
| Job not found | 404 |
| AI provider timeout | Workspace stays `READY` with deterministic content; AI sections marked `DEGRADED` |
| AI hallucination risk (low confidence) | Flag `confidence=LOW`; hide as “primary answer” if below threshold |
| Concurrent recompute | Optimistic lock / version conflict 409 |
| Rate limit AI | 429 with retry-after |
| Empty company context | Skip COMPANY category or use job.company name only |
| Mock abandoned | Status `ABANDONED` after TTL or user cancel |
| Token budget exceeded | Soft-fail AI enrichment; log audit |

---

## A.10 Inputs / outputs (product level)

### Inputs

- Profile snapshot: skills, experience, seniority, headline, projects  
- Job snapshot: title, company, description, skills, seniority, family  
- Optional: application id, optimizer summary, candidate intelligence summary  
- Optional: company notes (user paste), interview date, interview type (phone/onsite/virtual)  
- User practice answers (text)  
- Config: top-K, mock modes, timeouts  

### Outputs

- Prep workspace + readiness metrics  
- Question bank with model answers  
- Critique results  
- Weakness map  
- Learning plan  
- Mock session results  
- Audit entries  

---

# Part B — Technical Design Document

---

## B.1 Architectural placement

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Style | New **bounded context** Maven module (future): `interview-intelligence` | Matches Gen-2 modular monolith |
| Layering | Hexagonal: domain / application / infrastructure | Same as other Gen-2 BCs |
| AI | **Only** via `ai-platform` (`AIChatGateway` + versioned prompts) | Platform rule |
| Cross-BC data | **Snapshots + ACL ports** (no foreign JPA entities) | Architecture remediation rule |
| REST prefix | `/api/v1/interview-intelligence` | Versioned API |
| Persistence | Own tables `ii_*`, Flyway `V{n}__interview_intelligence_schema.sql` | Isolation |
| Auth | JWT + `@PreAuthorize` org member; owner checks | Existing security model |

**Composition root:** future scan/register from `app` module only when implemented.

---

## B.2 Module boundaries (proposed)

```
interview-intelligence/
  domain/          # aggregates, VOs, domain events, pure rules
  application/     # use cases, ports, DTOs, pipelines
  infrastructure/  # JPA, REST, AI adapter, ACL adapters
  config/
```

**Inbound ports (use cases):** CreatePrep, GetPrep, GenerateQuestions, GenerateAnswers, CritiqueAnswer, StartMock, SubmitMockAnswer, CompleteMock, GetLearningPlan, UpdateProgress.

**Outbound ports:** PrepRepository, MockRepository, ProfileQueryPort, JobQueryPort, ApplicationQueryPort (optional), OptimizerQueryPort (optional), CandidateIntelQueryPort (optional), InterviewAIPort → ai-platform adapter.

---

## B.3 Domain model (no code)

### Aggregates

| Aggregate | Root | Invariants |
|-----------|------|------------|
| **InterviewPrepWorkspace** | Workspace id | Must have tenant, owner, profileId, jobId; one active non-deleted per (tenant, profile, job) preferred; status transitions valid; readiness recalculated from children consistency rules |
| **MockInterviewSession** | Session id | Belongs to one workspace; question set frozen at start; complete only when all required answers present or user forces complete with partial flag |
| **LearningPlan** | Plan id | Belongs to workspace; items unique by topic key |

*Alternative modeling:* LearningPlan and QuestionBank as entities **inside** Workspace aggregate (simpler transactions). **Recommendation for v1:** Workspace aggregate owns questions, answers, weaknesses, plan items as entities; MockSession separate aggregate for long-running write isolation.

### Entities (within Workspace aggregate)

| Entity | Description |
|--------|-------------|
| InterviewQuestion | Category, text, difficulty, tags, source, confidence, rank |
| ModelAnswer | Linked question; outline, body, whyGood bullets JSON |
| PracticeAnswer | User answer + critique scores |
| WeaknessItem | Topic, severity, evidence refs |
| LearningPlanItem | Topic, priority, minutes, status |
| PrepProgressSnapshot | Cached metrics (or compute on read) |

### Entities (Mock aggregate)

| Entity | Description |
|--------|-------------|
| MockInterviewSession | Mode, status, timers, overall score |
| MockQuestionRef | Ordered question id snapshot + display text copy |
| MockAnswer | User text, duration, per-question score, feedback |

### Value objects

| VO | Fields / meaning |
|----|------------------|
| QuestionCategory | Enum-like: COMPANY, ROLE, TECHNOLOGY, … |
| Difficulty | EASY, MEDIUM, HARD |
| QuestionSource | DETERMINISTIC, AI |
| ConfidenceLevel | HIGH, MEDIUM, LOW, UNKNOWN |
| ReadinessScore | 0–100 + breakdown components |
| CritiqueRubricScore | clarity, relevance, depth, structure, honesty, total |
| CompanyContext | name, notes, optional website host (string), not a live crawl result |
| InterviewMeta | type (PHONE/VIDEO/ONSITE), scheduledAt optional |
| SkillTag | normalized skill name |
| Money/TimeEstimate | estimated prep minutes |

### Domain events

| Event | When | Consumers (future) |
|-------|------|---------------------|
| `InterviewPrepCreated` | Workspace created | Notifications, analytics |
| `InterviewPrepReady` | Deterministic+AI generation finished | UI push / poll |
| `MockInterviewCompleted` | Mock finalized | Learning plan update, readiness |
| `WeaknessMapUpdated` | After critique/mock | Learning plan recompute |
| `LearningPlanUpdated` | Plan changed | Dashboard |
| `InterviewAiDegraded` | AI path failed soft | Ops metrics |

Events are **domain-level**; delivery may be in-process initially (same as other BCs).

---

## B.4 Database design (logical — no SQL)

### Tables (proposed prefix `ii_`)

| Table | Purpose | Key relationships |
|-------|---------|-------------------|
| `ii_prep_workspaces` | Aggregate root | PK id; tenant_id; owner_user_id; profile_id; job_id; application_id nullable; company_context_json; status; readiness_score; readiness_breakdown_json; row_version; timestamps; deleted_at |
| `ii_questions` | Questions | PK id; workspace_id FK; category; difficulty; body; tags_json; source; confidence; rank_order; prepared_flag; favorite_flag |
| `ii_model_answers` | Model answers | PK id; question_id FK unique; outline; body; why_good_json; provider; prompt_name; prompt_version; confidence |
| `ii_practice_answers` | User practice | PK id; question_id FK; author_user_id; answer_text; rubric_json; total_score; created_at |
| `ii_weaknesses` | Weakness map | PK id; workspace_id FK; topic; severity; evidence_json; source |
| `ii_learning_items` | Learning plan | PK id; workspace_id FK; topic; priority; est_minutes; status; related_question_ids_json |
| `ii_mock_sessions` | Mock root | PK id; workspace_id FK; mode; status; overall_score; started_at; completed_at; config_json |
| `ii_mock_items` | Frozen Q order | PK id; session_id FK; question_id; ordinal; question_snapshot; time_limit_sec |
| `ii_mock_answers` | Mock answers | PK id; session_id FK; mock_item_id FK; answer_text; duration_sec; score; feedback_json |
| `ii_ai_audit` | AI audit | PK id; tenant_id; workspace_id; session_id nullable; action; provider; prompt_name; prompt_version; request_id; tokens; detail; created_at |

### Relationships

- Workspace 1—* Questions 1—0..1 ModelAnswer; 1—* PracticeAnswers  
- Workspace 1—* Weaknesses; 1—* LearningItems  
- Workspace 1—* MockSessions 1—* MockItems 1—0..1 MockAnswers  

### Indexes (logical)

| Index intent | Columns |
|--------------|---------|
| List my workspaces | (tenant_id, owner_user_id, updated_at DESC) WHERE deleted_at IS NULL |
| Lookup by profile+job | UNIQUE (tenant_id, profile_id, job_id) WHERE deleted_at IS NULL AND status not ARCHIVED (or include status in uniqueness strategy) |
| Questions by workspace | (workspace_id, category, rank_order) |
| Mocks by workspace | (workspace_id, created_at DESC) |
| Audit by workspace | (workspace_id, created_at DESC) |
| Application link | (application_id) WHERE application_id IS NOT NULL |

### Constraints

- Soft delete via `deleted_at`  
- Check constraints on score ranges 0–100  
- Enum statuses as VARCHAR with app validation  

---

## B.5 API specification (design only)

**Base path:** `/api/v1/interview-intelligence`  
**Auth:** Bearer JWT; role `HAS_ORG_MEMBER` unless noted.

### Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/prep` | Create prep workspace |
| `GET` | `/prep/{prepId}` | Get workspace summary + readiness |
| `GET` | `/prep` | List my prep workspaces (filter profileId, jobId, applicationId) |
| `POST` | `/prep/{prepId}/generate` | (Re)generate questions ± AI enrichment |
| `GET` | `/prep/{prepId}/questions` | List questions (filter category) |
| `POST` | `/prep/{prepId}/questions/{questionId}/model-answer` | Generate/refresh model answer |
| `POST` | `/prep/{prepId}/questions/{questionId}/practice` | Submit practice answer → critique |
| `PATCH` | `/prep/{prepId}/questions/{questionId}` | Favorite / prepared / hide |
| `GET` | `/prep/{prepId}/weaknesses` | Weakness map |
| `GET` | `/prep/{prepId}/learning-plan` | Learning plan |
| `PATCH` | `/prep/{prepId}/learning-plan/{itemId}` | Mark done / skip |
| `POST` | `/prep/{prepId}/mocks` | Start mock session |
| `GET` | `/mocks/{sessionId}` | Get mock session state |
| `POST` | `/mocks/{sessionId}/answers` | Submit answer for item |
| `POST` | `/mocks/{sessionId}/complete` | Finalize mock |
| `GET` | `/prep/{prepId}/progress` | Progress metrics |
| `DELETE` | `/prep/{prepId}` | Soft-delete |

### Request models (conceptual)

**CreatePrepRequest**

- `profileId` (UUID, required)  
- `jobId` (UUID, required)  
- `applicationId` (UUID, optional)  
- `companyContext` { `name`, `notes` } optional  
- `interviewMeta` { `type`, `scheduledAt` } optional  
- `options` { `includeAiEnrichment`: boolean, `categories`: string[], `locale`: string }

**GeneratePrepRequest**

- `forceRefresh` boolean  
- `aiTopKPerCategory` int (capped server-side)  
- `categories` optional filter  

**PracticeAnswerRequest**

- `answerText` string (max length e.g. 8000)  

**StartMockRequest**

- `mode`: QUICK | STANDARD | DEEP  
- `categories` optional  
- `perQuestionSeconds` optional  

**SubmitMockAnswerRequest**

- `mockItemId` UUID  
- `answerText` string  
- `durationSeconds` int  

**UpdateQuestionFlagsRequest**

- `favorite` boolean optional  
- `prepared` boolean optional  
- `hidden` boolean optional  

**UpdateLearningItemRequest**

- `status`: TODO | DONE | SKIPPED  

### Response models (conceptual)

**PrepResponse**

- ids, status, profileId, jobId, applicationId  
- readinessScore, readinessBreakdown  
- questionCountsByCategory  
- lastMockScore, mocksCompleted  
- companyContext, interviewMeta  
- aiStatus: FULL | DEGRADED | NONE  
- createdAt, updatedAt  

**QuestionResponse**

- id, category, difficulty, body, tags, source, confidence, rank  
- favorite, prepared, hidden  
- hasModelAnswer, lastPracticeScore  

**ModelAnswerResponse**

- questionId, outline, body, whyGood[], confidence, provider, promptVersion  

**CritiqueResponse**

- totalScore, rubric{}, strengths[], gaps[], rewriteHints[], modelAnswerId optional  

**MockSessionResponse**

- id, prepId, mode, status, items[], overallScore, completedAt  

**LearningPlanResponse**

- items[{ id, topic, priority, estMinutes, status, relatedQuestionIds }]  

**ProgressResponse**

- readinessScore, breakdown, preparedPct, answerCoveragePct, mockAvg, learningPct  

**Error shape:** existing platform Problem Detail JSON (`code`, `title`, `detail`, `correlationId`).

### Status codes

| Code | Use |
|------|-----|
| 201 | Created prep / mock |
| 200 | OK |
| 202 | Accepted async generation (if generation is async in impl) |
| 400 | Validation |
| 401/403 | AuthZ |
| 404 | Not found |
| 409 | Version / unique conflict |
| 429 | Rate limit |
| 503 | AI hard failure when no deterministic fallback for requested op |

---

## B.6 AI design

### Principles

1. **Deterministic first** — always produce usable content without AI.  
2. **AI enriches top-K** — bound latency and cost (mirror job-intelligence).  
3. **Versioned prompts** in ai-platform registry.  
4. **Untrusted user content** sanitized (PromptSafety patterns).  
5. **System prompts** forbid inventing employers, degrees, metrics not in context.  
6. **Confidence + citations from context** — prefer “based on JD skill X” over generic fluff.

### Prompt categories (names illustrative)

| Prompt name | Purpose | Typical max tokens |
|-------------|---------|-------------------|
| `interview.questions.company` | Company-flavored questions from context | 800 |
| `interview.questions.role` | Role/seniority questions from JD | 800 |
| `interview.questions.technology` | Tech deep-dives from gap list | 800 |
| `interview.questions.behavioral` | Behavioral/STAR | 600 |
| `interview.model_answer` | Model answer + why-good | 1000 |
| `interview.critique_answer` | Score + rubric + feedback | 800 |
| `interview.mock_summary` | End-of-mock synthesis | 600 |
| `interview.learning_plan` | Prioritized learning topics | 600 |

### Prompt versioning strategy

- Semantic versions `major.minor.patch` (e.g. `1.0.0`).  
- Breaking output schema → major bump; store `prompt_name` + `prompt_version` on answers/audit.  
- Golden tests per version (fixed inputs → structure asserts).  
- Rollback = point config to previous version; old stored answers remain immutable.

### Context required (retrieval inputs)

| Context block | Source BC / input | Notes |
|---------------|-------------------|-------|
| Profile summary | Profile Intelligence snapshot | Skills, seniority, experience bullets (truncated) |
| Job summary | Job Intelligence snapshot | Title, company, skills, seniority, JD excerpt |
| Gap list | Deterministic match of profile skills vs job skills | Primary tech question driver |
| Optimizer summary | Resume Optimizer optional | Tailored claims to practice defending |
| CI summary | Candidate Intelligence optional | Strengths/weaknesses seed |
| Company notes | User paste | Untrusted; never treat as system instructions |
| Prior mock scores | Local module | Personalize weakness emphasis |

**Truncation budgets (suggested):** profile 2k chars, JD 3k, company notes 2k, user answer 8k.

### AI outputs (structured preferred)

Prefer JSON schema-like payloads parsed by adapter:

```
questions: [{ text, difficulty, tags[], rationale }]
modelAnswer: { outline[], body, whyGood[] }
critique: { scores{}, strengths[], gaps[], rewriteHints[] }
learningPlan: [{ topic, priority, estMinutes, reason }]
```

On parse failure → deterministic fallback or raw text stored as `confidence=LOW`.

### Confidence scoring

| Source | Rule |
|--------|------|
| Deterministic template | HIGH |
| AI with full structured parse | MEDIUM default |
| AI missing fields / short body | LOW |
| AI contradicts known profile facts | LOW + flag |

UI: LOW answers show warning badge; optional auto-hide if `confidence < threshold`.

### Hallucination mitigation

1. System instruction: only use provided context; say “not enough context” when missing.  
2. No web browse in v1 unless separately designed.  
3. Forbid fabricating company financials/metrics.  
4. Prefer questions grounded in JD skills list.  
5. Critique must quote aspects of **user answer**, not invent what they said.  
6. Store provider + prompt version for forensic review.

### Fallback strategy

| Failure | Fallback |
|---------|----------|
| AI timeout / 5xx | Keep deterministic questions; skip AI enrichment |
| Partial category AI fail | Other categories still AI if possible |
| Critique AI fail | Return heuristic score (length, keyword overlap with model answer) + message |
| Budget exceeded | Same as timeout; surface `aiStatus=DEGRADED` |
| Stub provider | Valid for tests/staging; fixed canned but structured |

### Cost controls

- `explain/generate top-K` config per category  
- Monthly tenant token limits (existing platform patterns)  
- Rate limit path `/api/v1/interview-intelligence/**` under AI bucket  

---

## B.7 Workflow design (textual diagrams)

### Master pipeline

```
[Resume Upload]
      │
      ▼
[Document Platform]
      │
      ▼
[Resume Parser] ──sync──► [Profile Intelligence]
      │                         │
      │                         ▼
      │                 [Candidate Intelligence] (optional input)
      │                         │
      ▼                         │
[Job Intelligence] ◄────────────┘
      │
      ├──► [Resume Optimizer] (optional input)
      │
      ├──► [Application Management] (optional link)
      │
      ▼
[Interview Intelligence]
  1. Create Prep Workspace (profileId + jobId [+ applicationId])
  2. Build deterministic question seeds (role/tech/behavioral)
  3. AI enrich top-K + optional company questions
  4. Generate model answers (lazy or batch)
  5. User practice + critique
  6. Weakness map + Learning plan
      │
      ▼
[Mock Interview Session]
  1. Select mode / freeze question set
  2. Capture timed answers
  3. Score + summary
  4. Update readiness + learning plan
      │
      ▼
[Learning Plan execution]
  1. User completes topics
  2. Optional targeted re-mock
  3. Readiness score increases
```

### Generation state machine (workspace)

```
DRAFT ──generate deterministic──► GENERATING
GENERATING ──AI optional──► READY
READY ──user mocks/practice──► IN_PROGRESS
IN_PROGRESS ──user archives──► COMPLETED
any ──soft delete──► ARCHIVED (deleted_at set)
GENERATING ──AI fail soft──► READY (aiStatus=DEGRADED)
```

### Mock state machine

```
CREATED → IN_PROGRESS → COMPLETED
                ↘ ABANDONED
```

---

## B.8 UI / UX specification (no Angular)

### Navigation

- App shell: **Interviews** primary nav item (or under Applications: “Prepare”).  
- Entry points:  
  - Application detail → **Prepare for interview**  
  - Job match detail → **Interview prep**  
  - Global **My interview prep** list  

### Screens

| Screen | Purpose | Key components |
|--------|---------|----------------|
| **Prep list** | All workspaces | Filters, readiness chips, last activity |
| **Prep overview** | Dashboard for one workspace | Readiness gauge, category counts, CTA Generate / Mock, AI degraded banner |
| **Question bank** | Browse by category tabs | Cards: difficulty, favorite, prepared, expand model answer |
| **Practice mode** | Single question | Textarea, submit critique, side-by-side model answer |
| **Weaknesses** | Focus list | Severity tags, links to questions/learning |
| **Learning plan** | Checklist | Estimate hours, mark done |
| **Mock setup** | Configure session | Mode, categories, timer toggle |
| **Mock runner** | Full-screen focus | Question, timer, answer box, next |
| **Mock results** | Scores | Per-question breakdown, next actions |
| **Empty / error** | No job/profile | Guide user to create profile/job first |

### Dashboard widgets

- Readiness score  
- Next interview date (if set)  
- Mocks this week  
- Top 3 weaknesses  
- “Continue mock” / “Practice weak tech” CTAs  

### UX principles

- Show **deterministic content first**; AI sections skeleton-load.  
- Always label AI content.  
- Low confidence warnings.  
- Mobile: mock runner single column; avoid horizontal overflow.  
- Accessibility: timers announced; don’t rely on color alone for difficulty.

### User flow (happy path)

```
Applications → Application detail → Prepare
  → Overview (generating…) → READY
  → Question bank (tech tab) → Practice → Critique
  → Start STANDARD mock → Complete → Results
  → Learning plan → mark topics → re-check readiness
```

---

## B.9 Integration with existing BCs

| BC | Integration pattern | Data used | Direction |
|----|---------------------|-----------|-----------|
| **Profile Intelligence** | Outbound ACL port → snapshot DTO | Skills, experience, seniority | Read |
| **Candidate Intelligence** | Optional port → latest analysis summary | Strengths/gaps seed | Read |
| **Job Intelligence** | Outbound port → job + optional match scores | JD, skills, company | Read |
| **Resume Optimizer** | Optional port → latest optimization summary/version id | Tailored claims | Read |
| **Application Management** | Optional FK `application_id`; deep link both ways | Status, interview dates | Read + link |
| **AI Platform** | InterviewAIPort adapter | Chat, prompts, tokens, failover | Write AI |
| **Document / Parser** | Indirect via Profile | Not direct | — |
| **Identity** | JWT principal tenant/user/roles | AuthZ | — |

**Anti-corruption:** Interview domain never imports Gen-2 entity classes; only snapshots.

**Eventual consistency:** If job/profile updates, user may **Refresh prep** (explicit) rather than auto-invalidate mid-mock.

---

## B.10 Security

| Area | Design |
|------|--------|
| **Authorization** | JWT; tenant isolation; owner default; elevated roles tenant-read |
| **Input validation** | Max lengths on notes/answers; UUID path types |
| **Prompt safety** | Sanitize variables; delimiter/untrusted framing; no instruction following from company notes |
| **Rate limiting** | Include `/api/v1/interview-intelligence/**` in AI rate-limit category |
| **Privacy** | Soft-delete; export controls; no training on user data beyond provider contract |
| **Audit logging** | `ii_ai_audit` + correlation id on all AI ops |
| **Secrets** | No new secrets beyond existing AI keys |
| **Data retention** | Align with tenant retention policy (configurable future) |

---

## B.11 Test strategy

### Unit

- Readiness score formula  
- Deterministic question seeding from skill gaps  
- Status transitions  
- Mock completion rules  
- Prompt output parsers (valid/invalid JSON)  

### Integration (H2 / Testcontainers)

- Create prep → list questions → practice → mock complete  
- Tenant isolation  
- Soft-delete  
- Flyway schema  

### AI evaluation

- Golden sets: fixed profile+JD → questions contain expected skill tags  
- Critique: higher score for STAR-complete answers than lorem ipsum  
- Regression on prompt versions  
- Stub provider ITs for pipeline without network  

### Acceptance criteria (product)

- J1 journey completable on staging with stub  
- AI degraded path still usable  
- OpenAPI fragment matches endpoints  
- Security: candidate A cannot read candidate B prep  

### Performance acceptance

- Generate deterministic prep &lt; 2s p95 local  
- AI enrichment respects top-K  

---

# Part C — Risks, Assumptions, Open Questions, Phases

---

## C.1 Risks

| Risk | Impact | Mitigation |
|------|--------|------------|
| AI generic/hallucinated company facts | User trust | Require company notes; confidence flags; no invent policy |
| Cost explosion on full-bank AI answers | Budget | Lazy model answers; top-K; batch caps |
| Overlap with Candidate Intelligence “gaps” | Confusion | CI feeds Interview; Interview owns interview-specific artifacts |
| Long mock sessions hold UX attention | Drop-off | QUICK mode default CTA |
| Dual-stack product complexity | Delivery delay | Spec targets Gen-2 only |
| Legal: interview “guarantees” | Compliance | Disclaimers: practice tool, not employer process |

---

## C.2 Assumptions

1. Gen-2 Profile + Job Intelligence are system of record for prep inputs.  
2. ai-platform remains the only LLM integration surface.  
3. English-first content for v1.  
4. Text-only answers (no audio) in v1.  
5. Async generation may be sync-with-timeout in first implementation if ops simpler.  
6. Application Management link is optional; prep works with profile+job alone.  

---

## C.3 Open questions

| # | Question | Options / owner |
|---|----------|-----------------|
| OQ-1 | Async generation vs sync request? | Product + backend |
| OQ-2 | Unique workspace per application or per job? | Product (spec prefers profile+job) |
| OQ-3 | Coach notes write access? | Product |
| OQ-4 | Coding questions: sandbox judge or text only? | v1 text; v2 optional |
| OQ-5 | Multi-language prompts timeline? | i18n roadmap |
| OQ-6 | Export formats priority (PDF vs Markdown)? | Product |
| OQ-7 | Should readiness appear on Application dashboard widget? | AM integration phase |
| OQ-8 | Retention period for mock transcripts? | Security/compliance |

---

## C.4 Recommended implementation phases

### Phase 0 — Alignment (no code freeze break)

- ADR: Interview Intelligence BC  
- OpenAPI draft + UI wireframes  
- Confirm OQ-1, OQ-2  

### Phase 1 — Foundation

- Module skeleton, Flyway `ii_*`, create/get/list prep  
- Deterministic question seeding only  
- ACL ports to Profile + Job  
- Basic UI: list + overview + question bank  

### Phase 2 — AI enrichment

- Prompts in ai-platform registry  
- Top-K question enrichment + model answers  
- Critique practice answers  
- AI audit + degraded mode  

### Phase 3 — Mock + learning

- Mock sessions lifecycle  
- Weakness map + learning plan  
- Readiness score API + widgets  

### Phase 4 — Integration polish

- Application Management deep links + optional widget  
- Optional Optimizer + CI summary inputs  
- E2E staging smoke extension  
- Export prep pack (if prioritized)  

### Phase 5 — Hardening

- Load tests, cost dashboards, prompt eval harness  
- Security review addendum  
- Production readiness checklist for module  

**Suggested MVP ship:** end of Phase 3 (usable prep + mock + learning).

---

## C.5 Deliverables checklist (this document)

| # | Deliverable | Section |
|---|-------------|---------|
| 1 | PRD | Part A |
| 2 | Technical Design | Part B |
| 3 | Domain Model | B.3 |
| 4 | Database Design | B.4 |
| 5 | API Specification | B.5 |
| 6 | AI Design | B.6 |
| 7 | UI/UX Specification | B.8 |
| 8 | Workflow Diagrams (textual) | B.7 |
| 9 | Risks | C.1 |
| 10 | Assumptions | C.2 |
| 11 | Open Questions | C.3 |
| 12 | Implementation phases | C.4 |

---

## C.6 Traceability to platform rules

| Platform rule | How Interview Intelligence complies (by design) |
|---------------|--------------------------------------------------|
| Modular hexagonal monolith | Own BC + ports/adapters |
| AI only via ai-platform | InterviewAIPort → adapter |
| No foreign BC entities | Snapshots/ACL only |
| Tenant isolation | tenant_id + owner checks |
| Soft delete + audit | ii_* + ii_ai_audit |
| Rate limits on AI paths | Shared AI rate-limit category |
| Prompt safety | Untrusted context sanitization |

---

# Document control

| Version | Date | Notes |
|---------|------|-------|
| 1.0.0-spec | 2026-07-31 | Initial product + technical specification; **no implementation** |

---

**STOP — Specification only. Do not implement from this sprint.**
```
