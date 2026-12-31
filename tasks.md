# Project tasks

Local source of truth; maintained by Manager using `.github/skills/project-task-management/SKILL.md`.

**Status rule:** agents may mark verified work **Done**. Only explicit user approval permits **Completed**. This file is exempt from backups; record every change with a timestamp and preserve task history.

## Active

- **T-001 — Record schema answers and deferred decisions** · Done · Next: none; unresolved product choices are tracked below.
  - History: Created — Ready [2026-12-18 21:17 UTC+01:00] → User answers documented; remaining choices split into planned tasks — Done [2026-12-18 22:20 UTC+01:00] → MAL field freshness clarified [2026-12-18 22:22 UTC+01:00]
- **T-012 — Prototype the main screen** · Done · Next: user review; persistent application remains covered by T-008.
  - History: Created — In progress; standalone prototype selected [2026-12-22 15:31 UTC+01:00] → Independently verified — Done [2026-12-22 15:54 UTC+01:00]
- **T-013 — Synchronize shared files to main and relocate schema draft** · Done · Next: user review.
  - History: Created — In progress [2026-12-27 19:01 UTC+01:00] → Independent local verification passed — Done [2026-12-27 19:59 UTC+01:00]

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
- **T-009 — Add background MAL current-list synchronization** · In progress · Next: replace interim JSON staging with persistence and reconciliation, then trigger the bounded sync on app startup.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00] → User requested implementation of MAL client and calendar-aware season fallback [2026-12-18 22:39 UTC+01:00] → In progress [2026-12-18 22:39 UTC+01:00] → MAL client foundation verified by Tester; persistence, reconciliation, and startup trigger remain [2026-12-18 22:53 UTC+01:00] → Root `.env` loading/header use and live MAL connection verified; Tester full suite passed [2026-12-18 23:38 UTC+01:00] → Interim fetch-to-JSON staging requested [2026-12-31 00:18 UTC+01:00] → Tester found season-boundary consistency defect; fix requested [2026-12-31 00:46 UTC+01:00] → Developer aligned fetched data with snapshot season; retest pending [2026-12-31 00:51 UTC+01:00] → Interim JSON staging independently verified; persistence, reconciliation, and startup trigger still remain [2026-12-31 00:56 UTC+01:00]
- **T-010 — Add manual archive synchronization** · Planned · Next: allow checks for all archived entries, one series, or one entry; never run this check automatically.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]
- **T-011 — Research future Polish streaming availability sources** · Planned · Next: verify supported data sources and terms before selecting any provider integration.
  - History: Created — Planned [2026-12-18 22:20 UTC+01:00]

## Completed (user-approved)
