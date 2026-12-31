# Backend Features

This document describes the backend capabilities of the media collection tracker. Requirements may move between **Required** and **Optional features** as provider capabilities and implementation priorities are confirmed.

## Required

### Localization (language)
- The app is by default to be used in polish language, however since this is opensource github repository th english and polish localizaton is going to be needed.

### Connectivity to MAL (My Anime List) REST API

- Connect to the MyAnimeList REST API using configured credentials and documented API limits.
- Synchronize the current/watchlist in the background during application startup.
- Add newly discovered entries to the current/watchlist only.
- Record provider observations separately from manual collection changes.
- Detect metadata changes and expose them for user review without silently overwriting manual edits.
- Surface authentication, network, rate-limit, and provider errors.
- Keep MAL-specific payloads and identifiers isolated from core collection models.
- Keep original MAL-specific (as MAL UI shows) of TV (New), TV (Continuing), ONA, OVA, Movies, Special.
- Preserve the original MyAnimeList categories as displayed in MAL: TV (New), TV (Continuing), ONA, OVA, Movies, and Special.
- Do not add TV continuing series missing from the database to the current watchlist; keep them in a separate list for verification, subject to the start-date condition.

### Nyaa.si searching capabilities

- Search Nyaa.si for matching anime releases or entries.
- Search for new releases of current/watchlist entries during application startup without adding provider results to the collection automatically.
- Support bounded searches and handle provider availability and request failures visibly.
- Normalize relevant search results into provider-specific observations.
- Keep searches isolated from automatic archive or collection changes.
- Preserve source links and identifiers needed for later review.
- Search by alternative titles, merge overlapping results, and remove duplicate entries.
- Avoid assuming search behavior or site availability beyond capabilities confirmed from the provider.

### Recognizing naming patterns

- Parse anime and release names to identify useful naming elements such as series title, season, episode, resolution, release group, and source.
- Prefer normalization that preserves the original name and raw provider data.
- Support multiple naming patterns and document unknown or ambiguous formats.
- Use recognized patterns to improve matching, searching, and duplicate detection without making provider data authoritative over manual values.
- Record low-confidence matches for manual review instead of applying destructive guesses.
- Keep parser behavior deterministic and test representative real-world examples.

## Optional features

### Provider checks and notifications

- Add scheduled provider availability and release checks.
- Check for additional releases of a selected title.
- Highlight current/watchlist entries that received new releases matching their accepted naming pattern.
- Add support for additional streaming or release providers.
- Add notifications for new episodes or supported release observations.
- Add configurable provider timeouts, retry limits, and rate-limit handling.

### Collection and data management

- Add collection import and export.
- Add duplicate detection across alternate titles and identifiers.
- Add title relationship detection and persistence.
- Check whether relationships for an archived series have changed.
- Add provenance and audit history for provider observations and manual edits.
- Add archive-wide, series-wide, and entry-wide manual check jobs.
