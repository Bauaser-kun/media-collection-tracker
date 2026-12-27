This is also opportunity to me to finaly learn agentic codic so if this thing starts to behave weirdly I will at least see what vibe coding falls off :) So kind of private usage project with AI sandbox. 

# Media Collection Tracker

A personal application for organizing a media collection, starting with anime. The goal is to replace spreadsheet-based tracking with a searchable collection, series relationships, and useful release notifications.

## Project direction

The initial technology direction is Java with Spring Boot, server-rendered pages, and PostgreSQL:

- **Java and Spring Boot** keep the application in one primary language and provide a mature foundation for REST integrations.
- **Thymeleaf** can provide a straightforward web UI without requiring a separate JavaScript application.
- **PostgreSQL** is a good fit for a growing collection and relationships between titles, entries, and services. The expected volume does not require a more complex database.

This is a proposed starting point, not an implemented or finalized architecture. Confirm choices and provider capabilities before building integrations.

## Intended capabilities

- Track titles and collection details, including relationships such as sequel, prequel, and spin-off.
- Import an initial collection of more than 1,000 entries and support ongoing additions and edits.
- Integrate with available REST APIs to find release information and, where supported, notify about new episodes on services such as Netflix, ADN, and HBO Max.
- Keep provider-specific behavior isolated so unavailable APIs or changing service coverage do not compromise collection management.

## Design documents

- [Visual design](docs/visual-design.md) defines the required and optional presentation and interaction requirements.
- [Backend features](docs/backend-features.md) defines the required integrations and optional backend capabilities.

## Getting started

Open `index.html` directly in a modern browser to try the standalone main-screen prototype. No installation or server is required. It starts in Polish; use the header to switch to English.

The example entries are fictional and all changes are **in memory only**: refreshing or closing the tab resets them. Add a title to the undecided list, edit displayed fields, drag rows between sections or use the “Move to” selector, and manually archive or restore entries. Drop a row on an undecided season group to assign that season, including when moving between seasons. Moving either into or out of the untranslated list sets the decision to `TAK` (YES) and the group to `self`. The three numbered series columns are free-text placeholders until their meaning is defined. Archiving and choosing `4ep` are never automatic.

This is not a Spring Boot application and has no database, saved data, real provider integration, synchronization, or release checks. The archive display is only a temporary way to inspect and restore archived prototype entries, not the planned archive screen. The edit popup and other unfinished design items are not implemented.

To run the focused model tests, if Node.js is installed: `node --test tests/prototype-model.test.js`.

Before building the planned backend, select a supported Java LTS version, Spring Boot version, database setup, and notification mechanism. Keep provider credentials out of source control and document any manual setup required for local development.

## Working with coding agents

See [`.github/copilot-instructions.md`](.github/copilot-instructions.md) for shared project context, implementation guidelines, and the required backup policy.

The VS Code agent profiles in [`.github/agents/`](.github/agents/) define the Developer → Tester workflow coordinated by Manager, with Cleaner available for optional read-only cleanup reviews. Development-only skills in [`.github/skills/`](.github/skills/) guide collection imports, scheduled provider checks, code cleanup, and local task management; they are not application features and do not add AI to the running application.

See the [database schema draft](docs/database-schema-draft.md) and its companion [PostgreSQL DDL draft](src/main/resources/db/design/database-schema-draft.sql). These are design artifacts, not production migrations.

Project work is tracked locally in [`tasks.md`](tasks.md). Agents may mark verified work **Done**, but **Completed** requires explicit user approval.

## Shared-file synchronization

Pushes to non-main branches sync changed files under `.github/`, root `README.md`, `tasks.md`, and `.gitignore`, plus `docs/backend-features.md`, `docs/visual-design.md`, `docs/database-schema-draft.md`, the old `docs/database-schema-draft.sql` location, and `src/main/resources/db/design/database-schema-draft.sql` to `main`, including deletions. When the README or schema document changes, SQL companions present in the source commit are backfilled only if missing and never previously present on `main`, and if their latest sync did not delete them. Existing SQL is not replaced unless it changed in the push. An explicit later addition can restore a deleted companion. A new branch is compared with its merge base with `main`. Other paths are not synced. Main-branch pushes need no sync.

The workflow records source ancestry and path hashes in sync commit messages, including empty-tree-change commits when needed. This preserves ordering evidence if a source branch is deleted and pruned; snapshot size grows with the source history outside `main`. A late event cannot overwrite a path already synchronized from a descendant commit; independent paths can still arrive later. Concurrent runs retry against the latest `main`. Changes from unrelated branches have no intrinsic ordering and the last successfully processed change wins. A branch recreated from current `main` can sync normally; conflicting rewritten histories on the same branch fail closed and need manual reconciliation. Ordering depends on retained main history and successful delivery of runs. Older sync markers without ancestry snapshots cannot establish ordering if their source commits have been pruned. Rewriting main, missing workflow runs, or manual main edits can also defeat ordering or require manual recovery.

The workflow requires Actions write access to contents and a `main` branch that permits the bot to push. Branch protection, workflow-file permission restrictions, unavailable commits, or conflicting file/directory changes can prevent synchronization. Actions-triggered pushes do not normally trigger further workflows. Workflow definitions themselves come from the pushed branch, so only trusted users should be allowed to push branches that can run this write-enabled workflow.
