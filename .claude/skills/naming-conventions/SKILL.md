---
name: naming-conventions
description: File, class, Flyway, and test naming conventions for the PanPal service.
stack: kotlin, spring-boot, flyway
loaded_when: Creating or renaming files, classes, migrations, or tests.
---

# Naming Conventions

## Classes

| Kind        | Convention     | Example                     |
| ----------- | -------------- | --------------------------- |
| Controller  | `*Controller`  | `MediaController`           |
| Service     | `*Service`     | `MediaService`              |
| Repository  | `*Repository`  | `MediaRepository`           |
| Entity      | `*Entity`      | `MediaEntity`               |
| Mapping     | `*Mapping`     | `MediaMapping`              |
| Client      | `*Client`      | `MediaClient`               |
| Config      | `*Config`      | `SecurityConfig`            |
| Test        | `*Test`        | `MediaControllerTest`       |

Kotlin files match the class name (`MediaController.kt`).

## Flyway

```text
V{major}.{minor}.{patch}.{seq}__snake_description.sql
```

Example: `V2.0.0.002__media_table.sql`. Description is imperative snake_case. Never rename or edit an applied migration.

## Tests

- Class: `*Test` under `com.panpal.service.*`.
- Use `@Nested` + `@DisplayName` per endpoint or behavior group.
- Method names: backticks describing the behavior (`should return 401 when unauthenticated`).

## Record IDs

```text
TYPE-###-YYYYMMDD-HHMM-developer
```

- `TYPE` is `BUG` or `IMP`.
- `###` is the next ascending numeric ID for that type.
- `developer` is normalized from `git user.name`.
