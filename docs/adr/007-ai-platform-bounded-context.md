# ADR 007: AI Platform bounded context

## Status

Accepted

## Context

Multiple future features need LLM access. Scattering provider SDKs across modules creates inconsistent error handling, secret management, and makes failover/metrics impossible. Business modules already exist (`ai`) with feature prompts; we need a **provider-neutral kernel** that is the sole outbound gateway to external AI APIs.

## Decision

1. Introduce **`backend/ai-platform`** as a hexagonal module owning provider contracts and adapters only.  
2. **Do not modify** agent modules, document-platform, resume-parser, profile-intelligence, or the existing feature `ai` module in this phase.  
3. Support **OpenAI, Gemini, Claude, Ollama** as HTTP adapters + a **stub** for tests.  
4. Resolve credentials **only from environment variables** (config stores env var *names*, never secret values).  
5. Provide **registry, factory, health, metrics, token/cost estimation, prompt versioning**, **retry**, **failover**, and **streaming** contracts.  
6. Expose `AIChatGateway` as the preferred application entry for other modules.  
7. Contain **no business prompts** and no resume/job/ATS logic.

## Consequences

- **Positive:** Single place for provider changes; testable with stub/mock transport; clear security boundary for keys.  
- **Negative:** Existing `ai` feature module still uses Spring AI until a later migration ADR.  
- **Follow-up:** Bridge `common.port.AiProvider` to `AIChatGateway`; migrate feature prompts out of adapters.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Keep Spring AI only in `ai` module | Couples business features to one vendor stack |
| Multi-module per provider | Overkill; adapters share contracts |
| Secrets in application.yml | Explicitly forbidden |
