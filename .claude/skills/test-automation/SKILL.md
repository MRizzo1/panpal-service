---
name: test-automation
description: Testing standards for the PanPal service. Load when adding or reviewing tests, or when changing REST endpoints.
---

# Test Automation Standards (PanPal Service)

Rules for testing this backend. Follow existing JUnit 5 + Spring Boot patterns. Do not introduce a new framework.

## When Tests Are Required

| What changed                         | Required test                         |
| ------------------------------------ | ------------------------------------- |
| New or changed REST endpoint         | `*ControllerTest` on `BaseTest`       |
| Isolated AI / HTTP client logic      | Follow `CookingAnalysisServiceTest` + MockWebServer |
| Bug fix on existing behavior         | Test that reproduces the bug          |

### Usually no new automation

- Documentation, skills, harness files.
- Comment-only or formatting changes.
- Pure refactors with no behavior change (note in the PR).

## Layout

| Kind                | Location                                              |
| ------------------- | ----------------------------------------------------- |
| Controller / API    | `src/test/kotlin/com/panpal/service/rest/`            |
| Service             | `src/test/kotlin/com/panpal/service/service/`         |
| Shared helpers      | `BaseTest.kt`, `BaseTestClient.kt`                    |
| Fakes               | `config/TestSecurityConfig.kt`, `TestStorageConfig.kt` |

## Patterns

- Extend `BaseTest` or `BaseTestClient`. `@ActiveProfiles("test")`.
- Auth: `loginAs()` / `TestAuthContext`. Do not mint real Auth0 tokens.
- Storage: `TestStorageConfig` fake. Do not call B2 from tests.
- Gemini: `gemini.enabled: false` in test profile, or MockWebServer for unit-style AI tests.
- Use `@Nested` + `@DisplayName` per endpoint. Backtick method names.
- Set up rows with `saveTestUser` / `saveTestMedia`. Clean up between tests.

## Command

```bash
# Postgres must be up (docker compose up db) on localhost:6432
./gradlew :panpal-service-ng:test
./gradlew :panpal-service-ng:test --tests com.panpal.service.rest.MediaControllerTest
```

Do not add Testcontainers unless that TBD in `stack.md` is decided.

## Coverage Expectations

For each new/changed endpoint, cover at least:

1. **Happy path** — authenticated, correct status and body.
2. **Auth** — missing token → 401.
3. **One error or ownership path** — 400 or 404.

## PR Quality Gate

- [ ] New/changed REST endpoints have nested controller tests.
- [ ] Tests use fakes, not live storage or Gemini.
- [ ] Targeted Gradle test was run, or the PR states why not (DB down).
