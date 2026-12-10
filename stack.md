# PanPal Stack

This is the source of truth for project-level technical choices. Update it when decisions change instead of relying on chat history.

## Product

- Name: PanPal.
- Purpose: AI-powered cooking helper.
- This repo: backend API for authenticate, upload cooking media, persist files, run AI analysis, and list/filter/delete a user's media.
- Product tone: practical, calm, and trustworthy. AI output is assistive, not authoritative.

## Application Stack

- Language: Kotlin on JVM 17.
- Framework: Spring Boot 4 (Web MVC, Data JPA, Security, Validation, Flyway, WebFlux `WebClient` for outbound HTTP).
- Build: Gradle Kotlin DSL, wrapper 9.x. Multi-module: `panpal-contract-ng` + `panpal-service-ng`.
- API: REST JSON + multipart upload. springdoc OpenAPI (`/v3/api-docs`, `/swagger-ui/**`).
- Auth: Auth0 JWT resource server with custom audience validator.
- Database: PostgreSQL. JPA `ddl-auto: validate`. Flyway at `classpath:db/migration`.
- Storage: Backblaze B2 via AWS S3 SDK (`StorageService` / `S3StorageConfig`).
- AI: Google Gemini REST via `CookingAnalysisService`, orchestrated through Kafka (`AnalysisRequestConsumer`).
- Messaging: Apache Kafka 3.9 (KRaft, docker compose `kafka`, host port 9092), with Kafka UI on 9080. Scoped to the analysis pipeline only (hub decision 0001).
- Tests: JUnit 5 integration tests (`@SpringBootTest`, MockMvc / `WebTestClient`), MockWebServer for Gemini.

## Repository Layout

- `panpal-contract-ng` — shared API DTOs and enums (`dto.request`, `dto.response`, `dto.*` enums).
- `panpal-service-ng` — runnable Spring Boot app (`com.panpal.service.*`).
  - `rest/` — controllers
  - `service/` — business logic (`ai/`, `storage/`)
  - `repository/` — Spring Data JPA
  - `domain/` — JPA entities
  - `mapping/` — entity → DTO extensions
  - `client/` — optional outbound HTTP clients
  - `config/`, `exception/`, `security/`, `utils/`
- Ignore orphan root `src/*.ts` — not part of the Gradle build.

## Current Conventions

- DTOs live in the contract module under package `dto.*` (no `com.panpal` prefix).
- App code lives in `com.panpal.service.*`. Main sources sit at `src/main/kotlin/rest/` etc.; tests use `src/test/kotlin/com/panpal/service/`. Do not "fix" this path mismatch unless asked.
- Controllers stay thin: parse, validate, authorize, call a service, return a DTO.
- Services own `@Transactional` boundaries. Do not hold a transaction across S3 or Gemini calls.
- Errors return `{ "message": "..." }` via `GlobalExceptionHandler`.
- Tests extend `BaseTest` / `BaseTestClient`, authenticate with `loginAs()` only, and put shared helpers on those classes. Fake storage; `gemini.enabled: false` unless using `TestAiConfig` or MockWebServer.

## Local Run

- Postgres: `docker compose up db` — host port `6432`, db `panpal_db`, user `panpal_user`.
- Kafka: `docker compose up kafka kafka-ui` — broker `localhost:9092`, UI `http://localhost:9080`. Tests use `@EmbeddedKafka` and need no broker.
- App: `./gradlew :panpal-service-ng:bootRun` (port 8080).
- Tests: `./gradlew :panpal-service-ng:test` (requires Postgres on 6432).
- Contract publish (if a consumer needs a local JAR): `./gradlew :panpal-contract-ng:publishToMavenLocal`.

## Decisions

- Authentication provider: Auth0 JWT resource server.
- Persistence: PostgreSQL + Flyway + JPA validate.
- Media object storage: Backblaze B2 behind `StorageService`.
- AI analysis provider: Gemini via `WebClient`, with Kafka-driven orchestration (hub decision 0001):
  - topic `media.analysis.requested`
  - retries, then dead-letter topic `media.analysis.requested.DLT`
  - a sweeper for media stuck in `PENDING`
- Default integration branch: `develop`.

## TBD Decisions

- CI pipeline and required checks.
- Deployment environment and secret/env policy.
- Testcontainers vs current docker-Postgres on 6432.
- Global OpenAPI `bearerAuth` security scheme definition (controllers reference it; no `@OpenAPIDefinition` yet).

When a feature depends on a TBD item, pause and make a decision in `docs/decisions/` before implementing broad infrastructure.
