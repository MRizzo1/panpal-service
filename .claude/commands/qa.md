---
name: qa
description: Design a test plan — scenarios, edge cases, error paths, and regression risks.
---

# QA

Drive the `qa-engineer` agent to produce a test plan. This command **designs test coverage** — it does not write test code or fix bugs.

## Invocation

- `/qa --pr` — design from current branch's diff against `develop`.
- `/qa --pr=123` — design from a specific GitHub PR number.
- `/qa --diff` — design from uncommitted/staged local changes.
- `/qa FEAT-003` — design from a feature spec + plan doc.
- `/qa` — interactive: ask what to test.

## Process

### Step 1: Gather Input

- **PR / branch** (`--pr`): `git diff develop...HEAD`. Read changed files in full.
- **Local diff** (`--diff`): `git diff` and `git diff --staged`.
- **Feature** (`FEAT-NNN`): read spec from `docs/features/` and plan from `docs/plans/`.
- **Bare `/qa`**: ask what to test.

Also read `stack.md` for tech context.

### Step 2: Spawn the qa-engineer Agent

Spawn **qa-engineer** with everything gathered. Be explicit about input type and paste the content. Ask for the full test plan per its output format.

Wait for it to return.

### Step 3: Write the Test Plan

Write the agent's output to `docs/qa/` as `YYYY-MM-DD-<slug>.md` with frontmatter:

```markdown
---
id: QA-[NNN]
date: YYYY-MM-DD
source: [PR #N | FEAT-NNN | local diff]
risk: [low|medium|high]
status: draft
---

[qa-engineer's full output]
```

ID generation: check existing files in `docs/qa/` for highest `QA-NNN` and increment. Start at QA-001.

### Step 4: Present

```
Test plan written: `docs/qa/YYYY-MM-DD-slug.md` (QA-NNN)

Coverage: [N] scenarios — [X] P0, [Y] P1, [Z] P2
Overall risk: [level]
Top edge cases: [1-2 one-liners]
Regression watch: [existing flows flagged]
Ambiguities: [count, or "none"]

Next:
- Turn into tests: `/implement` (the plan lists what to cover)
```

## Guidelines

1. **No code, no fixes** — this command designs tests only.
2. **Specific beats exhaustive** — tight scenarios traceable to the change.
3. **Ambiguities are findings** — vague requirements are the most valuable thing to surface.
4. **Automation follows `test-automation`** — when listing what `/implement` should cover, assume `*ControllerTest` on `BaseTest`, `loginAs()`, and helpers on `BaseTest` / `BaseTestClient`. Do not prescribe per-test JWT minting or sleep-polling for `@Async`.
