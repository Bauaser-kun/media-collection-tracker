# Backend Features

This document describes the backend capabilities of the media collection tracker. Requirements may move between **Required** and **Optional features** as provider capabilities and implementation priorities are confirmed.

## Required

### Connectivity to MAL (MyAnimeList) REST API

- Connect to the MyAnimeList REST API using the configured client ID and documented API limits.
- Synchronize the current/watchlist in the background during application startup.
- Add newly discovered entries to the current/watchlist only.
- Record provider observations separately from manual collection changes.
- Detect metadata changes and expose them for user review without silently overwriting manual edits.
- Surface authentication, network, rate-limit, and provider errors.
- Keep MAL-specific payloads and identifiers isolated from core collection models.

### Nyaa.si searching capabilities

- Search Nyaa.si for matching anime releases or entries.
- Support bounded searches and handle provider availability and request failures visibly.
- Normalize relevant search results into provider-specific observations.
- Keep searches isolated from automatic archive or collection changes.
- Preserve source links and identifiers needed for later review.
- Avoid assuming search behavior or site availability beyond capabilities confirmed from the provider.
- Search for new releases of current/watchlist entries during application startup without adding provider results to the collection automatically.
- Search by alternative titles, merge overlapping results, and remove duplicate entries.

### Recognizing naming patterns

- Parse anime and release names to identify useful naming elements such as series title, season, episode, resolution, release group, and source.
- Support multiple naming patterns and documented unknown or ambiguous formats.
- Prefer normalization that preserves the original name and raw provider data.
- Use recognized patterns to improve matching, searching, and duplicate detection without making provider data authoritative over manual values.
- Keep parser behavior deterministic and test representative real-world examples.
- Record low-confidence matches for manual review instead of applying destructive guesses.

## Optional features

- Add scheduled provider availability and release checks.
- Add support for additional streaming or release providers.
- Add notifications for new episodes or supported release observations.
- Add title relationship detection and persistence.
- Add collection import and export.
- Add duplicate detection across alternate titles and identifiers.
- Add provenance and audit history for provider observations and manual edits.
- Add configurable provider timeouts, retry limits, and rate-limit handling.
- Add archive-wide, series-wide, and entry-wide manual check jobs.
- Check for additional releases of a selected title.
- Check whether relationships for an archived series have changed.
- Highlight current/watchlist entries that received new releases matching their accepted naming pattern.
