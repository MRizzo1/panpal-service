---
name: plan
description: Plan a PanPal backend feature or task — identify files, patterns, and implementation steps. Supports tiered depth.
---

# Plan

Plan implementation work for the PanPal service. Analyze what needs to be built, find existing patterns, produce a step-by-step plan.

This command produces a PLAN, not code. After approval, run `/implement`.

## Invocation

- `/plan Add media filter by score` — plan a feature (standard tier).
- `/plan --quick Fix health check message` — inline plan, no doc artifact.
- `/plan --deep Change storage provider` — full pipeline with arch gate and risk analysis.
- `/plan` — interactive, asks what to plan.

## Tiers

| Tier        | When                                                | Output                                                       |
| ----------- | --------------------------------------------------- | ------------------------------------------------------------ |
| `--quick`   | Bug fixes, small changes, < 3 files                 | Inline plan in conversation. No doc.                         |
| _(default)_ | Features touching 3+ files, new endpoints or schema | Single plan doc in `docs/plans/`.                            |
| `--deep`    | Multi-module, architecture changes, unknowns        | Full plan doc with arch gate, pattern analysis, risk matrix. |

## Process

### Step 1: Understand the Request

1. Parse description of what needs to be built or changed.
2. Ask clarifying questions if scope is ambiguous (max 2 questions).
3. Determine tier: explicit flag wins, else auto-detect from scope.

### Step 2: Research

1. **Load relevant skills** from `.claude/skills/`:
    - `project-structure` — where files go.
    - `naming-conventions` — how to name files and symbols.
    - `code-style` — code conventions.
    - REST work: `api-design`.
    - Business logic: `service-layer`.
    - Schema / JPA: `data-layer`.
2. **Find existing patterns** — closest `*Controller` + `*Service` + `*ControllerTest`.
3. **Identify affected files** — contract DTO, entity, Flyway, service, controller, test.

### Step 3: Architecture Gate (standard and deep only)

1. Read `stack.md` — check TBD decisions.
2. If the work depends on a TBD item, **STOP:**
    ```
    This feature depends on: [TBD decision]
    Resolve it first: create a decision record in docs/decisions/
    ```

### Step 4: Produce the Plan

**Quick tier** — inline in conversation:

```
## Plan: [Title]

**Scope:** [one sentence]
**Pattern:** [existing feature to follow]

### Files
- `path/to/file.ext` — [create | modify] — [what]

### Steps
1. [Step]
2. [Step]

### Verify
- [How to confirm it works]
```

**Standard tier** — write to `docs/plans/YYYY-MM-DD-description.md`:

```markdown
---
date: YYYY-MM-DD
feature: [description]
status: draft
---

# Plan: [Title]

## Goal

[1-2 sentences.]

## Acceptance Criteria

[Derived from description.]

## Existing Patterns to Follow

[File:line references to similar implementations.]

## Implementation Phases

### Phase 1: [Name]

**Files:**

- `path/to/file.ext` — [create | modify] — [what changes]

**Steps:**

1. [Concrete step]

**Verification:**

- [How to verify]

### Phase 2: [Name]

...

## Risks

- [Risk] — [mitigation]
```

**Deep tier** — same as standard, plus:

- Architecture Decisions section (key choices and why).
- Data Contracts section (DTOs, status codes, Flyway changes).
- Testing Strategy section (`BaseTest` + `loginAs()` cases; shared helpers on `BaseTest` / `BaseTestClient`).
- Open Questions section.
- Non-Goals section.

### Step 5: Validate

Before presenting:

- Does it follow `project-structure` for file placement (contract vs service)?
- Are controllers thin and services transactional only around DB work?
- Are file references concrete paths, not vague descriptions?
- Is every acceptance criterion covered by a phase/step?

## Guidelines

1. **Plans are scoped** — one feature or fix per plan.
2. **File references are concrete** — `panpal-service-ng/src/main/kotlin/rest/MediaController.kt:29`, not "the media controller".
3. **Phases are independently verifiable** — each has a verification step.
4. **TBD decisions block planning** (standard/deep) — don't plan around unresolved architecture.
5. **YAGNI.** Keep plans minimal. Do not invent GraphQL or Testcontainers unless the task is that decision. Kafka is approved for the analysis pipeline only (hub decision 0001); other Kafka uses need their own decision.
6. **No implementation** — plan only. Execution is `/implement`.
