# Project tasks

Local source of truth; maintained by Manager using `.github/skills/project-task-management/SKILL.md`.

**Status rule:** agents may mark verified work **Done**. Only explicit user approval permits **Completed**. This file is exempt from backups; record every change with a timestamp and preserve task history.
## Total
13 main tasks
5 subtasks

## Active

- **T-013 — Synchronize shared files to main and relocate schema draft** · Done · Next: user review.
  - History: Created — In progress [2026-12-27 19:01 UTC+01:00] → Independent local verification passed — Done [2026-12-27 19:59 UTC+01:00]
- **T-001 — Record schema answers and deferred decisions** · Done · Next: none; unresolved product choices are tracked below.
  - History: Created — Ready [2026-12-18 21:17 UTC+01:00] → User answers documented; remaining choices split into planned tasks — Done [2026-12-18 22:20 UTC+01:00] → MAL field freshness clarified [2026-12-18 22:22 UTC+01:00]
- **T-009 — Add background MAL current-list synchronization** · In progress · Subtasks created: S-009/001–S-009/005 · Next: complete persistence, reconciliation, and bounded startup sync.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00] → In progress [2026-12-18 22:39 UTC+01:00] → Subtasks S-009/001–S-009/005 created; detailed work history moved to subtasks [2026-12-31 13:22 UTC+01:00]
  - **S-009/002 — Verify duplicate prevention when MAL changes a series' season** · Planned · Next: ensure reassigned series are not imported twice.
    - History: Existing edge-case item recorded under T-009 [2026-12-31 13:22 UTC+01:00]
  - **S-009/005 — Persist and reconcile current entries; trigger bounded startup sync** · Planned · Next: implement persistence and reconciliation before startup synchronization.
    - History: Created from T-009 remaining scope [2026-12-31 13:22 UTC+01:00]
  - **S-009/006 - filter pulled json into categories (TV, Continue, OVA, movie, special** - Planned
- **T-012 — Prototype the main screen** · Done · Next: user review; persistent application remains covered by T-008.
  - History: Created — In progress; standalone prototype selected [2026-12-22 15:31 UTC+01:00] → Independently verified — Done [2026-12-22 15:54 UTC+01:00]

## Planned

- **T-002 — Define classifications and color behavior** · Planned · Next: decide format versus overlapping attributes and how mixed classifications appear.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-003 — Define watchlist carry-over and rejection matching** · Planned · Next: specify watched/unwatched state and how related or contradictory archived decisions affect new entries.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-004 — Define MAL change review and manual overrides** · Planned · Next: choose field-level source precedence and whether users review or apply detected changes.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-005 — Finalize data model and database migrations** · Planned · Next: settle T-002 through T-004, then finalize relationships, archive membership, source history, and watch progress.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-006 — Design safe legacy collection imports** · Planned · Next: map the varied anime, film, and seasonal sources with preview and row-level review.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-007 — Build editable archive screen** · Planned · Next: support manual edits and archive actions; hide `NIE` entries by default with an include-rejected control.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-008 — Build current and watchlist screen** · Planned · Next: show the current season plus unwatched/undecided prior entries and allow manual status changes.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-010 — Add manual archive synchronization** · Planned · Next: allow checks for all archived entries, one series, or one entry; never run this check automatically.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-011 — Research future Polish streaming availability sources** · Planned · Next: verify supported data sources and terms before selecting any provider integration.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]


## Completed (user-approved)
- **T-013 — Synchronize shared files to main and relocate schema draft** · Done · Next: user review.
  - History: Created — In progress [2026-12-27 19:01 UTC+01:00] → Independent local verification passed — Done [2026-12-27 19:59 UTC+01:00]

    - **S-009/001 — Fetch current-season data in JSON format** · Done · Next: none; interim snapshot verified.
    - History: Requested [2026-12-31 00:18 UTC+01:00] → Season-boundary consistency defect found; fix requested [2026-12-31 00:46 UTC+01:00] → Snapshot season aligned with fetched data; retest pending [2026-12-31 00:51 UTC+01:00] → Independently verified [2026-12-31 00:56 UTC+01:00]
    - **S-009/003 — Implement MAL client and calendar-aware season resolution** · Done · Next: none; foundation verified.
    - History: Requested [2026-12-18 22:39 UTC+01:00] → In progress [2026-12-18 22:39 UTC+01:00] → MAL client foundation verified; persistence, reconciliation, and startup trigger remain [2026-12-18 22:53 UTC+01:00]
    - **S-009/004 — Configure MAL client and verify live connection** · Done · Next: none; Tester full suite passed.
    - History: Root `.env` loading, API header use, and live MAL connection verified [2026-12-18 23:38 UTC+01:00]