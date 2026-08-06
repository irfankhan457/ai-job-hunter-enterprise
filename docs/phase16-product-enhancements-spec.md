# Phase 16 – Product Enhancements  
## Product Requirements & Technical Design Specification

| Field | Value |
|-------|--------|
| **Product** | AI Job Hunter Enterprise |
| **Phase** | 16.0 – Product Enhancements |
| **Status** | **Specification only** — not implemented |
| **Document type** | Product + Technical Design (implementation-ready PRD) |
| **Audience** | Product, Architecture, Engineering, QA, Security |
| **Author roles** | Chief Product Architect · Principal AI Architect · Product Manager |
| **Date** | 2026-08-01 |
| **Foundation** | Phases 1–15 complete (Profile → Document → Parser → Candidate/Job Intelligence → Resume Optimizer → Application Management → Interview Intelligence → Angular UI) |
| **Architecture** | Modular monolith · Hexagonal · DDD · Clean layering (Gen-2 dialect) · ADR 001–012 |
| **AI rule** | **All generative AI via `ai-platform` only** (no direct provider calls from feature BCs) |

---

### Document control

| Rule | Enforcement |
|------|-------------|
| This phase is **specification only** | No Java, Angular, SQL, Flyway scripts, controllers, services, repositories, DTOs, or tests in this deliverable |
| Architecture consistency | Match existing Gen-2 package dialect, ports/ACL, tenant isolation, problem-detail errors (ADR 002) |
| Cross-context integration | Snapshots + ports only; no foreign domain types in application/domain layers |
| Schema evolution | Future Flyway versions continue global sequence (post V17); logical design only here |

---

# 1. Product Vision

**AI Job Hunter** evolves from a strong **apply-and-prepare** product into a full **career operating system** for individual candidates and enterprise coaching organizations.

Phase 16 adds the **control plane** and **growth layer** around the existing intelligence pipeline:

```
Profile Intelligence · Document Platform · Resume Parser
        ↓
Candidate Intelligence · Job Intelligence · Resume Optimizer
        ↓
Application Management · Interview Intelligence
        ↓
┌─────────────────────────────────────────────────────────────┐
│  Phase 16 – Product Enhancements                            │
│  Analytics · Company · Recruiter · Career Coach · Cover     │
│  Letter · Email · Calendar · Notifications · Knowledge Base │
│  Enterprise Admin · Performance & Cost                      │
└─────────────────────────────────────────────────────────────┘
```

**Vision statement**

> Every serious job seeker (and every team that coaches them) gets one secure workspace where they understand the market, target companies and recruiters, produce tailored materials, schedule and communicate, practice for interviews, learn continuously, and measure outcomes—with AI that is governed, cost-aware, and never a second brain outside the platform architecture.

**Positioning**

| Layer | Role after Phase 16 |
|-------|---------------------|
| Intelligence core (5–13) | Produce truth about candidate, job, resume, application, interview readiness |
| Experience shell (14–15) | Angular UI for core flows |
| Enhancements (16) | Insights, relationships, content automation, ops, enterprise, efficiency |

**Non-vision (explicit exclusions for Phase 16)**

- Multi-product marketplace or public job board network  
- Replacing ATS products for employers (employer-side hiring CRM is out of scope)  
- Custom foundation-model training  
- Browser-extension auto-apply to third-party sites without explicit user action  
- Live video interview proctoring / WebRTC rooms (remains Interview Intelligence non-goal)

---

# 2. Business Goals

| ID | Goal | Outcome metric (directional) |
|----|------|------------------------------|
| BG-1 | **Outcome visibility** | Candidates see funnel conversion, time-in-stage, interview readiness trends |
| BG-2 | **Company-aware targeting** | Higher quality applications via company context before apply/prep |
| BG-3 | **Recruiter relationship memory** | Reduced duplicate outreach; better follow-up timing |
| BG-4 | **Guided career growth** | Continuous coaching beyond a single interview workspace |
| BG-5 | **Content velocity** | Cover letters produced and versioned faster than manual writing |
| BG-6 | **Communication automation** | Follow-ups and status emails drafted/sent with audit trail |
| BG-7 | **Time orchestration** | Interviews and follow-ups land on calendars with reminders |
| BG-8 | **Signal reliability** | Users never miss critical application/interview/system events |
| BG-9 | **Institutional knowledge** | Playbooks and FAQs reduce support load; improve prep quality |
| BG-10 | **Enterprise readiness** | Orgs manage seats, roles, policies, audit, brand |
| BG-11 | **Unit economics** | AI cost per tenant controlled; p95 API latency protected |

**Success criteria (product)**

1. A candidate can run a full week of job search **without leaving the product** for cover letters, email drafts, calendar holds, coaching tips, and dashboards.  
2. An org admin can onboard a coaching cohort, set AI budgets, and export audit events.  
3. Platform operators can observe AI token spend and throttle abuse without code deploys.

---

# 3. User Personas

| Persona | Platform roles (existing / extended) | Primary Phase 16 needs |
|---------|--------------------------------------|------------------------|
| **Active Job Seeker** | `MEMBER` / candidate | Analytics, coach, cover letters, email, calendar, notifications |
| **Career Switcher** | same | Coach + knowledge base + company intel for new industries |
| **Power User / Serial Applicant** | same | Automation, templates, cost awareness, bulk insights |
| **Career Coach / Recruiter (tenant)** | `RECRUITER` (extend permissions) | Cohort analytics, shared knowledge, limited client visibility |
| **Org Admin** | `ORG_ADMIN` / `ORG_OWNER` | Enterprise admin, seats, SSO-ready policies, audit |
| **Platform Operator** | `PLATFORM_ADMIN` | Cross-tenant health, cost caps, feature flags (ops only) |
| **Security / Compliance Officer** | elevated admin | Audit trails, retention, export, access reviews |

**Permission principles (unchanged + extended)**

- Default data scope: `tenant_id` + `owner_user_id`.  
- Elevated roles: tenant-scoped lists only; never cross-tenant.  
- AI spend: per-user and per-tenant quotas (billing + Phase 16 cost controls).  
- External integrations (email/calendar): user-granted OAuth; secrets never in feature modules.

---

# 4. Functional Requirements

Requirements use **MUST / SHOULD / MAY**. Each capability maps to one or more bounded contexts (Section 6).

## 4.1 Analytics Dashboard (FR-AD)

| ID | Requirement |
|----|-------------|
| FR-AD-1 | System MUST provide a **candidate analytics dashboard** summarizing applications by status, conversion rates, time-in-stage, interview counts, and readiness scores. |
| FR-AD-2 | System MUST support date range filters and timezone-aware aggregations per tenant. |
| FR-AD-3 | System MUST source application metrics from Application Management analytics/timeline (not re-derive statuses in UI). |
| FR-AD-4 | System SHOULD include interview-intelligence readiness and mock score trends when workspaces exist. |
| FR-AD-5 | System SHOULD provide **org-level cohort analytics** for admin/recruiter roles (aggregated, no cross-tenant). |
| FR-AD-6 | System MUST expose export of dashboard datasets (CSV) for owner/admin. |
| FR-AD-7 | System MAY provide sparklines and comparison to prior period. |
| FR-AD-8 | Empty states MUST show guided next actions (create profile, import jobs, create application). |

## 4.2 Company Intelligence (FR-CO)

| ID | Requirement |
|----|-------------|
| FR-CO-1 | System MUST allow create/read/update of a **Company Profile** aggregate (name, domain, industry, size band, notes). |
| FR-CO-2 | System MUST allow linking companies to jobs (Job Intelligence) and applications. |
| FR-CO-3 | System MUST accept **user-provided** company context (paste, notes, official URLs)—no unauthorized scraping required for v1. |
| FR-CO-4 | System SHOULD generate AI summaries: culture themes, product summary, interview themes, risks—via ai-platform. |
| FR-CO-5 | System SHOULD surface company context inside Interview Prep and Cover Letter flows. |
| FR-CO-6 | System MUST store AI confidence and source attribution (user paste vs AI inference). |
| FR-CO-7 | System MUST NOT claim live financials or insider data; disclaimers on AI-derived fields. |

## 4.3 Recruiter Intelligence (FR-RI)

| ID | Requirement |
|----|-------------|
| FR-RI-1 | System MUST support a **Recruiter Contact** aggregate (name, email, phone, company link, role title, channels). |
| FR-RI-2 | System MUST record interaction history (touchpoints: email, call note, LinkedIn note, meeting). |
| FR-RI-3 | System MUST link recruiters to applications and optionally companies. |
| FR-RI-4 | System SHOULD suggest next follow-up dates based on last touch + application stage. |
| FR-RI-5 | System SHOULD detect duplicate contacts by normalized email within tenant. |
| FR-RI-6 | System MUST respect privacy: recruiter PII is tenant-private; exportable by owner/admin only. |
| FR-RI-7 | Application Management recruiter fields MUST remain supported; Recruiter Intelligence becomes the **canonical** contact store with optional sync. |

## 4.4 AI Career Coach (FR-CC)

| ID | Requirement |
|----|-------------|
| FR-CC-1 | System MUST provide a **Career Coach Workspace** per user (goals, target roles, horizon, preferences). |
| FR-CC-2 | System MUST generate coaching plans from Candidate Intelligence + profile gaps + interview weaknesses. |
| FR-CC-3 | System MUST support multi-turn coach chat sessions with persisted messages (token-bounded). |
| FR-CC-4 | System MUST ground coach answers in platform snapshots (profile, analyses, learning plans)—not unconstrained web claims. |
| FR-CC-5 | System SHOULD emit weekly check-in recommendations and action items. |
| FR-CC-6 | System MUST log AI usage (tokens/cost) per session via ai-platform patterns. |
| FR-CC-7 | System MUST allow user to dismiss/snooze recommendations. |
| FR-CC-8 | Coach MUST NOT replace Interview Intelligence mock/critique engines; it MAY deep-link into them. |

## 4.5 Cover Letter Intelligence (FR-CL)

| ID | Requirement |
|----|-------------|
| FR-CL-1 | System MUST generate cover letters scoped to `profileId` + `jobId` (+ optional company/application). |
| FR-CL-2 | System MUST version cover letters (immutable snapshot per generation/edit). |
| FR-CL-3 | System MUST store tone, length, language, and structure preferences. |
| FR-CL-4 | System MUST allow user edit, regenerate (force), and link version to Application Management `coverLetterRef`. |
| FR-CL-5 | System SHOULD score alignment (skills mentioned vs job requirements) deterministically where possible. |
| FR-CL-6 | System MUST use ai-platform only for generative text. |
| FR-CL-7 | System MUST support export (Markdown/plain text); PDF MAY use document-platform. |

## 4.6 Email Automation (FR-EM)

| ID | Requirement |
|----|-------------|
| FR-EM-1 | System MUST support email **templates** (follow-up, thank-you, outreach, status update). |
| FR-EM-2 | System MUST support AI draft generation from application + recruiter + company context. |
| FR-EM-3 | System MUST support **draft → review → send/schedule** workflow; no silent sends by default. |
| FR-EM-4 | System MUST integrate with a mail provider adapter (SMTP and/or OAuth provider) behind a port. |
| FR-EM-5 | System MUST record outbound message audit (to, subject, template, status, timestamps, correlation). |
| FR-EM-6 | System SHOULD support scheduled send and cancel before send. |
| FR-EM-7 | System MUST enforce per-tenant rate limits and daily send caps. |
| FR-EM-8 | Gen-1 `notifications` remains in-app; Email Automation is **outbound email**, not a replacement for in-app alerts. |

## 4.7 Calendar Integration (FR-CA)

| ID | Requirement |
|----|-------------|
| FR-CA-1 | System MUST allow users to connect calendar providers (Google / Microsoft) via OAuth. |
| FR-CA-2 | System MUST create/update/cancel events for interviews and follow-ups when user consents. |
| FR-CA-3 | System MUST store external event IDs and sync status; conflict errors surfaced clearly. |
| FR-CA-4 | System SHOULD push Application Management `nextInterviewAt` / Interview Prep mock schedule optional holds. |
| FR-CA-5 | System MUST support disconnect and token revocation. |
| FR-CA-6 | System MUST NOT store refresh tokens in logs or AI prompts. |
| FR-CA-7 | Offline mode: local “planned events” without external provider MAY exist. |

## 4.8 Notification Center (FR-NC)

| ID | Requirement |
|----|-------------|
| FR-NC-1 | System MUST provide a unified **Notification Center** (in-app) for application, interview, coach, email, calendar, admin events. |
| FR-NC-2 | System MUST support read/unread, archive, and mark-all-read. |
| FR-NC-3 | System MUST support notification preferences (categories, quiet hours). |
| FR-NC-4 | System SHOULD consolidate Gen-1 `notifications` module into the center or adapt it behind the same API façade. |
| FR-NC-5 | System MUST deliver notifications via domain events AFTER_COMMIT (existing DomainEventPublisher pattern). |
| FR-NC-6 | System MAY add web push / email digests in a later increment (preference hooks required in v1). |
| FR-NC-7 | Real-time: SSE or polling MUST be specified; WebSockets optional. |

## 4.9 Knowledge Base (FR-KB)

| ID | Requirement |
|----|-------------|
| FR-KB-1 | System MUST support tenant-scoped **articles** (title, body, tags, visibility). |
| FR-KB-2 | System MUST support platform-global articles (read-only for tenants) for product help. |
| FR-KB-3 | System SHOULD support search by keyword/tags; full-text via Postgres. |
| FR-KB-4 | System MAY link articles to learning plan items (Interview Intelligence) and coach recommendations. |
| FR-KB-5 | System MUST version articles and support soft-delete. |
| FR-KB-6 | Org admins manage tenant KB; platform admin manages global KB. |

## 4.10 Enterprise Administration (FR-EA)

| ID | Requirement |
|----|-------------|
| FR-EA-1 | System MUST provide admin console: members, roles, invites, seat usage. |
| FR-EA-2 | System MUST configure tenant policies: AI monthly token budget, feature flags, data retention days. |
| FR-EA-3 | System MUST provide audit log search (who/what/when) for admin actions and sensitive exports. |
| FR-EA-4 | System SHOULD support branding (logo URL, display name) for multi-coach orgs. |
| FR-EA-5 | System SHOULD support CSV export of members and usage. |
| FR-EA-6 | System MUST integrate with existing identity org APIs; not fork identity domain. |
| FR-EA-7 | SSO/SAML is **out of scope for Phase 16 implementation roadmap first slice**; design MUST leave extension points. |

## 4.11 Performance & Cost Optimization (FR-PC)

| ID | Requirement |
|----|-------------|
| FR-PC-1 | Platform MUST expose **AI usage dashboards** (tokens, estimated cost, request counts) per tenant/user/feature. |
| FR-PC-2 | System MUST enforce hard/soft token budgets with clear API errors (`429` / `402` style problem details). |
| FR-PC-3 | System SHOULD cache deterministic catalog responses and expensive read models (Redis). |
| FR-PC-4 | System SHOULD batch N+1-prone cross-BC reads (existing pattern). |
| FR-PC-5 | System MUST provide feature-level kill switches for AI-heavy endpoints. |
| FR-PC-6 | System SHOULD record p95 latency metrics for Phase 16 endpoints (Micrometer). |
| FR-PC-7 | Stub/failover providers remain mandatory for CI and compose. |

## 4.12 Cross-cutting functional rules

| ID | Requirement |
|----|-------------|
| FR-X-1 | All new REST APIs under `/api/v1/...` with JWT (`Roles.HAS_ORG_MEMBER` or finer). |
| FR-X-2 | All errors use problem-detail shape (ADR 002) with `correlationId`. |
| FR-X-3 | Soft-delete preferred for aggregates with user content. |
| FR-X-4 | Idempotency keys SHOULD be supported for send-email, create-event, generate-cover-letter. |
| FR-X-5 | No business feature module may call LLM providers except through `ai-platform`. |

---

# 5. Non-Functional Requirements

| ID | Category | Requirement |
|----|----------|-------------|
| NFR-1 | **Security** | Multi-tenant isolation on every query; OAuth tokens encrypted at rest; least privilege roles |
| NFR-2 | **Privacy** | PII minimization in AI prompts; redaction utilities for logs |
| NFR-3 | **Reliability** | External email/calendar failures MUST NOT corrupt application aggregates; compensations + retries |
| NFR-4 | **Availability** | Core Gen-2 flows remain usable if calendar/email providers are down (degraded mode) |
| NFR-5 | **Latency** | Read dashboards p95 &lt; 500 ms (cached/pre-aggregated); AI endpoints excluded from this budget |
| NFR-6 | **AI latency** | Coach/cover letter p95 &lt; 30 s with timeout aligned to `AI_TIMEOUT_SECONDS` |
| NFR-7 | **Scalability** | Horizontal scale of monolith instances; sticky not required; Redis for rate limit/cache |
| NFR-8 | **Observability** | Structured logs + Micrometer metrics + correlation IDs on all Phase 16 APIs |
| NFR-9 | **Compliance ready** | Audit trail for admin, export, email send; retention policy configurable |
| NFR-10 | **Accessibility** | UI WCAG 2.1 AA target for new Angular screens (Material patterns) |
| NFR-11 | **i18n ready** | Copy externalizable; English first |
| NFR-12 | **Testability** | ArchUnit boundaries; unit tests for domain; contract tests for ports; stub AI |
| NFR-13 | **Backward compatibility** | Existing Interview Intelligence and Application Management APIs remain stable |
| NFR-14 | **Migration** | Flyway-only schema changes; Hibernate validate in prod |

---

# 6. Bounded Contexts

Phase 16 introduces **new Gen-2 (and platform) bounded contexts** as Maven modules. Existing modules are **not redesigned**; integration is via ports/ACL.

## 6.1 Context map (logical)

```
identity ─────────────────────────────► enterprise-admin (policies, seats façade)
notifications (Gen-1) ◄───────────────► notification-center (unification)
billing ◄─────────────────────────────► cost-governance (budgets)
ai-platform ◄── all AI feature BCs

profile-intelligence ──┐
job-intelligence ──────┤
candidate-intelligence ┤
application-management ┼──► analytics-insights
interview-intelligence ┘

company-intelligence ◄──► job-intelligence, application-management, cover-letter, interview-intelligence
recruiter-intelligence ◄──► application-management, email-automation
career-coach ◄──► candidate-intelligence, interview-intelligence, knowledge-base
cover-letter-intelligence ◄──► profile, job, company, application-management
email-automation ◄──► recruiter, application-management, mail adapter
calendar-integration ◄──► application-management, interview-intelligence
knowledge-base ◄──► career-coach, interview-intelligence (links)
performance-cost (cross-cutting services + admin UI data)
```

## 6.2 New / extended bounded contexts

| BC (module name proposed) | Type | Responsibility |
|---------------------------|------|----------------|
| **analytics-insights** | Gen-2 BC | Read models, aggregations, dashboard queries, exports |
| **company-intelligence** | Gen-2 BC | Company profiles, AI company briefs, links |
| **recruiter-intelligence** | Gen-2 BC | Contacts, interactions, follow-up suggestions |
| **career-coach** | Gen-2 BC | Coach workspace, sessions, recommendations |
| **cover-letter-intelligence** | Gen-2 BC | Cover letter versions, generation, scoring |
| **email-automation** | Gen-2 BC | Templates, drafts, send pipeline, audit |
| **calendar-integration** | Gen-2 BC | OAuth connections, events, sync status |
| **notification-center** | Gen-2 BC (or evolve Gen-1) | Unified inbox, preferences, delivery |
| **knowledge-base** | Gen-2 BC | Articles, search, versioning |
| **enterprise-admin** | Platform BC | Tenant policies, branding, audit search, seat views |
| **cost-governance** *(may live in ai-platform + enterprise-admin)* | Cross-cutting | Budgets, usage metering façades, kill switches |

**Optional packaging note:**  
`performance-cost` is not only a UI; metering may extend `ai-platform` metrics + `enterprise-admin` policy. Prefer **no god module**: keep feature AI prompts inside each BC; keep raw provider calls only in `ai-platform`.

## 6.3 Existing BCs (consumers / providers) — unchanged ownership

| Existing BC | Phase 16 role |
|-------------|---------------|
| profile-intelligence | Source of profile snapshots |
| document-platform | Optional cover letter PDF storage |
| resume-parser | Unchanged; may feed coach context |
| candidate-intelligence | Coach & analytics inputs |
| job-intelligence | Company link target; cover letter / analytics |
| resume-optimizer | Analytics correlation |
| application-management | Funnel analytics, email/calendar hooks, cover letter ref |
| interview-intelligence | Readiness metrics; coach deep links; KB links |
| ai-platform | Sole LLM gateway |
| agent-runtime / orchestrator / tools | Optional later for multi-step coach agents (not required for v1 coach chat) |
| identity | AuthZ, members, roles |
| notifications | Legacy in-app; migrate toward notification-center |
| billing | Plans/limits collaboration |
| common | Ports, DDD, tenancy, errors |

---

# 7. Module Responsibilities

Each new module follows Gen-2 hexagonal dialect:

```
application/   (service, port, dto, mapper)
domain/model/  (aggregates, VOs, domain events)
infrastructure/(web, persistence, *adapters)
config/
resources/db/migration/  (Flyway when implemented)
```

| Module | Owns | Does not own |
|--------|------|--------------|
| analytics-insights | Aggregated read models, dashboard APIs, export jobs | Source-of-truth application/interview writes |
| company-intelligence | Company aggregate, briefs, company↔job links | Job postings themselves |
| recruiter-intelligence | Contact graph, interactions | Email transport |
| career-coach | Sessions, plans, recommendations | Mock interview engine |
| cover-letter-intelligence | Letter versions & generation | Final application status |
| email-automation | Templates, drafts, send state machine | In-app notification inbox |
| calendar-integration | Connections, external events | Application interview domain fields (mirrors only) |
| notification-center | Inbox items, preferences, delivery adapters | Business rules of source BCs |
| knowledge-base | Articles & search | Interview question catalog |
| enterprise-admin | Policies, branding, admin audit views | Identity user password store |
| cost-governance | Budgets, usage query API, feature flags for AI | Provider API keys (ai-platform only) |

---

# 8. Integration with Existing Modules

## 8.1 Integration principles

1. **ACL adapters** in infrastructure map foreign services → local snapshots.  
2. **Domain events** for side effects (notify, analytics append-only).  
3. **No circular Maven deps**: if A needs B and B needs A, use events or move shared contract to `common.port`.  
4. **AFTER_COMMIT** publication for notifications/email triggers.

## 8.2 Key integration flows

### Analytics

```
application-management (timeline, status, analytics events)
interview-intelligence (readiness, mocks)
candidate-intelligence (scores)
        → analytics-insights (read model builders / scheduled rollups)
        → REST dashboard
```

### Company Intelligence

```
User creates company → optional AI brief (ai-platform)
Job Intelligence job may reference companyId
Application may reference companyId
Interview Prep companyContext may hydrate from company-intelligence
Cover letter generation may include company brief snapshot
```

### Recruiter Intelligence

```
Application recruiter fields ↔ Recruiter Contact (sync policy: II preferred canonical)
Email automation resolves To: from recruiter contact
Follow-up suggestions write Notification + optional Calendar task
```

### Career Coach

```
ProfileSnapshot + CandidateAnalysis + LearningPlan + Application funnel summary
        → CareerCoachApplicationService
        → ai-platform chat (versioned prompts owned by career-coach module)
        → recommendations + deep links (prep, practice, optimize)
```

### Cover Letter

```
Profile + Job (+ Company) snapshots → generate → CoverLetterVersion
ApplicationManagement.coverLetterRef ← version id
Optional DocumentPlatform store for PDF export
```

### Email Automation

```
Draft context from Application + Recruiter + Company
User approves → MailPort.send
Audit row + Notification "email sent"
Domain event ApplicationTouched (optional)
```

### Calendar

```
OAuth connect → CalendarConnection
On interview scheduled (AM or user action) → CalendarPort.upsertEvent
Sync status visible in Notification Center on failure
```

### Notification Center

```
Any BC → DomainEvent → NotificationCenter handler → InboxItem
Gen-1 NotificationPort may adapt to same store
```

### Knowledge Base

```
Admin authors article
Coach / Learning plan item references articleId
Search API for UI help drawer
```

### Enterprise Admin

```
identity members/roles APIs reused
enterprise-admin stores TenantPolicy, branding, audit search index
cost-governance reads AI usage from ai-platform metrics store / append-only usage table
```

### Agent platform (optional later)

Career coach multi-step research MAY use agent-orchestrator in a future phase; **Phase 16 v1 coach is single-gateway chat**, not agent graphs.

---

# 9. AI Interaction Points (via ai-platform only)

| Feature | Prompt owner (module) | Operation | Inputs (snapshots) | Outputs (local types) | Guardrails |
|---------|----------------------|-----------|--------------------|------------------------|------------|
| Company brief | company-intelligence | Chat | User notes, domain, industry | CompanyBrief VO | Max tokens; no live scrape claim |
| Recruiter follow-up tip | recruiter-intelligence | Chat | Last interactions, stage | Suggestion text | Deterministic schedule preferred first |
| Career coach chat | career-coach | Chat (multi-turn) | Profile, CI, II weaknesses | Message + actions | Session budget; PII filter |
| Coach weekly plan | career-coach | Chat | Goals + gaps | Plan items | Cache until refresh |
| Cover letter generate | cover-letter-intelligence | Chat | Profile, job, company | Letter body | Top-K facts only |
| Cover letter rewrite | cover-letter-intelligence | Chat | Prior version + instruction | New version | Force flag |
| Email draft | email-automation | Chat | Template + context | Subject + body | User must approve send |
| KB assist (optional) | knowledge-base | Chat | Article draft seed | Draft markdown | Admin only |
| Analytics narrative (optional) | analytics-insights | Chat | Aggregates only | Natural language summary | No raw PII dumps |

**ai-platform contracts used**

- `AIChatGateway` / chat provider with retry + failover  
- Versioned prompts via prompt registry pattern (feature-local template IDs registered at config)  
- `TokenCounter` / `CostCalculator` for governance  
- Stub provider for CI/compose  

**Forbidden**

- Direct HTTP to xAI/OpenAI/Anthropic from feature modules  
- Putting API keys in BC config beyond env var **names** already owned by ai-platform  
- Using legacy `ai` module for new Phase 16 features  

---

# 10. Domain Model

## 10.1 Aggregates, entities, value objects

### analytics-insights

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `AnalyticsSnapshot` | Aggregate (or materialized read model) | tenantId, ownerUserId?, periodStart/End, metrics map, generatedAt |
| `FunnelMetrics` | VO | counts by ApplicationStatus, conversion rates |
| `ReadinessTrendPoint` | VO | date, avgScore, mockCount |
| `AnalyticsExportJob` | Entity | format, status, storageRef |

### company-intelligence

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `CompanyProfile` | Aggregate root | tenantId, name, domain, industry, sizeBand, notes, status |
| `CompanyBrief` | Entity / VO on aggregate | summary, cultureThemes, interviewThemes, risks, confidence, model meta |
| `CompanyJobLink` | Entity | companyId, jobId (unique per tenant) |
| `CompanySource` | VO | USER_PASTE, USER_URL, AI_INFERENCE |

### recruiter-intelligence

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `RecruiterContact` | Aggregate root | tenantId, ownerUserId, name, emailNorm, phones, companyId?, title |
| `RecruiterInteraction` | Entity | channel, direction, occurredAt, summary, applicationId? |
| `FollowUpSuggestion` | VO | suggestedAt, reason, confidence |
| Invariant | | emailNorm unique per tenant when present |

### career-coach

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `CoachWorkspace` | Aggregate root | tenantId, ownerUserId, goals, targetRoles, horizon |
| `CoachSession` | Entity | status, startedAt, endedAt, tokenUsage |
| `CoachMessage` | Entity | role USER/ASSISTANT/SYSTEM, content, createdAt |
| `CoachRecommendation` | Entity | type, payload, status OPEN/DONE/DISMISSED, deepLink |
| `CoachPlan` | Entity | items ordered, refreshAt |

### cover-letter-intelligence

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `CoverLetterSet` | Aggregate root | tenantId, ownerUserId, profileId, jobId, companyId?, applicationId? |
| `CoverLetterVersion` | Entity | versionNumber, body, tone, language, alignmentScore, aiMeta |
| Invariant | | versions append-only; rollback creates new version from old body |

### email-automation

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `EmailTemplate` | Aggregate | tenantId, key, subjectTemplate, bodyTemplate, channel |
| `EmailDraft` | Aggregate | to, cc, subject, body, status DRAFT/SCHEDULED/SENT/FAILED/CANCELLED |
| `EmailSendAttempt` | Entity | attemptedAt, providerMsgId, error |
| Invariant | | SENT is terminal success; cancel only before send |

### calendar-integration

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `CalendarConnection` | Aggregate | provider, status, externalAccount, tokenRef, scopes |
| `CalendarEventLink` | Aggregate | localType INTERVIEW/FOLLOW_UP/MOCK, localRefId, externalEventId, syncStatus |
| Invariant | | one active connection per provider per user (configurable) |

### notification-center

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `InboxItem` | Aggregate | category, title, body, href, readAt, archivedAt, sourceEventId |
| `NotificationPreference` | Aggregate | per-category toggles, quietHours |
| Invariant | | sourceEventId unique for idempotent delivery |

### knowledge-base

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `KbArticle` | Aggregate | scope TENANT/GLOBAL, title, slug, body, tags, published |
| `KbArticleVersion` | Entity | versionNumber, body, editorUserId |
| `KbArticleLink` | VO | targetType LEARNING_ITEM/COACH_REC/HELP, targetId |

### enterprise-admin / cost-governance

| Type | Kind | Key attributes / rules |
|------|------|------------------------|
| `TenantPolicy` | Aggregate | aiMonthlyTokenBudget, aiSoftLimitPct, retentionDays, featureFlags |
| `TenantBranding` | VO | logoUrl, displayName |
| `AdminAuditEntry` | Entity | actor, action, target, payload, at |
| `AiUsageCounter` | Entity / timeseries | tenantId, userId, feature, tokens, costEstimate, period |

## 10.2 Domain events (illustrative)

| Event | Publisher BC | Consumers |
|-------|--------------|-----------|
| `CompanyBriefGenerated` | company-intelligence | notification-center (optional) |
| `RecruiterFollowUpDue` | recruiter-intelligence | notification-center, calendar-integration |
| `CoachRecommendationCreated` | career-coach | notification-center |
| `CoverLetterVersionCreated` | cover-letter-intelligence | application-management (optional auto-link), analytics |
| `EmailSendRequested` / `EmailSent` / `EmailSendFailed` | email-automation | notification-center, analytics |
| `CalendarSyncFailed` | calendar-integration | notification-center |
| `InboxItemCreated` | notification-center | (realtime fanout) |
| `KbArticlePublished` | knowledge-base | search index update |
| `TenantPolicyChanged` | enterprise-admin | cost-governance, feature flags cache |
| `AiBudgetThresholdReached` | cost-governance | notification-center, enterprise-admin |
| Existing AM/II events | application-management, interview-intelligence | analytics-insights, notification-center |

Events implement `common.ddd.DomainEvent` and publish via `DomainEventPublisher` AFTER_COMMIT.

---

# 11. Logical Database Design (no SQL)

## 11.1 Conventions

- PostgreSQL 16; Flyway versions **V18+** (continue after Interview Intelligence V17).  
- Table prefixes per BC (examples below).  
- All tenant tables: `tenant_id UUID NOT NULL`.  
- Soft-delete: `deleted_at TIMESTAMPTZ NULL` where content is user-owned.  
- Optimistic locking: `row_version` / `@Version` on aggregates.  
- JSONB for flexible metrics maps and AI metadata (same style as AM/II).  
- Indexes on `(tenant_id, owner_user_id)`, foreign business keys, and time columns for dashboards.

## 11.2 Proposed table groups

### analytics (`an_`)

| Table | Purpose |
|-------|---------|
| `an_snapshots` | Period rollups per user/tenant |
| `an_snapshot_metrics` | Normalized metric rows (or JSONB on snapshot) |
| `an_export_jobs` | Async CSV export status |

### company (`co_`)

| Table | Purpose |
|-------|---------|
| `co_companies` | Company aggregate |
| `co_briefs` | Latest/history briefs |
| `co_job_links` | company↔job |

### recruiter (`ri_`)

| Table | Purpose |
|-------|---------|
| `ri_contacts` | Recruiter aggregate |
| `ri_interactions` | Touch history |
| `ri_application_links` | contact↔application |

### career coach (`cc_`)

| Table | Purpose |
|-------|---------|
| `cc_workspaces` | Coach workspace |
| `cc_sessions` | Chat sessions |
| `cc_messages` | Messages |
| `cc_recommendations` | Action items |
| `cc_plans` | Structured plans |

### cover letter (`cl_`)

| Table | Purpose |
|-------|---------|
| `cl_letter_sets` | Set root per profile+job |
| `cl_versions` | Immutable versions |

### email (`em_`)

| Table | Purpose |
|-------|---------|
| `em_templates` | Templates |
| `em_drafts` | Draft/send aggregates |
| `em_send_attempts` | Provider attempts |

### calendar (`ca_`)

| Table | Purpose |
|-------|---------|
| `ca_connections` | OAuth connections (token ref, not raw token if vault used) |
| `ca_event_links` | Local↔external mapping |

### notifications (`nc_`)

| Table | Purpose |
|-------|---------|
| `nc_inbox_items` | Unified inbox |
| `nc_preferences` | User prefs |

### knowledge base (`kb_`)

| Table | Purpose |
|-------|---------|
| `kb_articles` | Articles |
| `kb_article_versions` | History |
| `kb_article_links` | Deep links |

### enterprise / cost (`ea_`, `cg_`)

| Table | Purpose |
|-------|---------|
| `ea_tenant_policies` | Budgets, flags, retention |
| `ea_branding` | Branding |
| `ea_admin_audit` | Admin audit |
| `cg_ai_usage_daily` | Rollup usage |
| `cg_ai_usage_events` | Optional append-only detail (sampled) |

## 11.3 Cross-BC references

Store **UUIDs only** (profileId, jobId, applicationId, prepId, documentId). No cross-schema foreign keys required; validate via ports at write time (same as Interview Intelligence).

---

# 12. REST API Specification (no implementation)

Base: `/api/v1`  
Auth: `Authorization: Bearer <accessToken>`  
Errors: problem+json (ADR 002)

## 12.1 Analytics Dashboard

| Method | Path | Description |
|--------|------|-------------|
| GET | `/analytics/dashboard` | Current user dashboard (query: `from`, `to`) |
| GET | `/analytics/dashboard/org` | Org cohort dashboard (admin/recruiter) |
| GET | `/analytics/funnel` | Funnel breakdown |
| GET | `/analytics/readiness-trend` | II readiness series |
| POST | `/analytics/exports` | Start CSV export |
| GET | `/analytics/exports/{exportId}` | Export status / download link |

## 12.2 Company Intelligence

| Method | Path | Description |
|--------|------|-------------|
| POST | `/company-intelligence/companies` | Create company |
| GET | `/company-intelligence/companies` | List/search |
| GET | `/company-intelligence/companies/{id}` | Get |
| PUT | `/company-intelligence/companies/{id}` | Update |
| DELETE | `/company-intelligence/companies/{id}` | Soft-delete |
| POST | `/company-intelligence/companies/{id}/brief` | Generate/refresh AI brief |
| POST | `/company-intelligence/companies/{id}/jobs/{jobId}` | Link job |
| DELETE | `/company-intelligence/companies/{id}/jobs/{jobId}` | Unlink |

## 12.3 Recruiter Intelligence

| Method | Path | Description |
|--------|------|-------------|
| POST | `/recruiter-intelligence/contacts` | Create contact |
| GET | `/recruiter-intelligence/contacts` | List/search |
| GET | `/recruiter-intelligence/contacts/{id}` | Get |
| PUT | `/recruiter-intelligence/contacts/{id}` | Update |
| DELETE | `/recruiter-intelligence/contacts/{id}` | Soft-delete |
| POST | `/recruiter-intelligence/contacts/{id}/interactions` | Add interaction |
| GET | `/recruiter-intelligence/contacts/{id}/interactions` | List interactions |
| GET | `/recruiter-intelligence/contacts/{id}/suggestions` | Follow-up suggestions |
| POST | `/recruiter-intelligence/contacts/{id}/applications/{applicationId}` | Link application |

## 12.4 AI Career Coach

| Method | Path | Description |
|--------|------|-------------|
| GET | `/career-coach/workspace` | Get or create workspace |
| PUT | `/career-coach/workspace` | Update goals/preferences |
| POST | `/career-coach/sessions` | Start session |
| GET | `/career-coach/sessions` | List sessions |
| GET | `/career-coach/sessions/{sessionId}` | Session + messages |
| POST | `/career-coach/sessions/{sessionId}/messages` | Send user message; return assistant |
| POST | `/career-coach/plan/refresh` | Rebuild plan |
| GET | `/career-coach/plan` | Current plan |
| GET | `/career-coach/recommendations` | List |
| PATCH | `/career-coach/recommendations/{id}` | Dismiss/complete |

## 12.5 Cover Letter Intelligence

| Method | Path | Description |
|--------|------|-------------|
| POST | `/cover-letter-intelligence/generate` | Create set + v1 body (profileId, jobId, …) |
| GET | `/cover-letter-intelligence/sets` | List by profile/job |
| GET | `/cover-letter-intelligence/sets/{setId}` | Set + versions summary |
| GET | `/cover-letter-intelligence/sets/{setId}/versions/{versionId}` | Version detail |
| POST | `/cover-letter-intelligence/sets/{setId}/regenerate` | New AI version |
| PUT | `/cover-letter-intelligence/sets/{setId}/versions/{versionId}/edit` | User edit → new version |
| POST | `/cover-letter-intelligence/sets/{setId}/link-application/{applicationId}` | Set AM coverLetterRef |

## 12.6 Email Automation

| Method | Path | Description |
|--------|------|-------------|
| GET | `/email-automation/templates` | List templates |
| POST | `/email-automation/templates` | Create (admin/user) |
| PUT | `/email-automation/templates/{id}` | Update |
| POST | `/email-automation/drafts` | Create draft (optional AI) |
| GET | `/email-automation/drafts` | List |
| GET | `/email-automation/drafts/{id}` | Get |
| PUT | `/email-automation/drafts/{id}` | Edit |
| POST | `/email-automation/drafts/{id}/schedule` | Schedule |
| POST | `/email-automation/drafts/{id}/send` | Send now |
| POST | `/email-automation/drafts/{id}/cancel` | Cancel scheduled |

## 12.7 Calendar Integration

| Method | Path | Description |
|--------|------|-------------|
| GET | `/calendar/connections` | List connections |
| POST | `/calendar/connections/{provider}/start` | OAuth start (returns URL) |
| POST | `/calendar/connections/{provider}/callback` | OAuth callback handling |
| DELETE | `/calendar/connections/{id}` | Disconnect |
| POST | `/calendar/events` | Create/link event |
| PUT | `/calendar/events/{id}` | Update |
| DELETE | `/calendar/events/{id}` | Cancel external + local |
| GET | `/calendar/events` | List linked events |

## 12.8 Notification Center

| Method | Path | Description |
|--------|------|-------------|
| GET | `/notification-center` | Inbox (filters: unread, category) |
| POST | `/notification-center/{id}/read` | Mark read |
| POST | `/notification-center/read-all` | Mark all read |
| POST | `/notification-center/{id}/archive` | Archive |
| GET | `/notification-center/preferences` | Get prefs |
| PUT | `/notification-center/preferences` | Update prefs |
| GET | `/notification-center/stream` | SSE optional |

## 12.9 Knowledge Base

| Method | Path | Description |
|--------|------|-------------|
| GET | `/knowledge-base/articles` | Search/list (tenant + global) |
| GET | `/knowledge-base/articles/{id}` | Get article |
| POST | `/knowledge-base/articles` | Create (admin) |
| PUT | `/knowledge-base/articles/{id}` | Update (admin) |
| POST | `/knowledge-base/articles/{id}/publish` | Publish |
| DELETE | `/knowledge-base/articles/{id}` | Soft-delete |

## 12.10 Enterprise Administration

| Method | Path | Description |
|--------|------|-------------|
| GET | `/enterprise/policy` | Get tenant policy |
| PUT | `/enterprise/policy` | Update (ORG_ADMIN) |
| GET | `/enterprise/branding` | Get branding |
| PUT | `/enterprise/branding` | Update branding |
| GET | `/enterprise/audit` | Search admin audit |
| GET | `/enterprise/usage` | AI + seat usage summary |
| GET | `/enterprise/members-usage` | Per-member usage (admin) |

*Member CRUD remains on existing `/org/members` identity APIs.*

## 12.11 Performance & Cost

| Method | Path | Description |
|--------|------|-------------|
| GET | `/cost/usage` | Current period usage (user or admin scope) |
| GET | `/cost/usage/daily` | Daily series |
| GET | `/cost/features` | Feature flag / kill switch status (admin) |
| PUT | `/cost/features/{featureKey}` | Enable/disable AI feature (admin) |

## 12.12 Representative request/response shapes (logical)

**Create company**

```json
{
  "name": "Val Systems",
  "domain": "val.example",
  "industry": "Software",
  "sizeBand": "MID",
  "notes": "Platform engineering culture; strong interview loop"
}
```

**Generate cover letter**

```json
{
  "profileId": "uuid",
  "jobId": "uuid",
  "companyId": "uuid",
  "applicationId": "uuid",
  "tone": "PROFESSIONAL",
  "maxWords": 350,
  "language": "en"
}
```

**Coach message**

```json
{
  "content": "I want to transition from backend Java to platform engineering in 6 months."
}
```

---

# 13. UI/UX Screen Specification (no Angular code)

Primary shell: existing Angular 20 + Material app shell with auth guard.

## 13.1 Information architecture

```
/app
  /dashboard                 → enhanced home (embed analytics widgets)
  /analytics                 → Analytics Dashboard
  /companies                 → Company Intelligence list/detail
  /recruiters                → Recruiter Intelligence
  /coach                     → AI Career Coach
  /cover-letters             → Cover Letter Intelligence
  /email                     → Email drafts/templates
  /calendar                  → Calendar connections & events
  /notifications             → Notification Center (also header bell)
  /knowledge                 → Knowledge Base
  /admin                     → Enterprise Administration (role-gated)
  /admin/usage               → Performance & Cost
  … existing profile, jobs, applications, interview-intelligence/*
```

## 13.2 Screens

| Screen | Purpose | Key components | States |
|--------|---------|----------------|--------|
| **Analytics Dashboard** | Funnel + trends | KPI cards, funnel chart, readiness chart, date range, export | loading, empty, error, populated |
| **Org Analytics** | Cohort view | Team table, conversion by member | admin-only empty |
| **Companies list** | Search companies | table/cards, create button | empty CTA |
| **Company detail** | Brief + links | summary, AI brief panel, linked jobs/apps, regenerate | AI generating |
| **Recruiters list** | CRM-lite | search, last touch, next follow-up | empty |
| **Recruiter detail** | Timeline | interactions timeline, link application, log touch | |
| **Coach home** | Goals + plan | goal editor, plan checklist, recommendations | |
| **Coach chat** | Session UI | message list, composer, token meter, stop | streaming/waiting |
| **Cover letters list** | By job | cards with version count | |
| **Cover letter editor** | Review/edit | side-by-side job highlights, regenerate, copy, link to application | |
| **Email drafts** | Pipeline | tabs Draft/Scheduled/Sent, composer | send confirm dialog |
| **Email templates** | Manage templates | list + editor | admin/user |
| **Calendar settings** | Connect providers | OAuth buttons, status chips | reconnect error |
| **Calendar events** | Linked events | list with sync status | |
| **Notification Center** | Inbox | filters, mark read, deep links | realtime badge |
| **Notification prefs** | Quiet hours | toggles per category | |
| **KB home** | Browse/search | tags, featured, search | |
| **KB article** | Reader | markdown body, related links | |
| **KB admin editor** | Authoring | title, tags, publish | |
| **Enterprise admin** | Policy | budgets, retention, flags, branding | |
| **Usage & cost** | Metering | charts tokens/cost, top features | soft-limit warning banner |
| **Header bell** | Global | unread count, popover | |

## 13.3 UX principles

- Reuse II patterns: **loading spinner**, **empty state**, **error panel**, toasts.  
- AI actions always **explicit** (button: Generate / Refresh) with cost hint when near budget.  
- Destructive/send actions use **confirm dialogs**.  
- Deep links from notifications land on exact entity screens.  
- Mobile: stack KPIs; coach chat full-width; tables → cards.  
- No redesign of existing Interview Intelligence screens—**compose** company/recruiter widgets into them later via optional panels.

## 13.4 Primary user journeys (UI)

1. **Monday planning:** Analytics → Coach plan → Calendar week.  
2. **Apply pack:** Job → Cover letter → Link application → Email draft to recruiter.  
3. **Interview week:** Company brief → II prep → Calendar event → Notifications.  
4. **Admin Monday:** Usage vs budget → adjust flags → audit export.

---

# 14. Security Considerations

| Area | Control |
|------|---------|
| **Tenancy** | Every query filtered by `tenant_id`; ArchUnit + repository conventions |
| **AuthN/Z** | JWT; method security; admin endpoints `ORG_ADMIN` / `ORG_OWNER` |
| **OAuth tokens** | Store encrypted or external secret ref; never log; never send to LLM |
| **PII in prompts** | Minimize; strip secrets; configurable redaction |
| **Email abuse** | Rate limits, daily caps, verified-from addresses only |
| **Calendar scope** | Least scopes; disconnect revokes |
| **Export** | Audit admin exports; short-lived download links (document-platform pattern) |
| **KB** | GLOBAL articles read-only to tenants; write = platform admin |
| **Cost attacks** | Budgets + per-user rate limits on AI endpoints |
| **SSRF** | User-provided company URLs validated; no server-side open fetch without allowlist (v1 prefer paste-only) |
| **CORS** | Existing `APP_CORS_ORIGINS` |
| **Problem details** | No stack traces to clients |
| **Secrets** | `.env` / K8s secrets; ADR 003 |

---

# 15. Performance Considerations

| Topic | Approach |
|-------|----------|
| Dashboard | Pre-aggregate nightly/hourly + on-demand partial refresh; avoid live multi-BC fan-out on every page load |
| Lists | Cursor/offset pagination; default page sizes 20–50 |
| N+1 | Batch ports for profile/job names on list screens |
| AI | Bound max tokens; top-K context; timeouts; async generation endpoints where UX allows (`202` + poll) |
| Search | Postgres full-text for KB; avoid unbounded `LIKE %` |
| Cache | Redis for policy flags, usage counters, dashboard snapshots |
| Indexes | Time-series and `(tenant_id, created_at)` on inbox, usage, interactions |
| Frontend | Lazy routes per feature area; virtual scroll for long inboxes |

---

# 16. Scalability Considerations

| Dimension | Strategy |
|-----------|----------|
| **Compute** | Stateless monolith replicas behind load balancer |
| **DB** | Single Postgres primary; read replicas later for analytics if needed |
| **AI** | Provider failover; queue optional for bulk cover-letter batches |
| **Email** | Provider queues; exponential backoff on `EmailSendAttempt` |
| **Multi-tenant growth** | Partition large tables by time if inbox/usage explode |
| **Feature flags** | Disable AI-heavy BCs per tenant without redeploy |
| **Agents** | Keep out of hot path; coach chat synchronous with strict budgets first |
| **Modular monolith** | Extract calendar/email to sidecars only if SLOs demand (not default) |

---

# 17. Risks

| ID | Risk | Impact | Mitigation |
|----|------|--------|------------|
| R1 | Scope explosion across 11 capabilities | Delayed delivery | Roadmap slices (Section 20); MVP per BC |
| R2 | Analytics inconsistency vs live AM status | User distrust | Single source of truth + scheduled reconcile job |
| R3 | Email deliverability / spam | Domain reputation | Caps, templates review, SPF/DKIM ops guide |
| R4 | OAuth provider complexity | Calendar flaky | Degraded mode; clear sync errors |
| R5 | AI cost runaway (coach chat) | Margin erosion | Hard budgets, session caps, soft warnings |
| R6 | PII leakage into prompts/logs | Compliance | Redaction, prompt audits, no tokens in prompts |
| R7 | Duplicate recruiter data (AM fields vs RI) | Confusion | Canonical RI + migration/sync policy |
| R8 | Notification noise | Feature abandonment | Preferences, quiet hours, smart grouping |
| R9 | Module dependency cycles | Build/ArchUnit failure | Events + common ports |
| R10 | Legal claims on company AI briefs | Liability | Disclaimers; user-sourced context first |
| R11 | Gen-1 notifications dual-write | Inconsistent inbox | Strangler façade to notification-center |
| R12 | Enterprise expectations (SSO) | Lost deals | Document SSO as Phase 16.x+ extension |

---

# 18. Assumptions

1. Modular monolith remains the deployable unit through Phase 16.  
2. Gen-2 Profile Intelligence + Job Intelligence remain canonical IDs for new features.  
3. Application Management remains canonical application engine (`/api/v1/applications`).  
4. Interview Intelligence remains the interview prep/mock/learning engine.  
5. `ai-platform` remains the only LLM integration surface.  
6. Compose/staging may run with **stub** AI; production configures real providers.  
7. English-first UI; currency/time via existing tenant/user settings where present.  
8. OAuth apps (Google/Microsoft) will be provisioned by operators; not in-repo secrets.  
9. Flyway continues global versioning in the deployable app (or module classpath crawl as today).  
10. Angular 20 + Material remains the primary UI.  
11. Billing plan limits may map onto `TenantPolicy` budgets.  
12. No microservices split is required to meet Phase 16 SLOs.

---

# 19. Open Questions

| ID | Question | Owner | Default if unresolved |
|----|----------|-------|----------------------|
| Q1 | Should notification-center **replace** Gen-1 `notifications` or wrap it? | Architecture | Wrap in Phase 16.1; migrate later |
| Q2 | Async vs sync cover letter generation? | Product/Eng | Sync with timeout first; async if p95 fails |
| Q3 | Is company URL fetch allowed (server-side)? | Security/Legal | Paste-only in v1 |
| Q4 | Shared coach workspaces for recruiter→candidate? | Product | Owner-only v1; share later |
| Q5 | Store calendar refresh tokens in DB or external vault? | Security | Encrypted DB column v1; vault later |
| Q6 | Multi-language cover letters priority? | Product | English only v1 |
| Q7 | Should analytics use CQRS separate DB? | Architecture | Same Postgres v1 |
| Q8 | Agent-orchestrator for coach research? | AI Arch | Not in v1 |
| Q9 | SSO timeline for enterprise? | Sales/Product | Post–16.0 |
| Q10 | Unify legacy `/ai/cover-letter` with Cover Letter Intelligence? | Eng | New BC owns; legacy deprecate path |
| Q11 | Realtime transport: SSE vs polling vs WS? | Frontend | Polling + optional SSE |
| Q12 | Who pays for shared org AI budget—org or user? | Product | Org budget with per-user soft caps |

---

# 20. Recommended Implementation Roadmap

Implementation is **out of scope for this document**. The following is the recommended sequencing to protect architecture quality and ship value early.

## 20.1 Principles

- One BC per vertical slice where possible (schema + API + UI + tests).  
- Ship behind feature flags.  
- No redesign of working II/AM UIs unless integration widgets are required.  
- AI always through ai-platform; ArchUnit rules extended for new packages.

## 20.2 Suggested phases

| Slice | Name | Delivers | Depends on |
|-------|------|----------|------------|
| **16.1** | Notification Center + preferences | Unified inbox, header bell, event handlers from AM/II | identity, existing events |
| **16.2** | Analytics Dashboard | User funnel + readiness trend + export | AM, II read models |
| **16.3** | Cost Governance + Enterprise Policy | Budgets, usage API, admin policy UI, kill switches | ai-platform metrics, identity |
| **16.4** | Company Intelligence | Company CRUD + AI brief + links | ai-platform, job-intelligence |
| **16.5** | Cover Letter Intelligence | Generate/version/link to applications | profile, job, company optional, AM |
| **16.6** | Recruiter Intelligence | Contacts + interactions + suggestions | AM |
| **16.7** | Email Automation | Templates, draft/send, audit | recruiter, mail port, NC |
| **16.8** | Calendar Integration | OAuth, event link, sync errors → NC | AM interviews, OAuth apps |
| **16.9** | AI Career Coach | Workspace, chat, plan, recommendations | CI, II, KB optional |
| **16.10** | Knowledge Base | Articles, search, admin editor, links | enterprise roles |
| **16.11** | Enterprise Admin polish | Branding, audit search, org analytics | 16.2, 16.3 |
| **16.12** | Performance hardening | Caching, rollup jobs, load tests, cost dashboards | all |

## 20.3 Cross-slice workstreams

| Workstream | Activities |
|------------|------------|
| **Platform** | Feature flags, usage metering tables, Redis cache keys, Micrometer SLIs |
| **Security** | OAuth design review, prompt redaction checklist, admin audit |
| **UX** | Shared empty/loading/error; notification bell; admin shell |
| **QA** | Contract tests per OpenAPI; multi-tenant isolation tests; AI stub suites |
| **Docs** | Per-BC ADR + OpenAPI YAML (as with prior phases) |
| **Ops** | Runbooks for email/calendar outages; budget alert playbooks |

## 20.4 Definition of Done (per slice)

1. Spec → ADR (if architectural decision) → module skeleton → Flyway → API → UI → tests → ArchUnit green.  
2. `mvn verify` + `ng lint/test/build` green.  
3. Docker compose smoke for new endpoints.  
4. No foreign BC types in application/domain.  
5. AI only via ai-platform.  
6. Problem-detail errors + correlation IDs.  
7. OpenAPI published under `docs/`.

## 20.5 Out of roadmap (explicit backlog)

- SAML/OIDC enterprise SSO  
- Mobile native apps  
- Public API partner program  
- Employer-side ATS  
- Custom model fine-tuning  
- Automatic third-party job board apply bots  

---

# Appendix A – Alignment with existing architecture

| Concern | Existing standard | Phase 16 compliance |
|---------|-------------------|---------------------|
| Deployable | Single Spring Boot `app` | Keep |
| Modules | Maven BCs | New modules listed in §6 |
| Layering | Gen-2 hexagonal dialect | Required |
| Events | `DomainEventPublisher` AFTER_COMMIT | Required for NC/email/analytics |
| Errors | ADR 002 problem details | Required |
| AI | ai-platform only | Required (§9) |
| Tenancy | `UserPrincipal` tenant + user | Required |
| Schema | Flyway, validate | V18+ logical only here |
| UI | Angular 20 Material | Screen specs only (§13) |
| Agents | runtime/orchestrator/tools | Optional later; not v1 coach core |

---

# Appendix B – Capability → BC → AI → UI map

| Capability | Primary BC | AI? | Primary UI |
|------------|------------|-----|------------|
| Analytics Dashboard | analytics-insights | Optional narrative | `/app/analytics` |
| Company Intelligence | company-intelligence | Yes (brief) | `/app/companies` |
| Recruiter Intelligence | recruiter-intelligence | Optional tips | `/app/recruiters` |
| AI Career Coach | career-coach | Yes (chat/plan) | `/app/coach` |
| Cover Letter Intelligence | cover-letter-intelligence | Yes | `/app/cover-letters` |
| Email Automation | email-automation | Yes (draft) | `/app/email` |
| Calendar Integration | calendar-integration | No | `/app/calendar` |
| Notification Center | notification-center | No | `/app/notifications` + bell |
| Knowledge Base | knowledge-base | Optional assist | `/app/knowledge` |
| Enterprise Administration | enterprise-admin | No | `/app/admin` |
| Performance & Cost | cost-governance + admin | Metering only | `/app/admin/usage` |

---

# Appendix C – Document history

| Version | Date | Notes |
|---------|------|-------|
| 16.0-spec | 2026-08-01 | Initial Phase 16 Product Enhancements specification (docs only) |

---

**End of specification.**  
**No implementation artifacts are included in this phase.**

**STOP**
