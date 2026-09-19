---
name: git-practices
description: Git conventions for branches, commits, and pull requests. Load this skill whenever creating branches, writing commit messages, or opening PRs.
---

# Git Practices

Conventions for all git operations in PanPal. Every branch, commit, and PR follows these without exception.

## Branch Naming

**Format:** `<type>/<short-description>` (e.g. `feat/media-filter`, `fix/auth-me`).

- Types: `feat` (new capability), `fix` (bug), `refactor` (no behavior change), `chore` (tooling/config/deps), `hotfix` (emergency prod fix, branches from `main`).
- Lowercase, kebab-case description, no ticket IDs unless using an external tracker.
- One branch per logical change.

## Commit Messages

**Format:** `<type>(<scope>): <short message>`, blank line, then a concise description (what + why).

- `type` matches the branch type, plus `docs`/`test` for supporting work.
- `scope` = one word for the affected module/layer. Prefer: `auth`, `media`, `ai`, `storage`, `contract`, `db`, `config`.
- Avoid generic (`app`, `code`, `misc`) or multi-word scopes.
- Subject: imperative, lowercase, no period, ≤50 chars after the scope.
- One logical change per commit (if you need "and" in the subject, split).

## Pull Requests

- **Title** = commit subject format.
- **Body** has `## Summary` (the WHY), `## Changes` (the WHAT), `## Testing` (mandatory — how verified), `## Related` (links to specs/plans if any).
- One logical change per PR; testing section is never omitted.
- Created with `gh pr create --title "…" --body "…" --base develop` (use `--base main` for hotfixes; add `--draft` for drafts).

### PR Body Template

```markdown
## Summary

[2-4 sentences: what this PR does and why. Written for a reviewer
who hasn't read the spec — they should understand the change
from this summary alone.]

## Changes

- [Concrete change 1 — what file/module and what was done]
- [Concrete change 2]

## Testing

- [How this was verified — tests added, Gradle command, manual testing]
- [Specific scenarios tested]

## Related

- [Feature spec, plan doc, or decision record if applicable]
```

## Merge Strategies

- **Squash** — feature branches into `develop` or `main`. Branch deleted after; squash collapses WIP.
- **Merge commit** — between long-lived branches: `develop`→`main` (release), `main`→`develop` (backmerge), `hotfix/*`→`main`.
- Never squash a release or backmerge PR (creates phantom conflicts).
- Never rebase/force-push `main` or `develop`.

## Branching Model

- `main` — production-ready code.
- `develop` — default integration branch. Feature branches start here.
- Hotfix branches branch from `main`.
