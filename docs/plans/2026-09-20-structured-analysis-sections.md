---
date: 2026-09-20
feature: Structured AI analysis sections
status: draft
---

# Plan: Structured AI analysis sections

## Goal

Make Gemini return cooking feedback as a fixed set of categories (technique, safety, quality, next steps) and expose those as typed fields on `GET /media` and `GET /media/{id}` so the frontend can render one component per section.

## Architecture Gate

`stack.md` TBD items (CI, deploy, Testcontainers, global OpenAPI `bearerAuth`) are not required. No halt.

## Acceptance Criteria

1. Every successful analysis persists four category texts: technique, safety, quality, next steps.
2. `MediaResponse` includes `sections: List<AnalysisSectionResponse>` with a stable `category` enum the frontend can switch/map on.
3. Existing `advice: String?` stays. It becomes a short overview (2–3 sentences), not the full essay.
4. Gemini is instructed to put category content **only** in the matching JSON field. No numbered markdown headings inside a single blob.
5. Empty categories are omitted from `sections` so the frontend does not render blank cards.
6. Rows that only have legacy `feedback_text` still return that string as `advice` and an empty `sections` list.
7. Re-analyze clears section columns along with `feedback_text`.
8. Parse failures keep today’s fallback: `advice` gets the raw model text, `sections` is empty, status still completes when Chef can save.

## Existing Patterns to Follow

- Gemini prompt + JSON parse: `panpal-service-ng/src/main/kotlin/service/ai/CookingAnalysisService.kt:24` (`COOKING_ANALYSIS_PROMPT`) and `:101` (`parseGeminiResponse`).
- Persist analysis onto `media`: `panpal-service-ng/src/main/kotlin/service/ChefService.kt:37`.
- Entity → API: `panpal-service-ng/src/main/kotlin/mapping/MediaMapping.kt:15` (`advice = feedbackText`).
- Public media DTO: `panpal-contract-ng/src/main/kotlin/dto/response/media/MediaResponse.kt:32`.
- AI parse DTO: `panpal-contract-ng/src/main/kotlin/dto/response/ai/CookingAnalysisResponse.kt:6`.
- Shared enums at `dto.*`: `panpal-contract-ng/src/main/kotlin/dto/MediaType.kt`, `dto/ProcessingStatusType.kt`.
- Flyway naming: `panpal-service-ng/src/main/resources/db/migration/V2.0.0.002__media_table.sql`.
- Gemini unit tests: `panpal-service-ng/src/test/kotlin/com/panpal/service/service/CookingAnalysisServiceTest.kt`.
- Test double: `panpal-service-ng/src/test/kotlin/com/panpal/service/config/TestAiConfig.kt:23`.
- Controller assertions via `BaseTest.saveTestMedia`: `panpal-service-ng/src/test/kotlin/com/panpal/service/rest/MediaControllerTest.kt:74`.

## Why not prompt-only

The prompt already lists Technique / Safety / Quality, but the schema is one `feedback` string. Gemini sometimes writes a wall of text and sometimes invents markdown headings. The frontend cannot reliably split that. Structured JSON fields are the contract; the prompt only enforces them.

## API shape (frontend mapping)

Keep `advice` for a headline/overview. Add a list the frontend can `.map()`:

```json
{
  "advice": "The toast is charred and inedible. Heat control and timing are the main issues.",
  "sections": [
    { "category": "TECHNIQUE", "text": "The bread was left too long or on too high a setting..." },
    { "category": "SAFETY", "text": "Heavy charring and smoke are a fire risk. Stay near the toaster..." },
    { "category": "QUALITY", "text": "The toast is brittle, bitter, and past a usable crust..." },
    { "category": "NEXT_STEPS", "text": "Start on a lower setting and watch for a light golden-brown color..." }
  ]
}
```

Frontend usage:

```ts
sections.map((section) => {
  switch (section.category) {
    case "TECHNIQUE": return <TechniqueCard text={section.text} />
    case "SAFETY": return <SafetyCard text={section.text} />
    case "QUALITY": return <QualityCard text={section.text} />
    case "NEXT_STEPS": return <NextStepsCard text={section.text} />
  }
})
```

Stable section order: `TECHNIQUE`, `SAFETY`, `QUALITY`, `NEXT_STEPS`.

Do **not** replace `advice` with an object in this change. That would break current FE string binding. Additive `sections` is enough.

## Gemini JSON (internal)

`CookingAnalysisResponse` becomes:

```json
{
  "dishTitle": "Burnt Toast",
  "score": 2,
  "isDangerous": true,
  "overview": "Short 2-3 sentence summary. No numbered headings.",
  "technique": "What went wrong or right with method, heat, timing.",
  "safety": "Hazards in assistive language. No medical certainty.",
  "quality": "Doneness, texture, flavor, presentation.",
  "nextSteps": "Concrete changes for next time."
}
```

Remove the single `feedback` field from this DTO. `overview` maps to `media.feedback_text` / `MediaResponse.advice`.

Prompt rules to add:

- Respond only with that JSON object (already required).
- Each category is plain prose in its own field. Do not nest numbered `1. **Technique**` markdown in `overview`.
- If a category does not apply, use `""`.
- Safety copy is assistive, not authoritative (matches `code-style` / `service-layer`).
- Keep `generationConfig.responseMimeType = application/json`. Do not add a Gemini `responseSchema` in this change (YAGNI; the Kotlin DTO is the contract).

Fallback in `parseGeminiResponse` (`CookingAnalysisService.kt:117`): on parse failure, set `overview` to the raw text and empty strings for the four categories.

## Persistence

Four nullable TEXT columns, same style as `feedback_text`. No JSONB / Hibernate JSON type.

| Column | Source |
| --- | --- |
| `feedback_text` | `overview` (unchanged column; new meaning is short summary) |
| `feedback_technique` | `technique` |
| `feedback_safety` | `safety` |
| `feedback_quality` | `quality` |
| `feedback_next_steps` | `nextSteps` |

Existing rows keep their long `feedback_text` and null section columns. Mapping then returns `advice = feedbackText` and `sections = []`.

## Implementation Phases

### Phase 1: Contract types

**Files:**

- `panpal-contract-ng/src/main/kotlin/dto/AnalysisSectionType.kt` — create — enum `TECHNIQUE`, `SAFETY`, `QUALITY`, `NEXT_STEPS`.
- `panpal-contract-ng/src/main/kotlin/dto/response/media/AnalysisSectionResponse.kt` — create — `category: AnalysisSectionType`, `text: String`.
- `panpal-contract-ng/src/main/kotlin/dto/response/media/MediaResponse.kt` — modify — add `sections: List<AnalysisSectionResponse>` (empty list when none).
- `panpal-contract-ng/src/main/kotlin/dto/response/ai/CookingAnalysisResponse.kt` — modify — replace `feedback` with `overview`, `technique`, `safety`, `quality`, `nextSteps`.

**Steps:**

1. Add the enum and section DTO under `dto.*` / `dto.response.media` (no `com.panpal` prefix).
2. Add `sections` to `MediaResponse` after `advice`.
3. Rename AI parse fields as above. All four category strings are required on the parse DTO so Jackson fails closed into the existing fallback.

**Verification:**

- `./gradlew :panpal-contract-ng:compileKotlin`

### Phase 2: Schema and entity

**Files:**

- `panpal-service-ng/src/main/resources/db/migration/V2.0.0.003__media_feedback_sections.sql` — create.
- `panpal-service-ng/src/main/kotlin/domain/MediaEntity.kt` — modify — four nullable `String?` fields.

**Steps:**

1. Migration:

```sql
ALTER TABLE media
    ADD COLUMN feedback_technique TEXT,
    ADD COLUMN feedback_safety TEXT,
    ADD COLUMN feedback_quality TEXT,
    ADD COLUMN feedback_next_steps TEXT;
```

2. Add matching columns on `MediaEntity` (`feedbackTechnique`, `feedbackSafety`, `feedbackQuality`, `feedbackNextSteps`).

**Verification:**

- App / tests still start against Postgres on `6432` with Flyway + `ddl-auto: validate`.

### Phase 3: Prompt, persist, map

**Files:**

- `panpal-service-ng/src/main/kotlin/service/ai/CookingAnalysisService.kt` — modify — prompt + fallback constructor.
- `panpal-service-ng/src/main/kotlin/service/ChefService.kt` — modify — copy the four fields onto the entity; keep `feedbackText = result.overview`.
- `panpal-service-ng/src/main/kotlin/service/MediaService.kt:54` — modify — `reanalyzeMedia` nulls the four new columns with `feedbackText`.
- `panpal-service-ng/src/main/kotlin/mapping/MediaMapping.kt` — modify — build `sections` from non-blank columns in enum order; `advice` stays `feedbackText`.

**Steps:**

1. Rewrite `COOKING_ANALYSIS_PROMPT` so the JSON example matches `CookingAnalysisResponse`.
2. Update the parse-failure constructor to the new fields.
3. Persist and clear section columns as above.
4. Mapping helper (private in `MediaMapping.kt` or a small extension on `MediaEntity`) that skips blank/null texts.

**Verification:**

- `./gradlew :panpal-service-ng:compileKotlin`

### Phase 4: Tests

**Files:**

- `panpal-service-ng/src/test/kotlin/com/panpal/service/config/TestAiConfig.kt` — modify — populate `overview` + four category strings.
- `panpal-service-ng/src/test/kotlin/com/panpal/service/service/CookingAnalysisServiceTest.kt` — modify — fixtures and assertions for structured fields; add one case that omits empty categories after mapping if tested at service/mapping level.
- `panpal-service-ng/src/test/kotlin/com/panpal/service/BaseTest.kt` — modify — optional `saveTestMedia` params for section texts (defaults null).
- `panpal-service-ng/src/test/kotlin/com/panpal/service/rest/MediaControllerTest.kt` — modify — `GET /media/{id}` on a completed row asserts `advice` plus four `sections` entries and category order; add a legacy-row case (`feedbackText` only) that returns empty `sections`.

**Steps:**

1. Update Gemini fixtures to the new JSON shape.
2. Keep the markdown-fence and parse-failure tests; failure still puts raw text in `overview`.
3. Do not poll `@Async` analysis in `MediaControllerTest`. Completed output is a pre-saved `COMPLETED` row via `saveTestMedia`.
4. Authenticate with `loginAs()` only.

**Verification:**

- `./gradlew :panpal-service-ng:test --tests com.panpal.service.service.CookingAnalysisServiceTest`
- `./gradlew :panpal-service-ng:test --tests com.panpal.service.rest.MediaControllerTest`

## Non-Goals

- Changing score scale, `isDangerous`, or dish title.
- Dynamic / user-defined categories.
- Parsing old `feedback_text` essays into sections.
- Replacing `advice` with an object.
- Gemini `responseSchema`, JSONB, or a new endpoint.
- Frontend implementation (this repo is the API). After publish, FE maps `sections[].category`.

## Risks

- **Gemini still writes a blob into `overview`** — prompt shows four separate fields and forbids numbered headings; tests cover parse of the new shape. Live drift is acceptable: FE can still show `advice`.
- **Contract consumers compile against `CookingAnalysisResponse.feedback`** — that type is the Gemini parse DTO, not the public media payload. Grep callers (`ChefService`, `TestAiConfig`, `CookingAnalysisService`) in the same change.
- **FE still bound to a long `advice` string** — keep the field; new UI uses `sections`. Old UI keeps working.
- **Existing completed rows** — no backfill. `advice` remains the old essay; `sections` is `[]` until re-analyze.

## Open question (does not block)

If you would rather drop `advice` and send only `sections`, say so before `/implement`. Default is additive.
