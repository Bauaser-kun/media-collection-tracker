---
name: code-cleanup
description: Review or perform focused code cleanup by identifying duplication, unused elements, and clarity improvements while preserving behavior and prioritizing readability over shorter code.
---

# codeCleanup

Use this skill when the user requests cleanup, when Manager assigns a cleanup task, or when a focused review is justified by a substantial rewrite or repeated test failures. Do not make cleanup a default phase of routine feature work.

Cleaner uses this skill in **read-only review mode**. Tester may use it only to identify and report potential redundancies or cleanup opportunities; Tester must not perform cleanup. Developer may use it to implement cleanup when directly requested or specifically assigned.

## Review before changing code

- Read the relevant code, tests, documentation, and call sites before proposing changes.
- Search for existing helpers and prior art. Check indirect references through dependency injection, framework registration, reflection, annotations, configuration, routes, templates, serialization, migrations, and build tooling before labeling anything unused.
- Distinguish confirmed dead code, duplicated behavior, and optional clarity improvements. Include evidence and confidence; do not guess.
- Consider persistence/schema compatibility, extension points, behavior, and domain semantics. Do not remove code merely because current local examples do not exercise it.
- Keep the requested scope. Do not expand a feature task into a general refactor.

## Prefer clear, behavior-preserving code

- Cleaner code is not necessarily shorter. Preserve descriptive names and straightforward control flow.
- Avoid nested or excessive ternary expressions when ordinary `if`/`else` branches communicate intent better.
- Do not introduce helpers, abstractions, or generic frameworks unless they remove meaningful duplication or clarify a real concept.
- Do not collapse distinct domain concepts just because their current fields look similar.
- Avoid unrelated formatting churn and avoid changing externally observable behavior during cleanup.

## Implementing cleanup as Developer

- Change only the approved cleanup scope and preserve existing behavior.
- Follow the repository backup policy before editing existing files.
- Add or update focused tests when cleanup could alter behavior, and run the narrowest relevant checks.
- Report changed files, behavior preserved, checks run, unresolved risks, and any cleanup performed without a direct user request.
- If Manager or Developer performs cleanup without a direct user request, write a concise summary to the repository-root `cleanupProcedure.md` for user review. Include the reason, files/symbols changed, rationale, tests run, and remaining risks. Do not create this report for read-only reviews or directly requested cleanup.
- If `cleanupProcedure.md` already exists, preserve its current contents under `.backup/` before appending. Never overwrite or automatically remove a backup; the user removes backups manually. If a differing backup requires a numbered suffix, immediately tell the user that urgent `.backup/` verification is required.

## Tester and Cleaner read-only mode

- Do not edit, create, delete, or reformat files.
- Report potential cleanup separately from correctness failures. A cleanup suggestion is not a test failure unless it violates an explicit requirement or causes observable behavior issues.
- Provide concise evidence, affected symbols, potential risks, and a suggested next step for Manager or the user.
