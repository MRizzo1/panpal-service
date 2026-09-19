---
name: commit
description: Create clean, atomic git commits following project conventions.
---

# Commit

Create clean, well-structured git commits. Review what's changed, group changes logically, and write commit messages following the project's git conventions.

## Required Reading

**Before doing anything else**, load:

1. `.claude/skills/git-practices/SKILL.md` — commit format and conventions.
2. `stack.md` — project context for choosing scope names.

## Invocation

- `/commit` — review all changes and create commits.
- `/commit --all` — stage and commit everything.
- `/commit --manual` — ask for confirmation before committing (default is auto-commit).
- `/commit path/to/file.ext` — commit specific files only.

## Process

### Step 1: Determine Context

1. Parse `$ARGUMENTS` for flags or file paths.
2. Read the current branch name for context.

### Step 2: Review Changes

1. Run `git status` to see all modified, added, and untracked files.
2. Run `git diff` to see unstaged changes.
3. Run `git diff --staged` to see already-staged changes.
4. Run `git log --oneline -5` to see recent commits.

### Step 3: Plan Commit Grouping

Group changes into logical, atomic commits. Each commit = one coherent change that could be reverted independently.

**Good groupings:**

- Contract DTO + mapping + controller for one endpoint → one commit.
- Flyway + entity + repository for one schema change → one commit.
- Configuration changes → one commit.
- Harness/docs-only changes → one commit.

**Bad groupings:**

- Unrelated schema + unrelated endpoint in one giant commit.
- Half a feature (breaks if reverted).

**If `--manual`**, present the plan and wait for confirmation. Otherwise, proceed with best-judgment grouping.

### Step 4: Secret Scan

Before committing, scan staged changes for:

- API keys or tokens (long hex/base64 strings in `token`, `key`, `secret`, `password` variables).
- `.env` file content.
- Auth0 secrets, Gemini keys, storage keys, connection strings with credentials.
- Private keys.

If secrets found, **STOP** and warn.

### Step 5: Execute Commits

For each planned commit:

1. Stage specific files: `git add [files]`.
2. Create commit with HEREDOC message following git-practices format.
3. Verify with `git status` after each commit.

### Step 6: Report

```
**Created [N] commit(s) on branch `<branch-name>`:**
1. `[hash]` — type(scope): short message
2. `[hash]` — type(scope): short message

**Remaining unstaged:** [any files not included, and why]
```

## Guidelines

1. **Follow git-practices skill exactly** — do not improvise format.
2. **Never commit secrets** — check for `.env`, API keys, tokens.
3. **Never commit generated files** — `build/`, `.gradle/`, `*.iml`.
4. **Atomic commits** — each leaves codebase in working state.
5. **Auto-commit by default** — use `--manual` to review first.
6. **Don't push** — this command commits locally only.
