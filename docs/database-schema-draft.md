# Database Schema Draft

This design draft incorporates the user's answers about chronology, storage, seasons, data sources, and check triggers. It is not a production migration. Keep unresolved choices marked as planned in [the task ledger](../tasks.md).

The running application must work without AI. Agents may help develop the software, but imports, MyAnimeList (MAL) synchronization, archive checks, and notifications use deterministic application code.

## Confirmed domain rules

- `Indeks` is an alphabetical browsing aid, not an ID. The application assigns stable IDs.
- A `media_group` (the spreadsheet's `Seria`) contains entries; an entry title can be blank. Users can manually edit archive and current/watchlist data through the UI.
- `Chronologia 1` is an integer identifying a continuity within a series, not an episode order. Each entry belongs to exactly one continuity. If a title seems to fit multiple continuities, the user will choose, duplicate it manually, or decide the overall continuity.
- `Chronologia 2` is an exact decimal position within that continuity. A decimal value sorts immediately before the whole-number episode it predates (for example, `85.2` before `86`). The user decides placement for overlapping stories.
- Typed relationships (sequel, prequel, spin-off, remake, etc.) are separate from continuity and position.
- The `Mam` and `Z` values are separate counts per entry. Store one preferred or vital copy and one storage description; put secondary storage details in the entry comment.
- Seasonal keys use year plus one of `WINTER`, `SPRING`, `SUMMER`, `FALL`, covering January–March, April–June, July–September, and October–December.
- Seasonal decision values are exactly `TAK`, `NIE`, `4ep`, or blank. `4ep` is never set automatically. When adding a related entry, the app may premark `TAK`/`NIE` from archive data under rules to be finalized; absent or contradictory matches default to blank.
- Current/watchlist shows current-season entries plus unwatched/undecided entries from previous seasons. Entries spanning multiple seasons remain visible until the user changes their status. Nothing is automatically archived; archive is a deliberate user action.
- Archive contains all manually archived data, including `NIE` decisions. Rejected entries are hidden from the normal archive overview and can be shown with a checkbox.
- Initial metadata sources are MAL and manual user input. At startup, current/watchlist synchronization runs in the background. It detects changed MAL fields (such as end date, episode count, alternative titles, and relationships), highlights changes, and discovers entries. Archive synchronization is manual and can target all entries, one series, or one entry.
- Reconciliation: a MAL entry absent from current/watchlist is checked against archive data. A related archived `NIE` can seed a new current/watchlist entry with decision `NIE`; otherwise a newly discovered entry is added to current/watchlist with a blank decision. New entries are never automatically archived. No automatic archive occurs for accepted or rejected entries.
- MAL responses and user edits are the current metadata sources. Treat a value as current until a later MAL response or user edit replaces it; no time-based expiry is specified. Preserve source observations and user overrides so changes can be shown rather than silently losing manual edits. New sources may have different payloads; normalize them behind source-specific adapters.

## Two main screens

### Current / watchlist

Show this season and unwatched or undecided entries carried forward from earlier seasons. On every application startup, start a bounded background MAL sync while the user can browse. Show changed fields and highlight new entries. Apply the agreed discovery behavior above; do not move entries into the archive automatically. Exact UI layout and detailed rules for matching related archive entries remain planned.

### Archive

Allow users to browse and manually edit archived entries. Hide `NIE` entries in the default overview, with a checkbox to include them. Archive/MAL checks are user-triggered and can cover the whole archive, a series, or one entry. A check may find new episodes within an existing entry; it must report differences without confusing a failed check with unchanged or unavailable data.

## Proposed tables

| Table | Purpose |
|---|---|
| `media_group` | Series/franchise display name corresponding to `Seria`. |
| `continuity` | Integer chronology identifier within one group; numbers distinguish main, spin-off, and remake continuities. |
| `media_entry` | One media entry with nullable title, exactly one group/continuity, and an exact decimal position. |
| `archive_entry` | Explicit manual archive membership; never created automatically by watching or decision status. |
| `classification`, `entry_classification` | Candidate format and attribute labels; final taxonomy and color rules are planned. |
| `entry_relationship` | Explicit directed relationships, independent of chronology. |
| `collection_record` | Per-entry owned/known counts and one preferred copy/storage description, quality, and comments. |
| `watch_season`, `seasonal_watch` | Season and per-entry decision/group/rating tokens; decision constrained to the four source values. |
| `entry_external_reference`, `entry_source_snapshot` | MAL identifiers and timestamped source payload snapshots for detecting changes and supporting future sources. Exact override/merge policy is planned. |
| `streaming_provider`, `availability_observation` | Separate, region-specific streaming evidence; MAL metadata is not streaming availability. |
| `provider_check_run` | Observable app-start or manual check history, including failures and partial results. |
| `user_alert` | Deduplicated alerts for new entries or changed MAL data. |
| `import_batch`, `import_source_row` | Previewable imports and provenance for unresolved legacy source values. |

## Source mapping

- **Unified archive:** `Seria` → `media_group`; `Tytuł` → nullable entry title; integer `Chronologia 1` → continuity; decimal `Chronologia 2` → exact position; `Mam`/`Z` → per-entry counts; `Dysk`, quality, and comments → preferred copy/storage details.
- **Legacy anime tabs:** headers and chronology vary. Values such as `2.0 EP 086.6`, `m1`, `s1`, `OVA`, `ONA`, and `???` are not safely convertible by guesswork. Preserve raw rows in import staging and request review for ambiguous values.
- **Films:** keep optional subtitles, dubbing, and voice-over facts. The workbook is not yet unified; confirm its later format during import planning.
- **Seasonal Word table:** preserve ratings as text tokens (including the current `+`/`-` ordering convention if retained), decision codes, and selected translation/release group. Repeated plus/minus grading can be simplified if needed; that is not a requirement for the database shape.

## Deferred design question: classifications and colors

“Classification” means labels used to describe an entry in the UI. The distinction to decide is whether a label describes the **format** or an **overlapping attribute**:

- Candidate formats: TV series, one-shot movie, OVA, special, ONA.
- Candidate attributes: spin-off, remake, hentai, streaming-service original.

For example, one entry could be a TV series, a remake, and a streaming original at the same time. Decide which labels are exclusive, which can overlap, whether “one-shot” is a movie format or a separate tag, and how colors should work when several labels apply (one primary color, multiple badges/colors, or another rule). See task T-002.

## Planned schema decisions

- Exact MAL field mapping, change-review/override behavior, and how future source payloads are normalized.
- Watch-progress states needed to identify previous-season unwatched entries.
- Exact rules for deciding which archived relationships may prefill a new entry with `TAK` or `NIE`, including contradictory relationships.
- Final classification vocabulary and color behavior.
- Future streaming-availability sources and their supported Poland coverage; do not assume that a service offers an appropriate API.

See [database-schema-draft.sql](../src/main/resources/db/design/database-schema-draft.sql) for the corresponding non-production PostgreSQL DDL sketch.
