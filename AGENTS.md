# PanPal Agentic Workflow

This repository uses a structured agentic workflow. Read `stack.md` for product context.

This file is the **canonical source of truth** for the workflow. Claude loads it via `CLAUDE.md` (`@AGENTS.md`). Detailed specs live in `.claude/` (commands, agents, skills) — this file is the index and the rules.

## Session Context

Determine your context on every session start:

1. **Read `stack.md` when the task needs it** — product identity, tech stack, conventions, and TBD items. Load it for product/architecture work (`/plan`, `/research`, anything the architect gate touches). A quick `/commit`, `/status`, or `/review` does not need full product context.
2. **Check git state** — current branch, uncommitted work, recent commits. If work is in progress, resume it.

## Pipeline

Work flows through a tiered pipeline. Match process weight to task size.

### Tiers

| Tier         | When                                                | Flow                                                          |
| ------------ | --------------------------------------------------- | ------------------------------------------------------------- |
| **Quick**    | Bug fixes, small changes, < 3 files                 | conversation → `/commit` → `/pr`                              |
| **Standard** | Features touching 3+ files, new endpoints or schema | `/plan` → `/implement` → `/commit` → `/review` → `/pr`        |
| **Deep**     | Multi-module, architecture changes, unknowns        | `/plan --deep` → `/implement` → `/commit` → `/review` → `/pr` |

**Default for solo work: standard.** Use quick when the diff fits in one sentence. Use deep when architecture decisions are involved.

### Special Pipelines

**Hotfix** (emergency production fixes):

```
/hotfix → [fix] → /commit → /pr
```

**Investigation:**

```
/debug → [fix if asked] → /commit → /review → /pr
```

## Source of Truth

Read these files before meaningful changes:

- [stack.md](stack.md) — product, stack, conventions, and unresolved decisions.
- [.claude/skills/panpal-backend/SKILL.md](.claude/skills/panpal-backend/SKILL.md) — project awareness and skill index.
- [.claude/skills/code-style/SKILL.md](.claude/skills/code-style/SKILL.md) — code conventions.
- [.claude/skills/review-checklist/SKILL.md](.claude/skills/review-checklist/SKILL.md) — review standards.

## Local Structure

```text
CLAUDE.md               — Claude entrypoint (imports @AGENTS.md).
AGENTS.md               — Canonical workflow rules (this file).
stack.md                — Product, stack, conventions, TBD decisions.
.claude/                — Claude virtual-team files.
  agents/               — Personas and responsibilities.
  commands/             — Manual command-style workflows.
  skills/               — Reusable procedures and references.
docs/plans/             — Implementation plans.
docs/decisions/         — Architecture/product decision records.
docs/knowledge/         — Reusable lessons, patterns, and known issues.
docs/research/          — Investigation findings.
docs/features/          — Feature specs.
docs/qa/                — QA scenario plans.
```

## Agents

Specialized agents live in `.claude/agents/`. They analyze and recommend — they don't make final decisions.

- **Software Architect** — architecture, contracts, tradeoffs, and TBD decision gates.
- **Pattern Finder** — find existing code patterns before new work.
- **Codebase Analyzer** — trace behavior, data flow, and bug causes.
- **Security Reviewer** — auth, uploads, API, user data, secrets, and AI safety.
- **QA Engineer** — QA scenarios, edge cases, and regression risks.

### The Architect as Gatekeeper

The `software-architect` agent runs a **dependency check** before any standard/deep plan is written. It reads `stack.md`, identifies TBD items, and cross-references them against the work's requirements. If the work needs something that hasn't been decided, it **halts** the planning process.

## Commands

Every command is specified in its own file under `.claude/commands/`. That directory is the canonical catalog.

| Command      | Purpose                                                       |
| ------------ | ------------------------------------------------------------- |
| `/plan`      | Plan work. Tiered: `--quick` / standard / `--deep`.           |
| `/implement` | Execute a plan phase by phase.                                |
| `/review`    | Multi-angle code review. Must fix / Should fix / Nit.         |
| `/debug`     | Investigate a bug: reproduce → trace → root cause → document. |
| `/commit`    | Clean atomic git commits following conventions.               |
| `/pr`        | Create PR with verification + `--create` flag.                |
| `/qa`        | Test scenarios and edge cases.                                |
| `/research`  | Investigate a question before committing to a direction.      |
| `/status`    | Project briefing.                                             |
| `/hotfix`    | Emergency fix from main.                                      |

## Skills

**Canonical skills live in `.claude/skills/`.** Skills are domain-specific standards, loaded before writing or reviewing code. Each skill self-describes when it applies; load only when the work touches its domain.

The `panpal-backend` skill is the project awareness index — it maps context to skills. Load it at session start for implementation, review, or planning work.

### Skill Loading Rules

| Domain                  | Skills to Load                                          |
| ----------------------- | ------------------------------------------------------- |
| Any code change         | `code-style`, `naming-conventions`, `project-structure` |
| REST / controllers      | `api-design`                                            |
| Business logic          | `service-layer`                                         |
| Entities / Flyway / JPA | `data-layer`                                            |
| Code review             | `review-checklist`                                      |
| Git operations          | `git-practices`                                         |
| Testing                 | `test-automation`                                       |

### Skill Session Rule

A skill loaded by one command remains in-context for every subsequent command in the same session. Do not re-read a skill file just because a later command lists it as a dependency.

## Record IDs

Bug and implementation records must use this ID format:

```text
TYPE-###-YYYYMMDD-HHMM-developer
```

Rules:

- `TYPE` is `BUG` or `IMP`.
- `###` is the next ascending numeric ID for that type.
- `YYYYMMDD-HHMM` is local creation time.
- `developer` is normalized from `git user.name`.
- Example: `BUG-001-20260508-1430-mariangela`.

## Behavioral Expectations

1. **Match process to task size.** Default to standard tier. Quick for trivial changes. Deep for architecture-level work. Don't force a full pipeline on a one-liner.

2. **YAGNI is not optional.** Challenge every "what if." Three lines of duplicated code beats a premature abstraction. Hard-code reasonable defaults instead of adding configuration.

3. **The plan is the source of truth.** During `/implement`, follow the plan exactly. Don't add features beyond what's specified.

4. **Verify at every boundary.** Run verification at each phase end. Compile and test changed modules — Gradle, not frontend lint.

5. **TBD items are the architect's trigger.** Unresolved `stack.md` items halt planning (standard/deep tiers). Don't plan around unresolved architecture.

6. **The user decides.** Agents recommend, the user chooses. Present options and tradeoffs, don't make unilateral decisions.

7. **One question at a time.** Ask the single most important question, get an answer, then proceed or ask the next.

8. **Skills before code.** Load the relevant domain skill before writing code. Conventions are not optional.

9. **Commit messages follow conventions.** Use the format defined in `git-practices` skill.

10. **Never commit secrets.** Scan for API keys, tokens, credentials before every commit.

11. **Surgical, not sweeping.** Fix what's asked. Don't refactor surroundings or add abstractions unless that's the task.

12. **Document decisions, not discussions.** Decision records capture what was decided and why — not the deliberation process.
