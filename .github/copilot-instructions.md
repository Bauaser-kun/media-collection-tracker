# Project instructions

## Product context

This is a personal media collection tracker, initially focused on anime. It should help replace manual Word/Excel tracking and website checks. The anticipated collection starts above 1,000 entries and will grow over time.

Core product concepts include titles, collection metadata, and typed relationships between titles (for example sequel, prequel, or spin-off). Future release notifications may use REST APIs or other supported integrations for streaming and anime services. Do not assume a provider offers a public API, permits a particular integration, or has reliable coverage; verify capabilities and terms before implementing one.

## Technology direction

- Prefer Java and Spring Boot to keep the main application in the language the owner wants to learn and read.
- Prefer server-rendered Thymeleaf pages for a simple UI before introducing a separate JavaScript frontend.
- Prefer PostgreSQL for persistent collection data and relationships. Do not use flat JSON files as the primary store for the growing, editable collection.
- These are project defaults, not a substitute for confirming versions, deployment, and integration choices before implementation.
- The running application must work without AI access. Use deterministic application code for imports, provider checks, scheduled tasks, and notifications; do not make runtime behavior depend on an LLM or coding agent.
- Provider checks may run on application startup, on a schedule, or by explicit user action. Keep them observable, bounded, and independent of the UI request path; confirm the intended meaning of "app open" before implementing it.

## Engineering guidance

- Read existing code and project documentation before making changes; preserve established patterns.
- Keep changes focused, straightforward, and readable. Avoid unnecessary abstractions and dependencies.
- Model title relationships explicitly and preserve their relationship type and direction.
- Keep external service integrations isolated from core collection behavior. Make provider limitations and failures visible rather than silently inventing or dropping release data.
- Never commit credentials, tokens, personal data, or populated local database files. Use environment-based configuration and document safe setup.
- Add focused tests for new behavior and run the narrowest relevant build or test command. Report commands that could not be run.
- Update the README when setup or user-visible behavior changes.
- Do not create agent or skill definitions unless explicitly requested.

## Cleanup reviews

- Cleaner is a read-only reviewer for duplication, unused code, and opportunities to improve clarity. Prefer calling Cleaner when the user asks, or when a substantial multi-file rewrite or a second Tester failure makes a focused review worthwhile. Do not make cleanup review a standard step for every task.
- Developer may use `.github/skills/code-cleanup/SKILL.md` when cleanup is requested or specifically assigned. Tester may report evidence-based cleanup opportunities but must not perform cleanup or edit files.
- Do not equate clean code with shorter code. Preserve readable control flow; avoid nested or excessive ternary expressions when they obscure intent.
- If Manager or Developer performs cleanup without a direct user request, summarize only that cleanup in the root-level `cleanupProcedure.md` for user review. Do not create that file for a read-only review or directly requested cleanup. If it already exists, back it up before appending; never overwrite or automatically remove backups.

## Local task tracking

- Manager owns the local `tasks.md` ledger and should use `.github/skills/project-task-management/SKILL.md` to create, prioritize, update, and review project tasks.
- Keep tasks concise and actionable. Use the local ledger as the source of truth; do not require Jira, Trello, or another online service.
- Agents may mark work **Done** when their implementation and verification are complete. **Completed** is reserved for explicit user approval; never infer approval from a successful test, silence, or a request to implement.
- Record every task change in that task's short history with a date and time including UTC offset. Preserve history when changing status or moving a user-approved task to the completed section.
- `tasks.md` is the only file exempt from the backup-before-edit rule: do not create backups of it. Timestamp every change to it instead. Keep task history in the file; user-approved completed tasks may be moved to its completed section without a backup.

## File backup policy

- Before modifying or appending to an existing file, preserve its current contents under `.backup/`, keeping its path relative to the repository root.
- Never overwrite or delete an existing backup. If the matching backup exists with identical contents, it can be reused. If its contents differ, create another backup with a numbered suffix such as `filename (1).ext`, increasing the number until the name is unused.
- If a numbered conflict backup is needed, immediately tell the user that urgent verification of `.backup/` is required. Do not silently discard or replace either copy.
- `.backup/` is intentionally ignored by Git. Never commit or automatically clean it up; only the user removes backups manually.
- The task-ledger exception applies only to `tasks.md`; all other existing files still require backups before modification.
