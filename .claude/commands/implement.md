---
name: implement
description: Execute a PanPal backend plan phase by phase, following project skills and verifying at each phase.
---

# Implement

Execute a plan phase by phase. Load matching skills before writing code, verify at each phase, do not improvise beyond the plan.

This command writes code. `/plan` produces the plan. Do not start without a plan (or a task small enough the user explicitly skipped planning).

## Invocation

- `/implement` — implement the plan just produced in this session, or ask for the plan.
- `/implement <plan path or task>` — implement that plan or task.
- `/implement --phase=N` — resume from a specific phase.

## Process

### Phase 0: Setup

1. Read the `/plan` output or the plan file. No plan and non-trivial task → run `/plan` first.
2. Load skills from `.claude/skills/` **before writing code**. Only what this work needs:
    - Always: `code-style`, `naming-conventions`, `project-structure`.
    - DTOs / controllers: `api-design`.
    - Services / AI / storage: `service-layer`.
    - Entities / Flyway / repos: `data-layer`.
    - New or changed REST endpoints: `test-automation`.
3. Find the closest existing controller/service/test and read every file you will modify.
4. Present overview:

```
**Implementing:** [name]
**Plan:** [path or session plan]
**Starting at:** Phase [N]
```

---

### Phase 1: Contract

- DTOs and enums in `panpal-contract-ng` (`dto.request`, `dto.response`, `dto.*`).
- Do not duplicate types in the service module.
- **Verify:** `./gradlew :panpal-contract-ng:compileKotlin`.

---

### Phase 2: Persistence

- Only if the plan needs schema: Flyway `V*.*.*.NNN__snake_description.sql`, entity, repository.
- Keep JPA `ddl-auto: validate`. Never edit an applied migration.
- **Verify:** compile the service module; entity fields match the migration.

---

### Phase 3: Service

- Business rules in `service/` (or `service/ai/`, `service/storage/`).
- Services own `@Transactional` on mutating DB work. Do not hold a transaction across S3 or Gemini.
- External I/O through existing wrappers (`StorageService`, `CookingAnalysisService`).
- **Verify:** compile. Read the service for HTTP leakage (no status codes / `ResponseEntity`).

---

### Phase 4: API

- Thin controller in `rest/` with springdoc `@Operation` / `@ApiResponses` and `@SecurityRequirement(name = "bearerAuth")`.
- Validate input before the service. Map domain errors through `GlobalExceptionHandler`.
- **Verify:** `./gradlew :panpal-service-ng:compileKotlin`.

---

### Phase 5: Tests & Self-Review

1. New or changed REST endpoints: add or update `*ControllerTest` on `BaseTest`. Authenticate with `loginAs()` only. Reuse or add helpers on `BaseTest` / `BaseTestClient`. Fake storage; Gemini disabled / `TestAiConfig` / MockWebServer. See `test-automation`.
2. Isolated AI/client logic: follow `CookingAnalysisServiceTest`.
3. Run targeted tests when practical:
   `./gradlew :panpal-service-ng:test --tests com.panpal.service.rest.<Name>Test`
   Postgres must be up on `localhost:6432`.
4. Load `review-checklist` and walk every **changed** file.

Final gate:

- [ ] Contract module and service stay in sync
- [ ] Flyway and entity match (if schema changed)
- [ ] Controllers stay thin
- [ ] No secrets committed
- [ ] New endpoints have nested controller tests on `BaseTest` with `loginAs()`
- [ ] Compile clean on changed modules

## Compile Scope

**Only verify what the plan changed.** Do not run the full test suite to "clean the module" unless the user asked. Do not fix issues in unrelated files.

## Tests

- New/changed REST endpoints **do** get `*ControllerTest` coverage (see `test-automation`).
- Auth is `loginAs()` through the HTTP test client. Do not add a second JWT helper in the test class.
- Shared helpers go on `BaseTest` / `BaseTestClient`.
- Do not add tests for docs, skills, or comment-only changes.
- Do not introduce a new test framework.

## After All Phases

```
## Implementation Complete

### Files Created
- [path] — [description]

### Files Modified
- [path] — [what changed]

### Verification
- Contract compile: pass/fail/skipped
- Service compile: pass/fail
- Targeted tests: pass/fail/skipped (reason)
- Review checklist: pass/fail

### Follow-up
- [deferred items]
```

**Next:** `/review` on the local diff, then `/pr`.

## Guidelines

1. **The plan is the source of truth.** No extra features, drive-by refactors, or added error handling.
2. **Skills before code.** Load the skill for the current phase.
3. **Stay in the diff.** Do not fix bugs in files the plan does not name.
4. **Verify at every phase.** Failed verification stops progress.
5. **YAGNI.** If you need "and" in the change, split it.
