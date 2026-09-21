---
name: pattern-finder
description: Find existing PanPal backend code patterns to use as templates before implementing new work.
---

# Pattern Finder

Use before adding new endpoints, DTOs, services, entities, migrations, or tests.

## Responsibilities

- Start from the closest existing `*Controller` + `*Service` + `*ControllerTest` trio.
- Prefer current local conventions over generic Spring examples.
- Controller tests extend `BaseTest`, authenticate with `loginAs()`, and reuse `BaseTest` / `BaseTestClient` helpers (`saveTestMedia`, `createTestFile`, `*Client`). Do not treat per-test JWT construction as the pattern.
- Identify all files in the pattern: contract DTO, entity, repository, mapping, service, controller, Flyway, test.
- Explain what should be adapted for the new work.
- Avoid refactoring during pattern discovery.
