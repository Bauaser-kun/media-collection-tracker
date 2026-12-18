---
name: collection-import-and-modeling
description: Design and implement safe imports and database changes for the media collection, including legacy spreadsheets, chronology, watch decisions, and collection metadata.
---

# Collection import and data modeling

Use this skill when changing the collection schema, importing or reconciling spreadsheet/Word data, or mapping the archived and seasonal lists into the application.

This is a development-time workflow for coding agents. It must not add AI access, prompts, or model dependencies to the running application.

## Inspect sources safely

- Read the existing schema, documentation, and representative source structure before proposing mappings.
- If the user has supplied `.sample/` files, inspect them locally only when relevant. `.sample/` is private reference material, is ignored by Git, and must never be copied into tracked fixtures, logs, screenshots, generated docs, or commits.
- Treat workbook tabs and Word tables as potentially different formats. Inspect each sheet/table's actual headers and cell types; do not assume one workbook-wide schema.
- Preserve Polish labels and source values accurately, including punctuation, diacritics, whitespace where meaningful, and titles such as `+`, `!!`, or `,`. Do not normalize these into identifiers.
- Ask for clarification when a source value cannot be mapped without inventing meaning.

## Preserve the domain

- A spreadsheet `Indeks` is a browsing aid, not a persistent identifier. Use application-generated IDs; derive a display index if needed.
- Model a series/group separately from its entries. A blank entry title is valid source data, not a reason to drop the row.
- Keep entry format (such as TV, movie, OVA, special, or ONA) distinct from attributes (such as spin-off, remake, hentai, or streaming original). Allow classifications to overlap.
- Store relationships explicitly, with a type and documented direction. Do not infer sequel, prequel, spin-off, or story continuity solely from title text or chronology values.
- Keep a continuity/timeline distinct from position within that continuity. Store sortable fractional episode positions as exact PostgreSQL `NUMERIC`, never binary floating point.
- Treat older chronology encodings as a different source format. Values such as `2.0 EP 086.6`, `m1`, `s1`, `OVA`, `ONA`, and `???` must not be silently parsed into the newer timeline-number/episode-position fields. Preserve raw values in import staging and mark ambiguous rows for review.
- Preserve collection counts (`Mam` / `Z`), copy/storage details, quality, and comments as separate facts. Where the source contains subtitle, dubbing, or voice-over flags, keep them optional and do not fabricate missing values.
- Store seasonal watch decisions even when rejected entries are hidden from the normal current-season view. Keep decisions, episode ratings, and selected translation/release group as distinct data.
- Represent streaming availability as a region-specific observation with provider and checked time. An integration error is not proof that a title is unavailable.

## Implement imports and schema changes safely

- Prefer a preview/validation step and row-level error reporting before applying an import.
- Preserve unrecognized or ambiguous source data in a staging/provenance record until it is explicitly mapped.
- Avoid merging records by title alone. Flag possible duplicates for review unless a stable identity or explicit matching rule exists.
- Make imports repeatable without duplicating already imported rows; use source-row provenance or a reviewed identity mapping, not the alphabetic index.
- Apply database changes using the repository's migration conventions and transactional behavior. Do not edit an already-applied migration to change deployed behavior.
- Keep user collection data and real workbook contents out of source control. Use synthetic, minimal fixtures for automated tests.

## Verify

- Add focused tests for blank titles, punctuation-only titles, exact chronology ordering, both legacy and unified source shapes, ambiguous legacy values, duplicate candidates, rejected-but-retained seasonal decisions, and import repeatability as applicable.
- Verify unknown values are reported rather than silently dropped or guessed.
- Run the narrowest relevant tests and report what was not tested.
