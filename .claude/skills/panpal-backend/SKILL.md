---
name: panpal-backend
description: Skill awareness index for PanPal service. Load at session start to know which focused skills apply.
---

# PanPal Backend — Skill Index

Project skills for the PanPal API. Each one is the rules for its domain. Load a skill only when the work touches that domain.

Source of truth: `stack.md` for product and stack decisions. If a convention here conflicts with `stack.md`, `stack.md` wins — update the relevant skill.

## Project Identity

- **Product:** PanPal — AI-powered cooking helper.
- **This repo:** Kotlin / Spring Boot REST API.
- **User flow:** authenticate → upload cooking media → async AI analysis → list/filter/get/delete own media.
- **Tone:** practical and trustworthy. AI output is assistive, not authoritative.

## Key Endpoints

| Path                    | Purpose                                      |
| ----------------------- | -------------------------------------------- |
| `GET /health`           | DB health                                    |
| `GET/PUT /auth/me`      | Current user (JIT create from JWT)           |
| `POST /media/upload`    | Upload + queue AI                            |
| `GET /media`            | Paginated list with filters                  |
| `GET /media/{id}`       | Detail                                       |
| `POST /media/{id}/analyze` | Re-run AI                                 |
| `DELETE /media/{id}`    | Soft delete + storage delete                 |

## Module Structure

```
panpal-contract-ng/src/main/kotlin/dto/   — request/, response/, enums
panpal-service-ng/src/main/kotlin/        — package com.panpal.service.*
  rest/          — controllers
  service/       — business logic (ai/, storage/)
  repository/    — Spring Data JPA
  domain/        — JPA entities
  mapping/       — entity → DTO extensions
  client/        — optional outbound HTTP clients
  config/ exception/ security/ utils/
panpal-service-ng/src/main/resources/db/migration/
panpal-service-ng/src/test/kotlin/com/panpal/service/
```

## Context-to-Skill Mapping

| Context                                      | Skill to load        | Trigger                                      |
| -------------------------------------------- | -------------------- | -------------------------------------------- |
| Creating features or placing files           | `project-structure`  | New packages, modules, test paths            |
| Any Kotlin change                            | `code-style`         | Always active                                |
| Creating or renaming types/files             | `naming-conventions` | File, class, Flyway, or test naming          |
| Controllers, validation, status codes        | `api-design`         | `rest/`, DTOs, OpenAPI                       |
| Business rules, async AI, storage wrappers   | `service-layer`      | `service/`, `@Transactional`, Kafka          |
| Entities, Flyway, repositories               | `data-layer`         | `domain/`, `repository/`, `db/migration/`    |
| Preparing a PR or reviewing code             | `review-checklist`   | Before opening a PR or reviewing             |
| Writing tests                                | `test-automation`    | New/changed REST endpoints or asked tests. `loginAs()`, helpers on `BaseTest`. |
| Branches, commits, PRs                       | `git-practices`      | Git operations                               |

## Integration Points

- **Auth0:** JWT resource server + `AudienceValidator`. Tests use `TestSecurityConfig` + `loginAs()` via `BaseTest` / `BaseTestClient`. Do not mint JWTs in individual tests.
- **Flyway:** `classpath:db/migration`. JPA `ddl-auto: validate`.
- **Storage:** `StorageService` (prod `S3StorageConfig`, tests `TestStorageConfig`).
- **AI:** `CookingAnalysisService`, called by the Kafka consumer `AnalysisRequestConsumer` (`service/kafka/`).
- **Kafka:** topic `media.analysis.requested`, with DLT `.DLT`. Tests use `@EmbeddedKafka` on `BaseTest` with listeners off.
- **AI tests:** tests disable Gemini (`gemini.enabled: false`) or use `TestAiConfig` / MockWebServer. Shared test helpers live on `BaseTest`.

## PanPal-Specific Concerns

- **AI output must be assistive, not authoritative.** Include food-safety caveats; do not claim medical certainty.
- **Upload validation** — check file size and type before storage.
- **Auth ownership** — a user can only read or mutate their own media. Prefer 404 over 403.
- **TBD in `stack.md`** — CI, deploy, Testcontainers, global OpenAPI `bearerAuth` scheme. Check before planning work that depends on them.

## Skill Inventory

```
.claude/skills/
  panpal-backend/      — this index (skill awareness)
  project-structure/   — folder structure, module layout, file placement
  naming-conventions/  — file/class/Flyway/test naming
  code-style/          — Kotlin/Spring conventions
  api-design/          — REST, validation, errors, OpenAPI
  service-layer/       — transactions, wrappers, async AI
  data-layer/          — Flyway, JPA, repositories
  review-checklist/    — PR checklist
  test-automation/     — BaseTest, loginAs, shared helpers, controller tests
  git-practices/       — branch, commit, PR conventions
```

## Loading Rules

- **Always active:** `code-style`.
- **Load by context:** the mapping table above.
- **PR gate:** always load `review-checklist` before finalizing a PR.
- **This index doesn't replace the skills.** Conventions live in each focused skill.
