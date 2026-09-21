---
name: review
description: Review a PanPal backend diff against conventions, correctness, and the common-issues checklist.
---

# Review

Review code for the PanPal service. Check correctness, security, consistency with project conventions, and common issues. **Report only — do NOT auto-fix.**

## Invocation

- `/review` — review all staged and unstaged local changes.
- `/review --staged` — review only staged changes.
- `/review --branch` — review diff against `develop` (default integration branch).
- `/review --branch=<name>` — review diff against a specific base branch.
- `/review path/to/file.ext` — review a specific file.

## Process

### Step 1: Gather Changes

Run the appropriate git command based on invocation. Read all changed files fully — not just diff hunks.

### Step 2: Load Project Skills

Read relevant `.claude/skills/` files:

- Always: `code-style`, `review-checklist`.
- If controllers or DTOs changed: `api-design`.
- If services changed: `service-layer`.
- If entities, repos, or Flyway changed: `data-layer`.
- If new files created: `project-structure`, `naming-conventions`.
- If tests changed: `test-automation`.

For branch diffs, focus on lines actually changed — do not flag pre-existing issues outside the diff.

### Step 3: Review Against Checklist

For each changed file, run the full checklist from `review-checklist/SKILL.md`.

### Step 4: Check Common Issues

- **Unused imports** or dead variables left behind.
- **Hardcoded secrets** — Auth0, storage, Gemini, DB credentials.
- **DTO drift** — contract module fields missing from mapping or controller.
- **Flyway / entity mismatch** — JPA `validate` will fail.
- **Fat controllers** — business rules or transactions in `rest/`.
- **HTTP types in services** — `ResponseEntity`, status codes, servlet types.
- **Transaction across I/O** — `@Transactional` wrapping S3 or Gemini calls.
- **Auth / ownership** — missing JWT, cross-user access, 403 instead of 404.
- **Upload validation** — missing size/type checks.
- **AI output framing** — presented as authoritative; food-safety certainty.
- **Unbounded lists** — list endpoints without `Pageable`.
- **Missing tests** — new/changed REST endpoint without `*ControllerTest` on `BaseTest`.
- **Parallel test auth** — minting JWTs or setting `SecurityContextHolder` instead of `loginAs()`.
- **One-off test helpers** — copied setup that belongs on `BaseTest` / `BaseTestClient`.
- **Orphaned code** — removed feature's DTOs, mappings, or migrations left inconsistent.

### Step 5: Present Findings

```
## Review Summary

**Source:** [local changes | staged | branch diff vs <base>]
**Files reviewed:** [count]
**Verdict:** [LGTM | Changes Requested | Blocking Issues]

### Issues

**Must fix:**
- `file:line` — [Issue]. Convention: [which skill/rule it violates].

**Should fix:**
- `file:line` — [Issue].

**Nit:**
- `file:line` — [Suggestion].

### What looks good
- [Positive observations — reinforce good patterns]
```

## Guidelines

1. **Severity order** — blockers first.
2. **File references** — `panpal-service-ng/src/main/kotlin/rest/MediaController.kt:29`.
3. **Reference the convention** for every issue.
4. **Focus on the diff** — do not flag pre-existing issues in untouched code.
5. **Report only** — do NOT auto-fix.
6. **Note what's good** — reinforce patterns worth repeating.
