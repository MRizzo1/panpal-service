---
name: service-layer
description: Business logic standards for PanPal services. Load when writing or modifying services, orchestration, transactions, or external integrations.
---

# Service Layer Standards

The service layer sits between HTTP (`rest/`) and persistence (`repository/`).

## Belongs Here

- Business rules and orchestration
- Transaction boundaries
- Calls to `StorageService` and `CookingAnalysisService`
- Domain calculations (scores, flags, ownership checks)

## Does Not Belong Here

- HTTP types (`ResponseEntity`, status codes, servlet APIs) → `rest/`
- Raw SQL or schema changes → `data-layer`
- Direct S3 or Gemini SDK usage outside the existing wrappers

## Organization

- One service per domain concept: `UserService`, `MediaService`.
- Methods: verb + noun (`uploadMedia`, `reanalyzeMedia`).
- Services depend on repositories and wrappers, not on controllers.

## Transactions

- Services own `@Transactional` on mutating DB methods.
- Keep transactions short. **Do not** hold a transaction across S3 or Gemini calls.
- If upload must persist after storage succeeds, persist after the external call returns.

## Async AI

- Request path returns quickly with `PENDING`.
- Analysis is Kafka-driven (hub decision 0001). `MediaService` raises `AnalysisRequestedSpringEvent` inside a transaction. `AnalysisEventListener` publishes it to `media.analysis.requested` after commit, and `AnalysisRequestConsumer` runs Gemini.
- `AFTER_COMMIT` listeners do nothing when no transaction is active. Publish from inside a real transaction (`@Transactional` via the proxy, or `TransactionTemplate`), never through self-invocation.
- Consumers are idempotent: skip media that are missing, deleted or not `PENDING`.
- Retries and dead-letter handling live in the Kafka error handler (`KafkaConfig`). Don't write retry loops in services.
- Gemini failures must update status, not leave the row stuck without a terminal or retryable state the client can observe.

## Errors

- Throw specific domain errors (`EntityNotFoundException`, `BadRequestException`).
- Let `GlobalExceptionHandler` map them to HTTP.
- Distinguish validation (caller), business rule (domain), and system (infra) failures.

## AI Copy

- Analysis text is assistive. Do not phrase prompts or stored feedback as medical or food-safety authority.
