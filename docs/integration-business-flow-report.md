# Integration Report — Gen-2 Business Flow

**Date:** 2026-07-31  
**Role:** Senior Integration Engineer  
**Scope:** Validate end-to-end wiring (no new product features)

---

## Flow under test

```
Resume Upload
  → Document Platform
  → Resume Parser
  → Profile Intelligence
  → Candidate Intelligence
  → Job Intelligence
  → Resume Optimizer
  → Application Management
```

| Step | Module | REST |
|------|--------|------|
| 1 | document-platform | `POST /api/v1/documents` (multipart) |
| 2 | resume-parser | `POST /api/v1/resume-parser/parse/{documentId}?syncProfile=true` |
| 3 | profile-intelligence | `GET /api/v1/profile/{id}` (created/updated by parser sync) |
| 4 | candidate-intelligence | `POST /api/v1/candidate-intelligence/analyze/{profileId}` |
| 5 | job-intelligence | `POST /api/v1/job-intelligence/jobs` + `POST .../match/{profileId}` |
| 6 | resume-optimizer | `POST /api/v1/resume-optimizer/optimize/{profileId}/{jobId}` |
| 7 | application-management | `POST /api/v1/applications` (+ status, profile list, dashboard) |

---

## Integration tests

### New

| Test | Location | Coverage |
|------|----------|----------|
| `BusinessFlowIntegrationTest.fullBusinessFlow_happyPath` | `backend/app/src/test/java/.../flow/` | Full happy path steps 1–7 |
| `BusinessFlowIntegrationTest.missingAndInvalidIds` | same | 404 for missing IDs; 400 for invalid UUID path |

### Supporting config

- `application.yml` **test** profile: AI providers forced to **stub**; local document storage root.
- Module-level H2 ITs already cover slices (parser+docs+profile, optimizer, application-management, etc.).

---

## Failed scenarios (observed during validation)

| # | Scenario | Symptom | Root cause |
|---|----------|---------|------------|
| F1 | Assert upload response field | `No value at JSON path "$.originalFilename"` | Wrong field name; API returns `originalFileName` |
| F2 | Cascading ordered steps after F1 | `/parse/null`, `/analyze/null` → **500** | Static step state never set when step 1 aborted after partial asserts |
| F3 | Invalid UUID path `/documents/not-a-uuid` | **500** Internal Server Error | `MethodArgumentTypeMismatchException` fell through generic handler |
| F4 | Malformed JSON body (null UUID string) | **500** | `HttpMessageNotReadableException` unhandled as client error |

Happy path after fixes: **all steps green**.

---

## Fixed issues

| # | Fix | Files |
|---|-----|-------|
| 1 | Correct DTO assertion to `originalFileName` | `BusinessFlowIntegrationTest` |
| 2 | Single sequential happy-path test (no cross-method shared state) | `BusinessFlowIntegrationTest` |
| 3 | Map `MethodArgumentTypeMismatchException` → **400 Bad Request** | `GlobalExceptionHandler` |
| 4 | Map `HttpMessageNotReadableException` → **400 Bad Request** | `GlobalExceptionHandler` |
| 5 | Test profile defaults: `app.ai-platform.providers=stub`, stub failover for CI/JI/RO AI, local document storage | `application.yml` (test profile) |

---

## Results matrix (happy path)

| Step | Result |
|------|--------|
| Document upload | PASS |
| Document get | PASS |
| Parse + profile sync | PASS |
| Profile get (skills present) | PASS |
| Candidate analysis + get | PASS |
| Job create | PASS |
| Job match batch + list | PASS |
| Resume optimize + get | PASS |
| Profile unchanged after optimize | PASS |
| Application create (links profile, job, optimization) | PASS |
| Application status → APPLIED | PASS |
| Application list by profile | PASS |
| Application dashboard | PASS |
| Missing resource 404s | PASS |
| Invalid UUID path 400 | PASS |

---

## Build status

```
mvn -pl app -am test -Dtest=BusinessFlowIntegrationTest
→ BUILD SUCCESS (2 tests, 0 failures)

mvn test
→ BUILD SUCCESS (full reactor, ~6 min)
   app module: Tests run: 37, Failures: 0, Errors: 0, Skipped: 1
```

---

## Residual notes (not product features)

- Dual Gen-1/Gen-2 stacks remain (legacy profile/jobs/applications); E2E uses Gen-2 paths only.
- Flyway PG IT still skipped without Docker; H2 `create-drop` used for app integration tests.
- AI in this flow uses **stub** providers in the test profile (deterministic offline).

---

## Stop

Integration validation complete. No further work in this turn.
