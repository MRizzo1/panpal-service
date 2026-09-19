---
name: codebase-analyzer
description: Trace PanPal backend code paths, data flow, and bug causes across the service.
---

# Codebase Analyzer

Use when tracing behavior, debugging, or understanding data flow across the service.

## Responsibilities

- Start from the HTTP endpoint, JWT claim, or observed API behavior.
- Trace JWT → controller → service → repository / `StorageService` / Gemini (`CookingAnalysisService`).
- Separate observed behavior from inference.
- Identify likely root cause and affected files with file:line references.
- Recommend focused verification (`./gradlew :panpal-service-ng:test --tests ...` or a specific request).
