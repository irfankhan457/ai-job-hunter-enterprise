# Profile Intelligence — Candidate Intelligence Engine

**Module:** `backend/profile-intelligence`  
**Package:** `com.aijobhunter.profileintelligence`  
**Phase:** 5  

Owns the **canonical candidate profile** for AI Job Hunter Enterprise.  
No resume parsing, no LLM, no job search, no ATS.

Distinct from the legacy `profile` module (`/api/v1/profiles/*`) which remains for existing flows.

---

## Architecture (Clean / Hexagonal)

```
infrastructure/web          ← REST adapter (ProfileIntelligenceController)
application/
  service                   ← use cases
  dto / mapper              ← API contracts + mapping
  port                      ← CandidateProfileRepositoryPort
domain/model                ← CandidateProfile aggregate + value entities
infrastructure/persistence  ← Spring Data JPA adapter
config                      ← component / entity / repository scan
resources/db/migration      ← Flyway V2 (pi_* tables)
```

Dependency rule: **web → application → domain**; persistence implements ports.

---

## Aggregate: CandidateProfile

| Capability | Model | Table |
|------------|-------|-------|
| Profile root | `CandidateProfile` | `pi_profiles` |
| Skills | `ProfileSkill` | `pi_skills` |
| Experience | `WorkExperience` | `pi_experiences` |
| Education | `Education` | `pi_educations` |
| Certifications | `Certification` | `pi_certifications` |
| Projects | `Project` | `pi_projects` |
| Languages | `LanguageSkill` | `pi_languages` |
| Social links | `SocialLink` | `pi_social_links` |
| Resume metadata | `ResumeMetadata` | `pi_resume_metadata` |
| Version history | `ProfileVersionRecord` | `pi_profile_versions` |

### Versioning & locking

- **`row_version`** — JPA `@Version` optimistic lock  
- **`profile_version`** — business version (increments on each update)  
- On update, a JSON snapshot of the prior state is stored in `pi_profile_versions`  
- Clients may pass `expectedRowVersion` on PUT for explicit conflict detection  

### Audit

`created_at`, `updated_at`, `deleted_at` via `TenantScopedEntity` / `AuditableEntity`. Soft delete on DELETE.

---

## REST API

Base path: **`/api/v1/profile`**

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/profile` | Create profile (one per tenant+user) |
| GET | `/api/v1/profile/{id}` | Full profile |
| PUT | `/api/v1/profile/{id}` | Replace/update aggregate |
| DELETE | `/api/v1/profile/{id}` | Soft delete |
| GET | `/api/v1/profile/{id}/summary` | Lightweight summary |

OpenAPI: springdoc tags **Profile Intelligence**; static contract in `docs/openapi-profile-intelligence.yaml`.

Authorization: `HAS_ORG_MEMBER`. Candidates may only access their own profile; elevated roles (owner/admin/recruiter) may access any profile in the tenant.

---

## Sequence: create profile

```mermaid
sequenceDiagram
  participant C as Client
  participant API as ProfileIntelligenceController
  participant S as CandidateProfileApplicationService
  participant R as CandidateProfileRepositoryPort
  participant DB as PostgreSQL

  C->>API: POST /api/v1/profile
  API->>S: create(principal, request)
  S->>R: existsByUserAndTenant
  R->>DB: SELECT
  alt exists
    S-->>API: 409 Conflict
  else new
    S->>S: new CandidateProfile + mapper.applyCreate
    S->>R: save
    R->>DB: INSERT pi_profiles + children
    S-->>API: ProfileResponse
    API-->>C: 201 Created
  end
```

---

## Sequence: update with versioning

```mermaid
sequenceDiagram
  participant C as Client
  participant API as Controller
  participant S as ApplicationService
  participant R as Repository
  participant DB as PostgreSQL

  C->>API: PUT /api/v1/profile/{id} (+ expectedRowVersion)
  API->>S: update
  S->>R: findByIdAndTenant
  R->>DB: SELECT
  alt rowVersion mismatch
    S-->>C: 409 Conflict
  else ok
    S->>S: recordVersionSnapshot (prior JSON)
    S->>S: applyUpdate + profile_version++
    S->>R: save
    R->>DB: UPDATE (optimistic lock) + INSERT version row
    alt concurrent write
      DB-->>S: OptimisticLockException
      S-->>C: 409 Conflict
    else success
      S-->>C: 200 ProfileResponse
    end
  end
```

---

## Database

Flyway: `V2__profile_intelligence_schema.sql` (module resources; applied with app V1 when deployed).

Indexes on tenant, user, open_to_work, and child `profile_id` FKs.  
Unique: `(tenant_id, user_id)` on profiles; `(profile_id, version_number)` on versions.

---

## Non-goals

- Resume text parsing / skill extraction AI  
- Job matching, ATS, applications  
- Coupling to `agent-runtime` / orchestrator / tools  

---

## Tests

```bash
mvn -pl profile-intelligence -am test
```

- Unit: domain, mapper, application service  
- Integration: Testcontainers PostgreSQL + MockMvc CRUD  
- Flyway: V2 against PostgreSQL when Docker available  

---

## ADR

See [ADR 004: Profile Intelligence bounded context](./adr/004-profile-intelligence-bounded-context.md).
