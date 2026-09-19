---
name: code-style
description: Kotlin and Spring conventions for PanPal service code. Load when writing or reviewing any Kotlin file.
stack: kotlin, spring-boot
loaded_when: Writing or reviewing any .kt file.
---

# Code Style

Use these standards when writing or reviewing PanPal service code.

## Kotlin

- Prefer constructor injection. No field `@Autowired` on production beans.
- Use `data class` for entities and DTOs when that matches existing files.
- Do not use unconstrained `Any` as a stand-in for a missing type.
- Explicit return types on public controller and service functions.

## Layering

- Controllers: HTTP + OpenAPI annotations only.
- Services: business rules and `@Transactional` on mutating DB methods.
- Repositories: Spring Data method names, not string SQL.
- Mapping: Kotlin extensions in `mapping/` (e.g. `MediaEntity.toDto()`).

## Errors and Logging

- Throw domain/persistence errors (`EntityNotFoundException`, `BadRequestException`).
- `GlobalExceptionHandler` returns `{ "message": "..." }`. Do not add a nested `error.code` envelope.
- Log with SLF4J. Never log tokens, storage keys, or Gemini keys.
- Never return stack traces to clients.

## User-Facing / AI Text

- Persist analysis as assistive feedback, not medical or food-safety authority.
- Avoid copy that overstates certainty around allergy, nutrition, or safety.
