# Analytics Dashboard

**Module:** `backend/analytics-dashboard`  
**Package:** `com.aijobhunter.analyticsdashboard`  
**Phase:** 16.3  
**Flyway:** V20 (`ad_*`)

Cross-bounded-context analytics read model. Aggregates **only** through ACL ports — never foreign repositories from application/domain layers.

---

## Integrations (ACL)

| Port | Upstream |
|------|----------|
| `ProfileQueryPort` | profile-intelligence (`CandidateProfileRepositoryPort`) |
| `JobAnalyticsPort` | job-intelligence (`JobRepositoryPort`) |
| `ApplicationAnalyticsPort` | application-management (dashboard + owner list) |
| `InterviewAnalyticsPort` | interview-intelligence (prep, practice, mock, learning) |
| `CompanyAnalyticsPort` | company-intelligence |
| `RecruiterAnalyticsPort` | recruiter-intelligence |

Resume optimization history is derived from Application Management applications that carry `resumeOptimizationId` (no direct resume-optimizer dependency).

AI usage statistics count AI-produced fields / evaluations across company, recruiter, and interview BCs.

---

## REST (`/api/v1/analytics-dashboard`)

See [openapi-analytics-dashboard.yaml](openapi-analytics-dashboard.yaml).

Auth: JWT + `HAS_ORG_MEMBER`. Snapshot history is owner-scoped.
