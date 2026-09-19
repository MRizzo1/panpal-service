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

- One service per domain concept: `UserService`, `MediaService`, `ChefService`.
- Methods: verb + noun (`uploadMedia`, `cookFeedback`).
- Services depend on repositories and wrappers, not on controllers.

## Transactions

- Services own `@Transactional` on mutating DB methods.
- Keep transactions short. **Do not** hold a transaction across S3 or Gemini calls.
- If upload must persist after storage succeeds, persist after the external call returns.

## Async AI

- Request path returns quickly with `PENDING`.
- `ChefService` orchestrates `@Async` analysis.
- Gemini failures must update status, not leave the row stuck without a terminal or retryable state the client can observe.

## Errors

- Throw specific domain errors (`EntityNotFoundException`, `BadRequestException`).
- Let `GlobalExceptionHandler` map them to HTTP.
- Distinguish validation (caller), business rule (domain), and system (infra) failures.

## AI Copy

- Analysis text is assistive. Do not phrase prompts or stored feedback as medical or food-safety authority.
