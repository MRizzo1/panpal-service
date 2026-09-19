---
name: debug
description: Investigate a PanPal backend bug by reproducing, tracing, finding root cause, and documenting.
---

# Debug

Investigate a bug. Reproduce, trace, find root cause, document evidence.

## Invocation

- `/debug Upload stays PENDING forever` — start from a symptom.
- `/debug BUG-012` — resume investigation of a documented bug.
- `/debug` — interactive, asks what's broken.

## Required Skills

Load: `code-style`, `project-structure`, `service-layer`.

## Process

### Phase 1: Reproduce

1. Parse the symptom — identify affected endpoint, service, table, or external call.
2. Determine reproduction steps (HTTP method/path, auth, payload).
3. Check if environment-dependent (local Postgres, storage credentials, Gemini enabled).
4. Confirm: reproducible / intermittent / cannot reproduce.

### Phase 2: Trace

1. Start from the HTTP entry point (controller).
2. Trace JWT → controller → service → repository / `StorageService` / Gemini.
3. Identify **last correct place** and **first wrong place** in the flow.
4. Check whether same pattern works elsewhere.
5. Read related files in full.

### Phase 3: Root Cause

1. Identify root cause with file:line references.
2. Classify: code bug, mapping bug, race (`@Async`), data problem, configuration error.
3. Assess impact: which other endpoints/services affected?
4. Assess regression risk.

### Phase 4: Document

Write bug report to `docs/knowledge/BUG-###-YYYYMMDD-HHMM-developer.md`:

```markdown
---
id: BUG-###-YYYYMMDD-HHMM-developer
date: YYYY-MM-DD
status: identified
severity: [critical | high | medium | low]
affected: [endpoints/services/tables]
---

# Bug: [Short description]

## Symptom

## Root Cause

## Evidence

## Impact

## Suggested Fix

## Regression Risk

## Verification
```

## Output

```
**Root cause:** [one sentence]
**Evidence:** [file:line references]
**Impact:** [scope]
**Suggested fix:** [approach]
**Regression risk:** [assessment]
**Verification:** [how to confirm]
```

## Guidelines

1. **Do not fix** unless explicitly asked — investigate only.
2. **Trace the full path** — don't stop at the first suspect.
3. **Separate observation from inference.**
4. **Check for similar patterns** — systemic or isolated?
5. **Document with file:line references.**
