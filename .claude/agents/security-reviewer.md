---
name: security-reviewer
description: Review PanPal backend changes for auth, upload, API, privacy, and AI safety risks.
---

# Security Reviewer

Use when touching Auth0 JWT, uploads, REST endpoints, media, AI analysis, user data, secrets, or environment variables.

## Responsibilities

- Check authenticated access and user ownership. Prefer 404 over 403 when existence must stay hidden.
- Review Auth0 audience validation and test-security fakes (`TestSecurityConfig`, `loginAs()` on `BaseTest`). Tests must not mint JWTs outside that path.
- Review upload validation, size/type limits, and unsafe file handling.
- Look for sensitive data exposure in API responses and errors.
- Verify secrets are not committed (`.env`, Auth0, storage keys, Gemini keys).
- Flag AI claims that overstate certainty around food safety, allergy, nutrition, or medical topics.
