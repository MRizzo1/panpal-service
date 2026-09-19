---
name: hotfix
description: Create a hotfix branch from main for an emergency production fix.
---

# Hotfix

Create a hotfix branch from `main` and prepare the session for a surgical production fix. You don't implement — you get everything ready so the developer can fix quickly and safely.

## Required Reading

Load: `.claude/skills/git-practices/SKILL.md`, `stack.md`.

## Invocation

- `/hotfix short-description` — create hotfix branch.
- `/hotfix` — interactive, asks what the fix is for.

## Process

### Step 1: Parse Arguments

Extract the description. If none provided, ask: "What's the production bug?"

### Step 2: Check for Uncommitted Changes

```bash
git status --porcelain
```

If dirty, **STOP:** "Stash or commit changes before creating a hotfix branch."

### Step 3: Prepare the Branch

1. Detect default production branch (`main` or `master`).
2. Switch and pull latest:
    ```bash
    git checkout main && git pull origin main
    ```
3. Create hotfix branch:
    ```bash
    git checkout -b hotfix/<short-description>
    ```

### Step 4: Present and Stop

```
**Hotfix ready:** [Description]
**Branch:** hotfix/<description> (from main)

**What to do next:**
1. Fix the bug — minimal, surgical change only
2. Run `/commit` then `/pr --base=main` — PR targets main
3. After merge, backmerge to develop

**STOP HERE.** Do not write code or modify the codebase.
```

## Guidelines

1. **No implementation** — prepare the branch, then stop.
2. **One fix per branch** — never bundle multiple fixes.
3. **Always branch from main** — never from develop.
4. **Minimal change** — hotfixes are surgical, not refactors.
