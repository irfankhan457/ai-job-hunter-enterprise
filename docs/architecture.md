# Architecture

AI Job Hunter Enterprise is a **production multi-tenant SaaS** for AI-assisted job hunting: candidates maintain profiles, ingest and search jobs, score matches, track applications, generate tailored documents, and manage plans.

This document describes the **as-built** system. For HTTP contracts see [api-overview.md](api-overview.md) and [api/openapi.json](api/openapi.json).

---

## Style

**Pragmatic modular monolith + Hexagonal Architecture + DDD (where invariants matter).**

- **One deployable** Spring Boot application (`backend/app`).
- **Bounded contexts** as **Maven modules** under `backend/` (not microservices).
- **Hexagonal (ports & adapters)** layering; Gen-2 packages use `application/port` + `infrastructure/*`.
- **Domain-Driven Design** building blocks for aggregates, domain events, and invariant violations.
- **Not textbook Clean Architecture**: JPA entities may live in domain packages (ADR 001); Spring annotations on application services are intentional.

```
                    ┌──────────────────────────┐
                    │   Driving adapters       │
                    │  REST / Domain events    │
                    └────────────┬─────────────┘
                                 │ inbound ports / application services
                    ┌────────────▼─────────────┐
                    │   Application services   │
                    │   (use-case orchestration)│
                    │   local snapshots / ports │
                    └────────────┬─────────────┘
                                 │
                    ┌────────────▼─────────────┐
                    │   Domain model           │
                    │ aggregates · rules       │
                    └────────────┬─────────────┘
                                 │ outbound ports
                    ┌────────────▼─────────────┐
                    │   Driven adapters        │
                    │ JPA · AI platform · ACL  │
                    │ mail · Stripe · storage  │
                    └──────────────────────────┘
```

---

## Runtime stack

| Layer | Technology |
|-------|------------|
| Language | **Java 24** (`maven.compiler.release=24`; JDK 25 works for tooling) |
| Backend | **Spring Boot 4.1**, **Maven** multi-module modular monolith |
| Security | **Spring Security** + **JWT** (access token + hashed refresh tokens) |
| Persistence | **PostgreSQL 16**, **Flyway** migrations, Hibernate `ddl-auto: validate` |
| Cache / limits | **Redis** (optional; rate limiting / session support paths) |
| AI | **ai-platform** (`AIChatGateway` + versioned prompts); legacy `ai` module still present |
| Frontend (primary) | **Angular 20** + **Angular Material** (`frontend-ng/`) |
| API docs | **springdoc OpenAPI 3** (`/v3/api-docs`, Swagger UI) |
| Deploy | **Docker Compose**, Kubernetes manifests + Helm under `deploy/` |
| Interview prep | **interview-intelligence** module (`ii_*` tables, Flyway V10–V16); see [interview-intelligence.md](interview-intelligence.md) |

Tests use **H2** (`create-drop`) with Flyway disabled; production/local Postgres profiles run Flyway then validate.

Architecture guards: **ArchUnit** in `backend/app` (`ArchitectureTest`) — Gen-1 + Gen-2 packages, domain/application vs adapter/infrastructure, no foreign BC types in Gen-2 application/domain (ACL in infrastructure).

---

## System context (C4-L1)

```mermaid
flowchart LR
  User[Candidate / Org Admin]
  UI[Angular 20 SPA]
  API[Spring Boot Modular Monolith]
  PG[(PostgreSQL)]
  RD[(Redis)]
  XAI[xAI Grok / LLM providers]
  Stripe[Stripe Webhooks]
  Mail[SMTP optional]

  User --> UI
  UI -->|HTTPS /api/v1 JWT| API
  API --> PG
  API --> RD
  API -->|via ai-platform| XAI
  Stripe -->|HMAC signed| API
  API -.->|optional| Mail
```

---

## Container & modules (C4-L2)

```mermaid
flowchart TB
  subgraph app_module [app — composition root]
    Sec[Security / JWT filter]
    OA[OpenAPI config]
    Boot[Spring Boot main]
    Arch[ArchUnit tests]
  end

  subgraph gen1 [Gen-1 bounded contexts]
    ID[identity]
    PR[profile]
    JB[jobs]
    MT[matching]
    AP[applications legacy]
    AI[ai]
    NT[notifications]
    BL[billing]
  end

  subgraph agents [Agent platform]
    AR[agent-runtime]
    AO[agent-orchestrator]
    AT[agent-tools]
  end

  subgraph gen2 [Gen-2 intelligence / ops BCs]
    PI[profile-intelligence]
    DP[document-platform]
    RP[resume-parser]
    AIP[ai-platform]
    CI[candidate-intelligence]
    JI[job-intelligence]
    RO[resume-optimizer]
    AM[application-management]
  end

  CM[common — ports, DDD, tenancy]

  Boot --> Sec
  Boot --> gen1
  Boot --> agents
  Boot --> gen2
  gen1 --> CM
  gen2 --> CM
  agents --> CM
  CI --> PI
  CI --> AIP
  JI --> PI
  JI --> AIP
  RO --> PI
  RO --> JI
  RO --> AIP
  AM --> PI
  AM --> JI
  AM --> RO
```

### Bounded contexts (Maven modules)

#### Platform & Gen-1

| Module | Responsibility | Notes |
|--------|----------------|-------|
| `common` | Tenancy, security principal, DDD primitives, **shared ports** | Kernel; no feature deps |
| `identity` | Tenants, users, JWT auth, org members, roles | |
| `profile` | Legacy candidate profile | Coexists with profile-intelligence |
| `jobs` | Legacy job postings / ingestion | Coexists with job-intelligence |
| `matching` | Deterministic job↔profile scoring via `common.port` | |
| `applications` | **Legacy** application tracker + domain events | REST: **`/api/v1/legacy/applications`** |
| `agent-runtime` / `agent-orchestrator` / `agent-tools` | Provider-agnostic agents | |
| `ai` | Legacy LLM document generation | Prefer ai-platform for new AI |
| `notifications` | In-app notifications | |
| `billing` | Plans, Stripe | |
| `app` | Composition root | |

#### Gen-2 (Phases 5–12)

| Module | Responsibility | Flyway | Primary REST |
|--------|----------------|--------|--------------|
| `profile-intelligence` | Canonical candidate profile | V2 | `/api/v1/profile` |
| `document-platform` | Document storage, virus scan, download tokens | V3 | `/api/v1/documents` |
| `resume-parser` | Resume parse pipeline | V4 | `/api/v1/resume-parser` |
| `ai-platform` | Multi-provider chat + versioned prompts | — | (library) |
| `candidate-intelligence` | Career analysis | V5 | `/api/v1/candidate-intelligence` |
| `job-intelligence` | Job normalize + match | V6 | `/api/v1/job-intelligence` |
| `resume-optimizer` | Resume optimization snapshots | V7 | `/api/v1/resume-optimizer` |
| `application-management` | **Canonical** application engine | V8 | **`/api/v1/applications`** |
| `interview-intelligence` | Interview prep / mock / learning | V10–V17 | `/api/v1/interview-intelligence` |
| `company-intelligence` | Company profiles, AI insights, watchlist | V18 | `/api/v1/company-intelligence` |
| `recruiter-intelligence` | Recruiter CRM, timeline, follow-ups | V19 | `/api/v1/recruiter-intelligence` |
| `analytics-dashboard` | Cross-BC analytics + snapshots | V20 | `/api/v1/analytics-dashboard` |
| `ai-career-coach` | Career coach workspaces, goals, roadmaps, progress coaching | V21 | `/api/v1/ai-career-coach` |
| `cover-letter-intelligence` | Cover letter workspaces, AI generate/optimize/review, ATS, approval, export metadata | V22–V25 | `/api/v1/cover-letter-intelligence` |

---

## Applications REST migration

| Path | Owner | Status |
|------|-------|--------|
| `/api/v1/applications/**` | **application-management** | Canonical (Phase 12) |
| `/api/v1/legacy/applications/**` | **applications** (Gen-1) | Backward compatible; migrate clients |

Domain events from legacy applications still feed notifications. New clients should use application-management (profile + job + optimizer links, dashboard, status workflow).

---

## Cross-context integration (anti-corruption)

Gen-2 consumers **must not** put foreign DTOs/entities on application ports.

| Pattern | Location |
|---------|----------|
| Local snapshot / command models | `application.port.*Snapshot` |
| Ports return only local types | e.g. `ProfileQueryPort` → `ProfileSnapshot` |
| ACL adapters map foreign models | `infrastructure/profile`, `infrastructure/job`, `infrastructure/ai` |
| Gen-1 cross-context | Prefer `common.port.ProfileQueryPort` / `JobQueryPort` snapshots |

Maven modules may still depend on peer jars **so infrastructure adapters can call public services**; application and domain layers must not import foreign packages (enforced by ArchUnit).

---

## Hexagonal package conventions

### Gen-1 rich domains (`applications`, `matching`)

```
domain/model · domain/port/in · domain/port/out
application/
adapter/in/web · adapter/out/persistence
```

### Gen-2 dialect

```
application/  (service, port, dto, mapper, pipeline)
domain/model/
infrastructure/  (web, persistence, profile|job|ai adapters)
config/
```

---

## Shared ports (`common.port`)

| Port | Purpose |
|------|---------|
| `ProfileQueryPort` | Profile snapshot for matching / applications / AI |
| `JobQueryPort` | Job snapshot(s); batch `findByIds` |
| `NotificationPort` | In-app notifications |
| `SkillExtractionPort` / `MatchExplanationPort` | AI without feature→`ai` coupling |
| `MemberLimitPort` / `MemberCountPort` / `TenantPlanPort` | Billing/org quotas |

---

## Dependency direction (summary)

```
app → { all feature modules }
feature → common
candidate-intelligence → profile-intelligence, ai-platform
job-intelligence → profile-intelligence, ai-platform
resume-optimizer → profile-intelligence, job-intelligence, ai-platform
application-management → profile-intelligence, job-intelligence, resume-optimizer
```

No cycles. Within a module: `infrastructure` → `application` → `domain` (and ports).

---

## DDD building blocks (`common.ddd`)

| Type | Role |
|------|------|
| `AggregateRoot` | Tenant-scoped aggregate base; domain events |
| `DomainEvent` / `DomainEventPublisher` | Facts + AFTER_COMMIT publication |
| `DomainException` | Invariant violation → problem details |

Legacy applications still use aggregate events for notification side-effects.

---

## Key ADRs

| ADR | Topic |
|-----|-------|
| [001](adr/001-modular-hexagonal-monolith.md) | Modular hexagonal monolith |
| [002](adr/002-error-and-security-response-shape.md) | Error/security response shape |
| [003](adr/003-secrets-and-redis-rate-limit.md) | Secrets & rate limit |
| [004](adr/004-profile-intelligence-bounded-context.md) | Profile intelligence |
| [005](adr/005-document-platform-bounded-context.md) | Document platform |
| [006](adr/006-resume-parser-bounded-context.md) | Resume parser |
| [007](adr/007-ai-platform-bounded-context.md) | AI platform |
| [008](adr/008-candidate-intelligence-bounded-context.md) | Candidate intelligence |
| [009](adr/009-job-intelligence-bounded-context.md) | Job intelligence |
| [010](adr/010-resume-optimizer-bounded-context.md) | Resume optimizer |
| [011](adr/011-application-management-bounded-context.md) | Application management |

See also [architecture-audit-report.md](architecture-audit-report.md) for historical hardening scores (pre Gen-2 growth).

---

## Residual architecture debt (accepted / deferred)

- Dual Gen-1/Gen-2 stacks (profile, jobs, applications, AI) until consolidation  
- JPA annotations in domain packages (intentional pragmatism)  
- Some Spring Web types (e.g. `MultipartFile`) in application services  
- Legacy applications path retained under `/api/v1/legacy/applications` until clients migrate  
