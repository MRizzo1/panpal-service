---
name: research
description: Investigate a question thoroughly — market, technical, or codebase — and document findings.
---

# Research

Investigate a question before committing to a direction. Market questions, technical questions, or codebase questions. Find concrete, actionable answers.

## Invocation

- `/research What auth library should we use?` — starts immediately.
- `/research --scope=market How do meal planning APIs price?` — scoped to market.
- `/research --scope=technical Should we add Testcontainers?` — scoped to technical.
- `/research --scope=codebase How does the current upload flow work?` — scoped to codebase.
- `/research --deep ...` — spawn agents for parallel investigation.
- `/research` — interactive, asks what to investigate.

## Process

### Phase 1: Scope and Plan

Classify the question:

- **Market:** Competitors, pricing, user behavior, business models.
- **Technical:** Libraries, APIs, architecture patterns, tradeoffs.
- **Codebase:** How existing code works, data flow, integration points.

Break into 2-4 sub-questions:

```
Your question: "What's the best way to handle image uploads?"

I'll investigate:
1. What does StorageService already support?
2. How do size/type limits work today?
3. What would change if we added a new media type?

Starting now.
```

### Phase 2: Execute Research

**Default (no `--deep`):** Use WebSearch, Glob, Grep, Read directly.
**With `--deep`:** Spawn codebase-analyzer and/or web research agents.

#### Market Research

Search competitors, user sentiment (Reddit, HN), industry data, business models.

#### Technical Research

Identify 3-5 realistic candidates. Compare: docs quality, maintenance, stack fit, tradeoffs that would change the choice. Prefer options that fit Spring Boot 4 / Kotlin / the existing modules.

#### Codebase Research

Locate relevant code, trace JWT → controller → service → repo / S3 / Gemini with file:line references.

### Phase 3: Synthesize

**Answer first, evidence second:**

```
**Short answer:** [Direct answer in 1-2 sentences]
**Why:** [2-3 sentences supporting reasoning]

**Recommendation:** [What I'd choose and why]
**Alternatives considered:**
- [Option B]: [What it does better / what it lacks]

**What would change my recommendation:**
- [Condition]

**Couldn't determine:**
- [Gaps]
```

### Phase 4: Document

Save to `docs/research/YYYY-MM-DD-description.md`:

```markdown
---
date: YYYY-MM-DD
scope: [market|technical|codebase|mixed]
question: '[Original question]'
status: complete
decision: '[Recommendation]'
---

# Research: [Question Title]

## Short Answer

## Findings

### [Sub-question 1]

### [Sub-question 2]

## Recommendation

## Gaps

## Sources
```

## Guidelines

1. **Answer first** — lead with the answer, not the process.
2. **Be opinionated** — pick the best option and say why. "It depends" is not helpful.
3. **Cite everything** — URLs or file:line references for every claim.
4. **Stay focused** — answer one question well, not five shallowly.
5. **HARD BOUNDARY — No implementation** — produces a RESEARCH DOCUMENT, never code.
