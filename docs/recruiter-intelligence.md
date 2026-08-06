# Recruiter Intelligence

**Module:** `backend/recruiter-intelligence`  
**Package:** `com.aijobhunter.recruiterintelligence`  
**Phase:** 16.2  
**Flyway:** V19 (`ri_*`)

Tenant-scoped recruiter CRM for candidates: contact profiles, company association, notes, communication timeline, follow-up scheduling, favorites, application links, AI summary/insights via **ai-platform only**, and lightweight analytics.

---

## Architecture

```
infrastructure/web                 ← RecruiterIntelligenceController
application/ service, dto, mapper, port
domain/model                       ← RecruiterContact, notes, communications, follow-ups, favorites
infrastructure/
  persistence / company / profile / application / ai
config
resources/db/migration             ← V19
```

### ACL integrations

| Port | Adapter | Upstream |
|------|---------|----------|
| `CompanyQueryPort` | `CompanyIntelligenceQueryAdapter` | company-intelligence |
| `ProfileQueryPort` | `ProfileIntelligenceQueryAdapter` | profile-intelligence |
| `ApplicationQueryPort` | `ApplicationManagementQueryAdapter` | application-management |
| `RecruiterIntelligenceAIPort` | `AiPlatformRecruiterIntelligenceAdapter` | ai-platform |

---

## REST (`/api/v1/recruiter-intelligence`)

See [openapi-recruiter-intelligence.yaml](openapi-recruiter-intelligence.yaml).

Auth: JWT + `HAS_ORG_MEMBER`. Owner-scoped writes. Email uniqueness per owner (normalized).

---

## AI

- Prompt: `recruiter.intelligence.insights` v1.0.0  
- Config: `app.recruiter-intelligence.ai.provider` / `.failover` (default `stub`)
