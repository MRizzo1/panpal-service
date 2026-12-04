# Codex Rules for PanPal Service

These rules adapt the deliberate workflow from `ovargas/virtual-team` to this backend. Use the structure, quality gates, and role separation, but keep the content specific to PanPal's Kotlin/Spring API.

## Product Context

PanPal is an AI-powered cooking helper. This service authenticates users, stores cooking media, runs assistive AI analysis, and exposes a REST API for the website.

When implementing features, prefer behavior that supports:

- Uploading and reviewing food or cooking media.
- AI-assisted analysis that is framed as suggestions, not medical or food-safety authority.
- Ownership: a user can only read or mutate their own media.
- Clear processing states (`PENDING`, success, failure) for async analysis.

## Current Stack

- Language: Kotlin 17.
- Framework: Spring Boot 4, Gradle multi-module (`panpal-contract-ng`, `panpal-service-ng`).
- API: REST + springdoc. Auth: Auth0 JWT resource server.
- Data: PostgreSQL, Flyway, JPA `ddl-auto: validate`.
- Storage: Backblaze B2 via `StorageService`.
- AI: Gemini via `CookingAnalysisService`, orchestrated through Kafka (`AnalysisRequestConsumer`, topic `media.analysis.requested`).

Use existing local patterns before introducing new abstractions. Do not invent GraphQL or gRPC. Kafka is approved for the analysis pipeline only (hub decision 0001).

## Workflow

Use this pipeline for meaningful product or code changes:

1. **Spec:** Capture the user need, acceptance criteria, and non-goals. Put longer specs in `docs/features/`.
2. **Contracts/Shape:** Identify DTOs in `panpal-contract-ng`, status codes, and validation before implementation.
3. **Plan:** Find existing controller/service/test patterns, define file-level changes, and call out TBD decisions.
4. **Implement:** Make focused code changes. New REST endpoints get `*ControllerTest` coverage.
5. **Review:** Check the diff for regressions, security, Flyway/entity sync, and contract/service alignment.
6. **Validate:** Run the narrowest Gradle compile/test that covers the change.

For small edits, compress these steps mentally, but still verify the outcome before finishing.

## Agent Roles

Roles are defined in `AGENTS.md`. Treat them as personas and responsibility sets inside the virtual team, not as skills, commands, or executable tools.

Claude-specific agents, commands, and skills live under `.claude/`.

## Project Structure

- `panpal-contract-ng`: API DTOs and enums (`dto.*`).
- `panpal-service-ng`: controllers, services, repositories, entities, mappings, config.
- Tests: `panpal-service-ng/src/test/kotlin/com/panpal/service/` extending `BaseTest`. Authenticate with `loginAs()`. Shared helpers live on `BaseTest` / `BaseTestClient`.

Project guidance lives outside application modules:

- `stack.md`: source of truth for current technical choices.
- `AGENTS.md`: virtual team roles and top-level project instructions.
- `.agents/rules`: Codex-specific rules.
- `.claude`: Claude-specific agents, commands, and skills.
- `docs/features`, `docs/plans`, `docs/decisions`, `docs/knowledge`, `docs/research`, `docs/qa`.

## Engineering Rules

- Preserve existing user changes. Do not revert unrelated edits.
- Prefer small, focused changes over broad refactors.
- Put shared API types in `panpal-contract-ng`. Do not duplicate DTOs in the service module.
- Controllers stay thin. Business rules and transactions live in services.
- External I/O goes through `StorageService` and `CookingAnalysisService`, not raw SDK calls from controllers.
- Do not hold a database transaction across S3 or Gemini calls.
- Errors return `{ "message": "..." }` via `GlobalExceptionHandler`. Do not leak stack traces or secrets.
- Do not add new dependencies unless they solve a concrete problem better than local code.
- Ignore orphan root `src/*.ts`. Do not "fix" the main-source package path unless asked.

## AI Cooking Helper Rules

- Treat AI analysis as assistive, not authoritative.
- Avoid implying food safety, allergy, nutrition, or medical certainty.
- Persist processing status so clients can poll or refresh (`PENDING` until analysis completes).

## Verification

Before finishing code changes, run the narrowest relevant checks:

- `./gradlew :panpal-contract-ng:compileKotlin` when DTOs change.
- `./gradlew :panpal-service-ng:test --tests <affected>` when endpoints or services change. New endpoint tests extend `BaseTest` and use `loginAs()`.
- Postgres must be up on `localhost:6432` for integration tests.

If a check cannot run because the database or env is missing, report that clearly.

## Session Handoff

When work is incomplete or context matters for the next session, update or create a short note in `docs/knowledge/` with:

- What changed.
- What is still pending.
- Commands/checks already run.
- Any blockers, environment requirements, or decisions needed.
