---
name: review-checklist
description: Review checklist for PanPal backend code, API, auth, persistence, and AI cooking-helper behavior.
stack: kotlin, spring-boot
loaded_when: Preparing a PR, reviewing code, or checking completed work.
---

# Review Checklist

Walk every changed file. Confirm the relevant items:

## Code

- Public controller/service functions have explicit types.
- No unconstrained `Any` as a missing type.
- No unrelated refactors.
- Contract DTOs are not duplicated in the service module.

## Layers

- Controllers stay thin.
- Services own transactions and business rules.
- Mapping lives in `mapping/`.
- Flyway and entity stay in sync (`ddl-auto: validate`).

## API And Security

- Protected endpoints require JWT.
- User-owned media cannot be accessed cross-user (prefer 404).
- Upload inputs are validated for type and size.
- Errors are `{ "message": "..." }` — no secrets, tokens, or stack traces.
- List endpoints use `Pageable`.

## Persistence And Integrations

- New schema has a Flyway file; applied migrations were not edited.
- Storage and Gemini go through existing wrappers.
- No `@Transactional` spanning S3 or Gemini calls.
- Tests fake storage and disable or mock Gemini.

## AI Cooking Helper

- AI output is framed as assistive.
- Food safety, allergy, nutrition, and medical-adjacent claims are not overstated.

## Tests

- New or changed REST endpoints have or update a `*ControllerTest` on `BaseTest`.
- Tests extend `BaseTest` / `BaseTestClient` and authenticate with `loginAs()` only. Do not mint JWTs or set `SecurityContextHolder` in a test.
- Reusable helpers (`saveTestMedia`, `createTestFile`, HTTP clients) live on `BaseTest` / `BaseTestClient`. Do not duplicate them in a test class.
- Tests fake storage (`TestStorageConfig`) and disable or mock Gemini (`gemini.enabled: false` or `TestAiConfig` / MockWebServer).
