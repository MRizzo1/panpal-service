---
name: data-layer
description: Flyway, JPA, and repository standards for the PanPal service. Load when writing or modifying schemas, migrations, entities, or queries.
---

# Data Layer Standards

Follow these rules when changing persistence.

## Schema

- Tables and columns: snake_case (`uploaded_by`, `created_at`).
- Primary keys: UUID (`gen_random_uuid()`).
- Required timestamps: `created_at`, `updated_at`.
- Soft-delete tables: nullable `deleted_at`.
- Indexes: `idx_{table}_{columns}` (e.g. `idx_media_uploaded_by`).
- Enum-like columns: VARCHAR + Kotlin enum, `@Enumerated(STRING)`.

## Migrations

- Flyway only. Never edit the database by hand or change an applied file.
- Name: `V{major}.{minor}.{patch}.{seq}__snake_description.sql`.
- One logical change per migration.
- Adding NOT NULL to a populated table requires a default or a backfill step.
- JPA stays `ddl-auto: validate` — entity and migration must match.

## Models and Repositories

- One `*Entity` per table in `domain/`.
- Data access in `*Repository` — domain method names, not raw SQL strings.
- Paginate list queries. No unbounded `findAll()` in production paths.
- Never concatenate SQL. Parameterize.

## Testing

- Integration tests use Postgres on `localhost:6432` (docker compose `db`).
- Do not introduce Testcontainers unless that TBD in `stack.md` is decided.
- Each test sets up its own rows via `BaseTest` helpers (`saveTestUser`, `saveTestMedia`) and cleans up. Do not add one-off row helpers in a test class when `BaseTest` already has them.
- Never point tests at a shared dev database with real user data.
