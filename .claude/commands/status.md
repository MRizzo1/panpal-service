---
name: status
description: Project status briefing — summarize state, progress, and what to work on next.
---

# Status

Give a clear briefing on where the PanPal service stands. No fluff — just state, attention items, and what to work on next.

## Invocation

- `/status` — full project overview.
- `/status feature-name` — status of a specific feature.
- `/status FEAT-007` — status of a specific feature by ID.

## Process

### If a Specific Feature Was Requested

1. Find the feature spec in `docs/features/` by name or ID.
2. Read it along with any plan in `docs/plans/`.
3. Report:

```
**[Feature Name]** (FEAT-NNN)
Status: [draft | planned | in progress | done]
Spec: docs/features/...
Plan: [docs/plans/... | not yet planned]

**Open questions:** [count, or "none"]
**Last activity:** [date and what happened]
```

### If Bare `/status` (Full Overview)

1. Read all project documents:
    - `docs/features/` — all feature specs (scan frontmatter for status).
    - `docs/plans/` — all implementation plans.
    - `docs/decisions/` — recent decisions.
    - `stack.md` — project context.
    - `docs/knowledge/` — known issues.

2. Check git state:
    - `git status` — uncommitted work.
    - `git log --oneline -10` — recent commits.
    - `git branch -a` — active branches.

3. Compile the briefing:

```
# PanPal Service Status — [Date]

## Active Work
[What's currently in progress]
- **[Feature/Fix]:** [1-sentence status]

## Recent Completions
[What was completed recently]

## Up Next
[Top 3 things to work on, in priority order]
1. **[Item]** — [why it's next]

## Feature Pipeline
| Feature | Status | Progress |
|---|---|---|
| [Feature 1] | [status] | [summary] |

## Attention Needed
[Things needing decision or action]
- [Item] — [what action to take]

## TBD Decisions (from stack.md)
[Unresolved decisions that block upcoming work]
```

4. End with a recommendation:

```
**Suggested next action:** [What to work on and why]
```

## Anomaly Detection

While reading project state, flag:

- **Stale specs:** Feature specs in draft > 2 weeks.
- **Missing plans:** Features ready but no implementation plan.
- **Uncommitted work:** Modified files not committed.
- **Unresolved TBDs:** Stack decisions blocking features.
- **Open branches:** Feature branches with no recent activity.

Report under "Attention Needed" with suggested actions.

## Guidelines

1. **Be concise** — scan in 30 seconds.
2. **Be actionable** — suggest commands, not just problems.
3. **Be honest** — if stuck, say so.
4. **Read-only** — report state, don't change it.
