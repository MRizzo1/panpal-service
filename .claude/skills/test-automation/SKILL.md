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
| Fakes               | `config/TestSecurityConfig.kt`, `TestStorageConfig.kt`, `TestAiConfig.kt` |

## Auth And Helpers

- Authenticate **only** with `loginAs()` / `TestAuthContext`. `BaseTestClient` attaches the JWT on MockMvc. Copy `MediaControllerTest`.
- Do **not** mint JWTs in a test (`Jwt.withTokenValue`, `JwtAuthenticationToken`, `SecurityContextHolder`). That is a second auth path.
- Unauthenticated cases use the existing `*Unauthenticated` client methods, not a hand-rolled filter bypass.
- Shared setup lives on `BaseTest` / `BaseTestClient`: `loginAs()`, `saveTestUser()`, `saveTestMedia()`, `createTestFile()`, and HTTP helpers. If a helper would be copied into a second test, add it there instead of nesting it in one class.
- Do **not** poll with `Thread.sleep` or busy-wait for Kafka-driven analysis. Upload is specified to return `PENDING`.
  - Exercise completed AI output by calling `AnalysisRequestConsumer.consume(analysisRecord(...))` directly with `TestAiConfig`, or through `CookingAnalysisServiceTest` + MockWebServer.
  - Kafka listeners are off in the test profile (`spring.kafka.listener.auto-startup: false`).
- Kafka: `@EmbeddedKafka` lives on `BaseTest`, so there is no external broker.
  - To assert something was published, use `createTopicConsumer(topic)` and `KafkaTestUtils.getSingleRecord(...)`.
  - The broker is shared across the Spring context, so the helper seeks to the end of the topic.

## Patterns

- Extend `BaseTest` or `BaseTestClient`. `@ActiveProfiles("test")`.
- Storage: `TestStorageConfig` fake. Do not call B2 from tests.
- Gemini: `gemini.enabled: false` in the test profile (the consumer skips analysis when no `CookingAnalysisService` bean exists). For analysis behavior, `@Import(TestAiConfig)` or follow `CookingAnalysisServiceTest` + MockWebServer. Do not call live Gemini.
- Do not import `TestAiConfig` onto tests that assert the upload HTTP body stays `PENDING` unless that is the case under test — default tests expect `PENDING` because Gemini is disabled.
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

1. **Happy path** — authenticated with `loginAs()`, correct status and body.
2. **Auth** — missing token → 401.
3. **One error or ownership path** — 400 or 404.

## PR Quality Gate

- [ ] New/changed REST endpoints have nested controller tests on `BaseTest`.
- [ ] Auth uses `loginAs()`; no per-test JWT construction.
- [ ] New reusable helpers were added to `BaseTest` / `BaseTestClient`, not copied.
- [ ] Tests use fakes, not live storage or Gemini.
- [ ] Targeted Gradle test was run, or the PR states why not (DB down).
