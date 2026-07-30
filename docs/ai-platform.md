# AI Platform

**Module:** `backend/ai-platform`  
**Package:** `com.aijobhunter.aiplatform`  
**Phase:** 8  

Provider-neutral AI platform. **This is the only module allowed to call external LLM providers.**

No business prompts, resume logic, ATS, job matching, or interview features.

---

## Architecture (Clean / Hexagonal)

```
application/
  port            ← TokenCounter, CostCalculator, PromptRegistry/Renderer,
                     AIProviderRegistry/Factory/Health/Metrics
  service         ← AIChatGateway (retries/failover entry)
domain/
  AIRequest/Response/Usage/Error
  PromptVersion / PromptTemplate
  provider/*      ← AIProvider, Chat, Completion, Embedding, Streaming
infrastructure/
  adapter/*       ← OpenAI, Gemini, Claude, Ollama, Stub
  resilience/*    ← RetryingChatProvider, FailoverChatProvider
  http            ← HttpTransport
  registry/factory/health/metrics/prompt/token/cost
config            ← AIPlatformConfiguration (env-driven)
```

---

## Core contracts (20)

| # | Contract | Role |
|---|----------|------|
| 1 | `AIProvider` | Root provider identity + capabilities + config |
| 2 | `ChatProvider` | Chat completions |
| 3 | `EmbeddingProvider` | Vector embeddings |
| 4 | `CompletionProvider` | Text completion |
| 5 | `StreamingProvider` | Streaming chat chunks |
| 6 | `TokenCounter` | Deterministic token estimate |
| 7 | `CostCalculator` | Rough USD estimate |
| 8 | `PromptRegistry` | Versioned generic templates |
| 9 | `PromptVersion` | semver value object |
| 10 | `PromptRenderer` | `{{var}}` substitution |
| 11 | `AIRequest` | Normalized request model |
| 12 | `AIResponse` | Normalized response model |
| 13 | `AIUsage` | Token + cost usage |
| 14 | `AIError` | Typed provider errors (retryable flag) |
| 15 | `AIProviderFactory` | Create + failover chat chains |
| 16 | `AIProviderRegistry` | Register/discover providers |
| 17 | `AIProviderHealth` | Availability checks |
| 18 | `AIProviderMetrics` | Counters (requests, retries, failovers) |
| 19 | `AIProviderCapabilities` | chat/complete/embed/stream + models |
| 20 | `AIProviderConfiguration` | base URL, model, timeout, **API key env var name only** |

---

## Built-in adapters

| Provider | Id | Env secrets | Notes |
|----------|-----|-------------|-------|
| OpenAI | `openai` | `OPENAI_API_KEY` | Chat Completions + embeddings (`openai-embedding`) |
| Gemini | `gemini` | `GEMINI_API_KEY` | generateContent |
| Claude | `claude` | `ANTHROPIC_API_KEY` | Messages API |
| Ollama | `ollama` | optional `OLLAMA_API_KEY` | Local `/api/chat`, `OLLAMA_BASE_URL` |
| Stub | `stub` | none | Deterministic local adapter for tests/failover |

Optional base URL / model overrides via env (`OPENAI_BASE_URL`, `OPENAI_MODEL`, `GEMINI_*`, `ANTHROPIC_*`, `OLLAMA_*`).

**No API keys in source code.** Keys resolved only via `System.getenv` / `System.getProperty` of the configured env var name.

---

## Resilience

- **Retries:** `RetryingChatProvider` respects `maxRetries` + `AIError.retryable()`
- **Failover:** `FailoverChatProvider` / `AIProviderFactory.createChatWithFailover`
- **Streaming:** `StreamingProvider.stream(request, onChunk)` (HTTP SSE can replace default single-shot emit)
- **Metrics:** request success/failure, duration, tokens, retries, failovers

---

## Sequence: chat with failover

```mermaid
sequenceDiagram
  participant C as Caller
  participant G as AIChatGateway
  participant F as AIProviderFactory
  participant FO as FailoverChatProvider
  participant P1 as OpenAI Adapter
  participant P2 as Stub Adapter
  participant M as AIProviderMetrics

  C->>G: chatWithFailover(openai, [stub], request)
  G->>F: createChatWithFailover
  F->>FO: chain(retry(openai), retry(stub))
  G->>FO: chat(request)
  FO->>P1: chat
  P1-->>FO: AIError (no key / 5xx)
  FO->>M: recordFailover(openai→stub)
  FO->>P2: chat
  P2-->>FO: AIResponse
  G->>M: recordRequest(success)
  G-->>C: AIResponse
```

---

## Sequence: prompt versioning

```mermaid
sequenceDiagram
  participant C as Caller
  participant R as PromptRegistry
  participant PR as PromptRenderer
  participant G as AIChatGateway

  C->>R: register(name, v1.0.0, template)
  C->>R: findLatest(name)
  R-->>C: PromptTemplate
  C->>PR: render(template, vars)
  PR-->>C: rendered text
  C->>G: chat(request with rendered prompt)
```

---

## Configuration

```yaml
app:
  ai-platform:
    providers: [openai, gemini, claude, ollama, stub]
    default-provider: stub
    failover-order: [openai, gemini, claude, ollama, stub]
```

Secrets (environment only):

```bash
export OPENAI_API_KEY=...
export GEMINI_API_KEY=...
export ANTHROPIC_API_KEY=...
# optional
export OLLAMA_BASE_URL=http://127.0.0.1:11434
```

---

## Non-goals

- Business prompt packs (resume, matching, interview)
- Feature modules calling OpenAI SDKs directly
- Hard-coded secrets

---

## Tests

```bash
mvn -pl ai-platform -am test
```

- Unit: prompt render/registry, tokens, retry/failover, adapter JSON parsing via mock `HttpTransport`
- Integration: Spring wiring, stub chat, health, failover to stub without real keys

---

## ADR

See [ADR 007](./adr/007-ai-platform-bounded-context.md).
