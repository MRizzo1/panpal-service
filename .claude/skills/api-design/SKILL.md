---
name: api-design
description: REST endpoint standards for the PanPal service. Load when writing or modifying controllers, DTOs, validation, or response formatting.
---

# API Design Standards

Follow these rules when creating or modifying REST endpoints.

## Endpoint Structure

- Group by resource. No `/api` prefix. Match existing paths: `/health`, `/auth/me`, `/media`.
- Nested actions as sub-resources: `POST /media/{id}/analyze`.
- Query params for filters; `Pageable` for lists — never return unbounded collections.

## Request Handling

- Validate at the controller (`@Valid` or explicit checks) before the service.
- Auth0 JWT on protected routes. `@SecurityRequirement(name = "bearerAuth")`.
- Distinguish authentication (401) from authorization. For user-owned media, return **404** when the caller must not learn the resource exists.

## Response Format

Success: the DTO from `panpal-contract-ng` (no extra envelope).

Error (via `GlobalExceptionHandler`):

```json
{ "message": "Human-readable description" }
```

Do not invent CRC-style `{ "error": { "code": ... } }` envelopes.

### Status Codes

- `200` — GET, PUT, and current upload (`POST /media/upload` already returns 200)
- `201` — POST that creates a resource (use if introducing a new create that should)
- `204` — DELETE with no body (only if matching an existing delete style)
- `400` — validation / bad input
- `401` — missing or invalid JWT
- `404` — missing or not owned
- `500` — unexpected infrastructure failure

Never return 200 for errors. Never return stack traces.

## OpenAPI

New endpoints need springdoc `@Operation` and `@ApiResponses`. Controllers reference `bearerAuth`. Do not add a global `@OpenAPIDefinition` unless that TBD in `stack.md` is being decided.

## Controller Pattern

1. Validate input → 400
2. Auth is already on the filter chain
3. Call the service
4. Return the DTO

No business rules, transactions, or SDK calls in `rest/`.
