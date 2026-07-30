# Application Management Engine

**Module:** `backend/application-management`  
**Package:** `com.aijobhunter.applicationmanagement`  
**Phase:** 12  

Production-grade application tracking linked to Profile Intelligence, Job Intelligence, and Resume Optimizer versions.

- Does **not** modify previous modules  
- Soft-delete via `deleted_at` on aggregate  
- Status workflow with versioning, timeline, activity, audit, analytics  

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web                 ← ApplicationManagementController
application/
  service                          ← ApplicationManagementApplicationService
  workflow                         ← ApplicationStatusWorkflow
  dto / mapper
  port                             ← ProfileQueryPort, JobQueryPort,
                                     ResumeOptimizationQueryPort, ApplicationRepositoryPort
domain/model                       ← JobApplicationAggregate, status, notes, interviews,
                                     follow-ups, timeline, activity, audit, analytics
infrastructure/
  profile / job / optimizer / persistence
config
resources/db/migration             ← Flyway V8 (am_*)
```

---

## Capabilities (20)

| # | Capability | How |
|---|------------|-----|
| 1 | Application aggregate | `JobApplicationAggregate` (`am_applications`) |
| 2 | Link profile | `profile_id` + Profile Intelligence validation |
| 3 | Link job | `job_id` + Job Intelligence lookup |
| 4 | Link resume optimization version | optional `resume_optimization_id` validated against Resume Optimizer |
| 5 | Future cover letter reference | nullable `cover_letter_ref` |
| 6 | Application status workflow | `ApplicationStatus` + transition rules |
| 7 | Interview tracking | `interviews_json` + `interview_count` / `next_interview_at` |
| 8 | Recruiter tracking | name/email/phone/company fields |
| 9 | Follow-up reminders | `follow_ups_json` + `next_follow_up_at` |
| 10 | Notes | `notes_json` note list |
| 11 | Offer tracking | amount/currency/deadline/notes + OFFER/ACCEPTED |
| 12 | Rejection tracking | `rejection_reason` / `rejected_at` |
| 13 | Withdrawal | `withdrawal_reason` / `withdrawn_at` |
| 14 | Timeline | `am_timeline` status/create events |
| 15 | Activity history | `am_activity` |
| 16 | Metrics | per-app metrics map + dashboard conversion metrics |
| 17 | Analytics events | `am_analytics_events` |
| 18 | Audit | `am_audit` |
| 19 | Versioning | `status_version` + JPA `@Version` `row_version` |
| 20 | Soft delete | `deleted_at` on aggregate (AuditableEntity) |

---

## REST

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/applications` | Create application |
| GET | `/api/v1/applications/{id}` | Get detail |
| PUT | `/api/v1/applications/{id}/status` | Transition status |
| GET | `/api/v1/applications/profile/{profileId}` | List by profile |
| GET | `/api/v1/applications/dashboard` | Dashboard metrics |

> **Canonical path:** this module owns `/api/v1/applications`.  
> **Legacy:** Gen-1 `applications` is under `/api/v1/legacy/applications` (backward compatible).

---

## Sequence: create application

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant P as Profile Intelligence
  participant J as Job Intelligence
  participant O as Resume Optimizer
  participant R as Repository

  C->>API: POST /applications
  API->>S: create
  S->>P: getProfile
  S->>J: findJob
  opt resumeOptimizationId
    S->>O: get optimization
  end
  S->>R: save aggregate + timeline + activity + audit + analytics
  S-->>C: 201 ApplicationResponse
```

---

## Sequence: status transition

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant W as StatusWorkflow
  participant R as Repository

  C->>API: PUT /applications/{id}/status
  API->>S: updateStatus
  S->>R: load authorized
  S->>W: canTransition
  alt invalid
    S-->>C: 400
  else valid
    S->>S: transition + notes/interview/offer/follow-up
    S->>R: save + timeline + activity + audit + analytics
    S-->>C: 200 ApplicationResponse
  end
```

---

## Status workflow

```
DRAFT → SAVED | PREPARING | APPLIED | WITHDRAWN
SAVED → PREPARING | APPLIED | WITHDRAWN | REJECTED
PREPARING → APPLIED | SAVED | WITHDRAWN | REJECTED
APPLIED → SCREENING | INTERVIEW | OFFER | REJECTED | WITHDRAWN
SCREENING → INTERVIEW | OFFER | REJECTED | WITHDRAWN
INTERVIEW → OFFER | REJECTED | WITHDRAWN | SCREENING
OFFER → ACCEPTED | REJECTED | WITHDRAWN | INTERVIEW
ACCEPTED | REJECTED | WITHDRAWN → (terminal)
```

---

## Data model

- `am_applications` — aggregate + recruiter/offer/rejection/withdrawal + embedded JSON collections  
- `am_timeline` — ordered status/create events  
- `am_activity` — activity history  
- `am_audit` — security/compliance audit  
- `am_analytics_events` — product analytics stream  

---

## Non-goals

- Mutating profile, job, or optimizer source modules  
- Full cover letter generation (only reference field)  
- Immediate decommission of legacy `applications` module  
