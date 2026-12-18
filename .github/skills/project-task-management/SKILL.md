---
name: project-task-management
description: Maintain a concise local project task ledger with timestamped status history and user-controlled completion.
---

# Project task management

Use this skill as Manager to create, prioritize, update, and review project tasks in the repository-root `tasks.md`. Keep work management local-first; do not require Jira, Trello, or any online service.

## Task ledger rules

- Treat `tasks.md` as the single source of truth for active and completed project tasks. Read it before adding or updating tasks.
- Keep each task short and actionable: stable ID, concise title, current status, next step or acceptance outcome, and compact change history.
- Create tasks for distinct outcomes with clear deliverables. Do not split a small request into many tasks or create speculative backlog items that the user did not ask for and the project evidence does not justify.
- Use a small status vocabulary: `Proposed`, `Planned`, `Ready`, `In progress`, `Blocked`, `Done`, `Abandoned` and `Completed`.
- **Done** means the agent considers the task work finished; feature implementation tasks should normally have passed Tester verification before Manager marks them Done.
- **Completed** is reserved for explicit user authorization. Never set this status based on Developer/Tester results, implied acceptance, silence, or Manager judgment alone. A direct user instruction to complete a task or explicitly mark its ID(s) Completed is authorization.
- After explicit user approval, Manager may change the status to Completed and move the task into `## Completed (user-approved)`, preserving its history.
- Developers and Testers report task progress to Manager; Manager maintains the ledger so its state remains coherent.
- Keep `tasks.md` readily readable. Do not introduce external board dependencies, custom scripts, or a complicated task schema unless the user asks.

## Timestamped edits

- `tasks.md` is the sole exception to the repository backup-before-edit rule. Never create a backup copy of it, including under `.backup/`.
- Every edit to `tasks.md` must be recorded in the affected task's history with local date, time, and UTC offset, for example `[2026-12-18 21:07 UTC+01:00]`. Include the actual offset at the time of change.
- Append a history event for task creation, status changes, next-step/acceptance changes, or moving a task. Do not erase prior events when updating a task.
- Keep history compact: one short line per change, with status transitions expressed as `In progress → Done`. Do not duplicate long descriptions in the history.
- Never overwrite or delete the ledger as a way to simplify it. User-approved completed tasks may be moved to its completed section; preserve their IDs and history.

## Keep the project relevant

- Review active tasks when the user requests project work and after a task is Done or blocked. Update stale next steps when new decisions supersede them, recording why and when.
- Link task IDs to relevant local requirements or design documents where useful.
- Surface blockers or decisions needing the user's input instead of silently marking tasks Done.
- When reporting to the user, distinguish Done from Completed and point out any explicit approval needed.
