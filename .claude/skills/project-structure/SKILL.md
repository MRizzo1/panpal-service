---
name: project-structure
description: Folder structure and feature layout conventions for the PanPal Spring Boot service.
stack: kotlin, spring-boot, gradle
loaded_when: Creating new endpoints, DTOs, services, entities, migrations, or tests.
---

# Project Structure

## High-Level Layout

```text
panpal-contract-ng/     — shared API DTOs and enums (Java/Kotlin library)
panpal-service-ng/      — runnable Spring Boot app
docs/                   — features, plans, decisions, knowledge, research, qa
```

## Contract Module

```text
panpal-contract-ng/src/main/kotlin/dto/
  request/<area>/       — request bodies
  response/<area>/      — response bodies
  MediaType.kt          — shared enums at dto.*
```

Package is `dto.*` — no `com.panpal` prefix.

## Service Module

```text
panpal-service-ng/src/main/kotlin/   — package com.panpal.service.*
  rest/                 — controllers
  service/              — business logic
    ai/                 — Gemini / analysis
    storage/            — StorageService
  repository/           — Spring Data JPA
  domain/               — JPA entities
  mapping/              — entity → DTO extensions
  client/               — optional outbound HTTP clients
  config/ exception/ security/ utils/
panpal-service-ng/src/main/resources/db/migration/
panpal-service-ng/src/test/kotlin/com/panpal/service/
```

## Placement Rules

- New API types → `panpal-contract-ng`.
- Controllers → `rest/`. Logic → `service/` (`ai/`, `storage/` when that is the concern).
- JPA → `domain/` + `repository/`. Mappers → `mapping/`.
- Migrations → `panpal-service-ng/src/main/resources/db/migration/`.
- Tests → `src/test/kotlin/com/panpal/service/...` extending `BaseTest` / `BaseTestClient`. Auth is `loginAs()`. Shared helpers belong on `BaseTest` / `BaseTestClient`, not in individual test classes.

## Hard Rules

- Keep controllers thin: parse, validate, authorize, call a service, return a DTO.
- Do not duplicate DTOs in the service module.
- Do not create a new top-level package for a one-off helper.
- Main sources sit at `src/main/kotlin/rest/` while tests use `src/test/kotlin/com/panpal/service/`. Do **not** "fix" this path mismatch unless asked.
- Ignore orphan root `src/*.ts` — not in the Gradle build.
- Do not introduce GraphQL, gRPC, or a second persistence stack.
- Kafka is limited to the analysis pipeline (hub decision 0001). Kafka code lives in `service/kafka/`, topic beans in `config/KafkaConfig.kt`, and event DTOs in `panpal-contract-ng` under `dto/event/`.
