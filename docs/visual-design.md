# Visual Design

This document describes the application's visual design and user interactions. Requirements may move between **Required** and **Optional features** as the design evolves.

## Required

### Main screen

- Define the layout and hierarchy of the current/watchlist view.
- Specify title information, collection metadata, search, filters, sorting, and seasonal watch decisions.
- Describe visible states for loading, synchronization progress, provider changes, and provider errors.
- Document how manual edits and provider differences are presented without overwriting user changes.
- When a media group is assigned to an entry for the first time, reduce the entry text size from 24 pt to 12 pt as part of the planned compact layout.
- button for showing list to be verified (TV continuing serise not found in archive)


### To be verified list
- allows to archived series with decision

### Archive screen

- Define the layout and hierarchy of the archive view.
- Specify title information, search, filters, sorting, and rejected-entry visibility.
- Describe manual archive actions and the controls for archive checks at collection, series, or entry scope.
- Document provider observations and source differences independently from manual archive decisions.

### Edit popup

- Define the reusable popup for adding and editing a title or collection entry.
- Specify editable fields, validation, save/cancel behavior, and keyboard and close behavior.
- Describe how manual values and provider-observed values are displayed and resolved.
- Document success, validation, and failure states.

## Optional features

- Add responsive layouts for desktop and smaller screens.
- Add theme selection and accessibility preferences.
- Add configurable columns and saved views.
- Add visual indicators for provider differences and rejected entries.
- Add pagination or infinite scrolling.
- Add keyboard shortcuts.
- Add export, import, and backup dialogs.
- Add a dedicated notification or activity panel.
- Add a language switch for supported UI languages.
