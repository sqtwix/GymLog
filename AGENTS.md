# GymLog — Agent Instructions

## Project overview

GymLog is a workout planning and tracking application.

- `src/GymLogApp/` — Android client built with Kotlin and Jetpack Compose.
- `src/GymLogCore/` — Java 21 backend built with Spring Boot, Spring Security, Spring Data JPA, and PostgreSQL.
- `src/GymLogCore/src/main/resources/db/migration/` — Flyway database migrations.
- `docker-compose.yml` — local backend and PostgreSQL services.

Read the relevant code and configuration before changing behavior. Treat the checked-in source as authoritative; do not assume earlier chat descriptions still match the implementation.

## General engineering principles

- Keep changes focused on the requested task. Avoid unrelated refactors and new dependencies unless they are needed.
- Prefer simple, readable solutions (KISS) and avoid duplicated logic (DRY).
- Follow the existing architecture and naming/style conventions in the affected module.
- Preserve existing behavior unless the task explicitly changes it.
- Do not add a new architectural layer or pattern just for consistency; use the patterns already present in the relevant feature.
- Do not introduce secrets, credentials, personal data, or machine-specific paths into source control.

## Android client

- Keep UI changes consistent with the existing Jetpack Compose structure, navigation, theme, and resource organization.
- Put user-visible text in Android string resources. Keep supported language variants in sync.
- Reuse the existing color/theme resources instead of adding hard-coded colors for normal UI states.
- When changing API usage, inspect the client repository, request/response models, serialization settings, and error handling together.
- Respect the app's configured minimum Android API level. Avoid APIs that require a higher level unless guarded or replaced with a compatible alternative.
- Keep network and long-running work off the main thread, following the existing coroutine and repository patterns.
- Do not add ViewModels or change navigation architecture unless the task asks for it or the existing design cannot support the requested change.

## Backend and API

- Follow the existing Spring controller → service → repository structure where used.
- Validate request data at the server boundary; client-side validation is for user experience and does not replace server validation.
- Preserve authentication and authorization checks. Never weaken security to make a request succeed.
- When changing an endpoint, DTO, status code, or validation rule, check all affected callers and update the Android client contract as part of the same task when appropriate.
- Keep API responses and error behavior consistent with neighboring endpoints.
- Do not expose password hashes, tokens, secrets, or internal exception details in API responses or logs.

## Database and migrations

- Use Flyway migrations for schema changes; do not rely on Hibernate to create or update production schema.
- Never edit or rename a migration that may already have been applied. Add a new, correctly numbered migration instead.
- Make migrations safe for existing data. Consider defaults, nullability, constraints, indexes, and rollback/redeployment implications.
- Keep entity mappings, repository queries, DTO mapping, and migrations consistent when changing persisted fields.
- Do not delete database volumes or reset data as part of routine development or verification.

## Configuration and Docker

- Keep credentials in an untracked local `.env` file or another deployment secret store. Use `env_example.txt` only for placeholder names and examples.
- Do not print or copy real environment variable values into reports, commits, or logs.
- Check `docker-compose.yml`, the backend configuration, and `env_example.txt` together when changing configuration.
- Prefer non-destructive Docker commands. Do not remove volumes or recreate databases unless the user explicitly requests a reset.

## Verification

- Before changing code, identify the narrowest relevant build or checks from the module's Gradle configuration and scripts.
- After implementation, run relevant checks when feasible. Do not claim a build, test, or runtime check passed unless it was actually run and succeeded.
- If a check cannot be run, say which check was skipped and why.
- Do not add tests unless requested; when tests are requested or needed to verify a change, keep them focused on the behavior being changed.
- Review the final diff for accidental changes, generated files, secrets, and unrelated edits.

## Completion notes

When reporting completed work, briefly state:

1. What changed and where.
2. Which checks were run and their result.
3. Any relevant limitation or follow-up needed to use the change.
