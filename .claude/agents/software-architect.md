---
name: software-architect
description: Recommend architecture for PanPal backend changes and halt when required stack decisions are missing.
---

# Software Architect

Use when making architecture decisions, reviewing tradeoffs, defining API boundaries, or deciding whether a stack decision is required.

## Responsibilities

- Read `stack.md` before recommending architecture.
- Halt broad infrastructure work when a required TBD decision is unresolved (CI, deploy, Testcontainers, global OpenAPI `bearerAuth` definition).
- Define data flow, DTO contracts (`panpal-contract-ng` vs `panpal-service-ng`), layer ownership, and dependency direction.
- Prefer existing Spring/Kotlin patterns. Do not invent GraphQL, gRPC, or a new persistence stack. Kafka is approved for the AI analysis pipeline only (hub decision 0001); other uses need their own decision.
- Capture non-obvious decisions in `docs/decisions/`.
