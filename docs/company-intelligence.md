# Company Intelligence

**Module:** `backend/company-intelligence`  
**Package:** `com.aijobhunter.companyintelligence`  
**Phase:** 16.1  
**Flyway:** V18 (`co_*`)

Tenant-scoped company research profiles for job seekers: structured company data, notes, watchlist, links to Job Intelligence jobs and Application Management applications, and AI-generated summary / risk / hiring insights **via ai-platform only**.

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web                 ← CompanyIntelligenceController
application/
  service                          ← CompanyIntelligenceApplicationService
  dto / mapper
  port                             ← CompanyRepositoryPort, CompanyIntelligenceAIPort,
                                     ProfileQueryPort, JobQueryPort, ApplicationQueryPort
domain/model                       ← CompanyProfile, notes, watchlist, links, AI audit
infrastructure/
  persistence / profile / job / application / ai
config
resources/db/migration             ← Flyway V18
```

### ACL integrations

| Port | Adapter | Upstream |
|------|---------|----------|
| `ProfileQueryPort` | `ProfileIntelligenceQueryAdapter` | profile-intelligence |
| `JobQueryPort` | `JobIntelligenceQueryAdapter` | job-intelligence `JobRepositoryPort` |
| `ApplicationQueryPort` | `ApplicationManagementQueryAdapter` | application-management service |
| `CompanyIntelligenceAIPort` | `AiPlatformCompanyIntelligenceAdapter` | ai-platform chat gateway |

Application/domain layers never import foreign BC types.

---

## Capabilities

| Capability | Storage / API |
|------------|---------------|
| Company Profile | `co_companies` CRUD |
| Industry / Size / HQ | columns + enums |
| Office Locations | JSON list |
| Technology Stack | JSON list |
| Hiring Trends / Status | JSON + `HiringStatus` |
| Salary Range / Benefits | min/max/currency + JSON |
| Work Model / Visa | enums + boolean |
| Interview Difficulty / Process | enum + JSON steps |
| Company Culture | notes + themes JSON |
| AI Summary / Risk / Hiring Insights | AI via ai-platform; stored on company |
| Watchlist | `co_watchlist` |
| Company Notes | `co_company_notes` |
| Job / Application links | `co_job_links`, `co_application_links` (UUID refs only) |

---

## REST (`/api/v1/company-intelligence`)

See [openapi-company-intelligence.yaml](openapi-company-intelligence.yaml).

| Method | Path | Description |
|--------|------|-------------|
| POST | `/companies` | Create |
| GET | `/companies?q=` | List/search mine |
| GET/PUT/DELETE | `/companies/{id}` | Get / update / soft-delete |
| POST/GET | `/companies/{id}/insights` | Generate / read AI insights |
| POST/GET/DELETE | `/companies/{id}/notes[/{noteId}]` | Notes |
| POST/DELETE/GET | `/watchlist[/{companyId}]` | Watchlist |
| POST/DELETE/GET | `/companies/{id}/jobs[/{jobId}]` | Job links |
| POST/DELETE/GET | `/companies/{id}/applications[/{applicationId}]` | Application links |

Auth: JWT + `HAS_ORG_MEMBER`. Owner-scoped writes.

---

## AI

- Prompt: `company.intelligence.insights` v1.0.0  
- Config: `app.company-intelligence.ai.provider` / `.failover` (default `stub`)  
- Never calls LLM providers directly  

---

## Tests

| Test | Role |
|------|------|
| `CompanyProfileTest` | Domain invariants |
| `CompanyIntelligenceApplicationServiceTest` | Use-cases with mocks |
| `CompanyIntelligenceH2IntegrationTest` | REST + JPA + stub AI |
| `CompanyIntelligenceFlywayTest` | Testcontainers Postgres (skip without Docker) |
