# Database schema draft

This is a domain and PostgreSQL design draft based on the provided archive and seasonal-watchlist descriptions and the trimmed local samples. It is not a migration to run. Confirm the open questions below before implementing production migrations.

The running application is intended to be ordinary Java/Spring code with database-backed scheduled and manual work. The development skills in `.github/skills/` are instructions for coding agents only; no AI is needed by the application.

## Design principles

- Use generated database IDs. `Indeks` is an alphabetical browsing aid and is not an identity key.
- Separate a series/group from the media entries belonging to it. An entry title may be blank in the source.
- Separate a continuity (the new `Chronologia 1` concept) from an exact sortable position within it (`Chronologia 2`).
- Store typed relationships separately from chronology: two entries sharing a continuity does not by itself prove a sequel, prequel, or spin-off relationship.
- Keep the legacy chronology strings for review instead of guessing how to translate them.
- Retain rejected seasonal decisions in storage; hide them from the active list by querying their decision/status, not by deleting them.
- Keep local collection ownership, copy format/quality, and changing streaming availability as distinct data.
- Keep any generated in-app alert deduplicated and traceable to the related entries and prior seasonal decision.

## Proposed tables

| Table | Purpose |
|---|---|
| `media_group` | The `Seria`/series grouping, with a generated ID and display name. |
| `media_entry` | One title/season/movie/OVA/etc. within a group; `entry_title` is nullable to preserve blank-title rows. |
| `continuity` | A numbered or named timeline within a group, corresponding to the new `Chronologia 1` usage. |
| `timeline_placement` | Places an entry in a continuity at an exact `NUMERIC` position; optional raw label holds unresolved source notation. |
| `classification`, `entry_classification` | Reusable overlapping format/attribute tags such as TV, movie, special, spin-off, remake, adult, and streaming original. |
| `entry_relationship` | Explicit directed relationships. `source_entry_id` is the entry described by the relation: for example, source `SEQUEL_OF` target means the source is a sequel of the target. |
| `collection_record` | Counts owned versus known total, with an explicit unit so the model can later cover films as well as episodes. |
| `collection_copy` | Storage/copy medium, location, quality, comments, and optional subtitles/dubbing/voice-over facts for a copy. |
| `watch_season` | A season key such as year plus season/cour. |
| `seasonal_watch` | The entry's decision for a season, lifecycle state, selected group, and retained episode-rating tokens. |
| `streaming_provider` | A provider/service registry. |
| `availability_observation` | Append-only provider/region/status observations with source and check time. A failed check is recorded in run history, not as unavailable. |
| `provider_check_run` | Startup, scheduled, and manual run history, including partial/failure results. |
| `user_alert` | Persistent, deduplicated in-app alerts such as a new related entry after a rejected watch decision. For `RELATED_ENTRY_AFTER_REJECTION`, the subject is the newly found entry and the related entry is the rejected original. |
| `import_batch`, `import_source_row` | Optional import staging and provenance so source rows and unresolved mappings can be reviewed without silently discarding data. |

## Source mapping notes

- **Unified archive rows:** map `Seria` to `media_group`, `Tytuł` to `media_entry.entry_title`, the new first chronology value to `continuity`, and the second to exact position. `Mam` / `Z` map to owned / known-total counts. `Dysk`, quality, and comments map to copy details.
- **Legacy anime tabs:** the samples contain different headers and notation, including one chronology column, type-like labels (`m1`, `s1`, `OVA`, `ONA`), unknown values, and strings that combine a branch/season with an episode position. Preserve the original value and require a reviewed mapping; do not treat the whole workbook as one consistent format.
- **Film archive:** it already has separate chronology columns and audio/subtitle flags. Keep the flags optional on copy details so anime rows without them remain valid. The film workbook has not yet been unified; confirm its eventual format before defining a final importer.
- **Seasonal list:** store decisions such as `TAK`, `NIE`, and `4ep` as explicit decision codes, while lifecycle status distinguishes active, watching, and completed entries. Keep the first-three-episode ratings as source tokens rather than requiring numeric interpretation. Keep the chosen translation/release group on the seasonal record.
- **Availability:** record Poland as a region-specific observation. Preserve provider and check time so “available now” can be derived from recent evidence without confusing missing data with unavailability.

## Questions before production migrations

1. What exact codes and display names should continuity numbers have? Can one entry appear in more than one continuity?
2. Are fractional positions always sortable decimal labels, or are there ranges/multi-episode placements that need a richer representation?
3. Should owned counts be tracked once per entry or split by copy/storage location? The draft keeps the aggregate count separate from individual copies.
4. What seasonal year/cour naming and lifecycle statuses should be supported? Is `4ep` a temporary decision that later becomes `TAK`/`NIE`?
5. Which classifications are entry formats versus attributes, and can these be customized?
6. Which provider sources are supported, and what freshness window makes a Polish availability observation “current”?
7. Does an automatic check run once when the application process starts, whenever the UI is opened, or both? How should a check be rate-limited across repeated opens?

## PostgreSQL DDL

See [database-schema-draft.sql](./database-schema-draft.sql) for a non-production DDL sketch of the proposed tables and constraints.
