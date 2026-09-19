# PanPal Agent Support

This folder supports Codex-specific guidance for the PanPal backend service.

Roles belong in the repo-level `AGENTS.md`. Claude-specific agents, commands, and skills live in `.claude/`.

## Structure

- `rules/codex.md`: main Codex rules for this repository.

## Expected Flow

Use the roles from `AGENTS.md` as needed inside this pipeline:

```text
spec -> contracts/shape -> plan -> implement -> review -> validate
```

Keep roles as advisory thinking modes. Implementation should happen in the main Codex session unless the user explicitly asks for delegated agent work.
