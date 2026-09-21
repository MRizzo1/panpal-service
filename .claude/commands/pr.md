---
name: pr
description: Generate a PanPal backend pull request description and optionally open the PR.
---

# PR

Generate a structured PR description for the current branch. Use when implementation is done and branch is ready for review.

## Invocation

- `/pr` — generate PR description from current branch vs `develop`.
- `/pr --base=<branch>` — generate against a specific base branch.
- `/pr --create` — generate description and run `gh pr create` after confirmation.
- `/pr --draft` — create as draft PR (combines with `--create`).

## Process

### Step 1: Gather Branch Context

Default base is `develop` (integration branch). Use `main` only for hotfixes.

```bash
git log develop..HEAD --oneline
git diff develop...HEAD --name-only
```

Read each changed file to understand what was modified and why.

### Step 2: Verify Branch is Ready

Before drafting:

- `./gradlew :panpal-service-ng:compileKotlin` — must pass (also compile the contract module if DTOs changed).
- Targeted tests for new/changed endpoints when practical (`*ControllerTest` on `BaseTest`, `loginAs()`). Postgres must be on `localhost:6432`.
- No uncommitted changes (warn if found).
- Branch pushed to remote (push if not).

Note any warnings to surface in PR body.

### Step 3: Compose PR

**Title format:** `type(scope): description`

Types: `feat`, `fix`, `refactor`, `chore`, `docs`, `style`, `test`.

**Body template:**

```markdown
## Summary

[What this PR does in 1-2 sentences.]

## Changes

- `path/to/file` — [what changed and why]

## How to Test

1. [Step-by-step verification instructions]

## Checklist

- [ ] Gradle compile clean
- [ ] Targeted tests run (or reason skipped)
- [ ] Contract module and service stay in sync
- [ ] Flyway and entity match (if schema changed)
- [ ] Auth, upload, and AI safety reviewed (if applicable)
```

### Step 4: Present Draft

Show full PR title and body for confirmation. Ask if any section needs adjustment.

### Step 5: Create (if `--create`)

After confirmation:

```bash
gh pr create --title "<title>" --body "<body>" --base develop
```

Use `--base main` for `hotfix/*` branches. Add `--draft` for draft PRs.

Do NOT create without user confirmation.

### Step 6: Report

```
**PR created:**
- **URL:** [PR URL]
- **Title:** type(scope): description
- **Target:** develop <- branch-name
- **Status:** [open | draft]
```

## Guidelines

1. **Verify before drafting** — broken code does not get a PR.
2. **Review ALL commits** — PR describes the full branch, not just the latest.
3. **Keep summary honest and concise** — reviewers read it first.
4. **List every changed file** with a one-line reason.
5. **Do NOT create without confirmation.**
