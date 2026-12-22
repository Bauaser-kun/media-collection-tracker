# Visual Design

This document describes the application's visual design and user interactions. Requirements may move between **Required** and **Optional features** as the design evolves.

## Required

### Menu Bar (Header)
- language selection 

### Main screen
- All tables/lists should be dragable and change formating if moved to different table/list to new table/list formating. relevant lists all contain fields title, decision and group 
- Contains untranslated table with columns `title`, `translated` and `out of` for each series, button to archive series <-- this section will be only manualy updated. !!! Only decided as `stay/YES` entries will be moved here if entry from this list is moved elswhere it is to be set as `stay\YES` in the decision field and group as `self`.
- Contains a table with columns `title`, `1`, `2`,`3`, `decision` and `group`  button to archive series <-- Entries to this section will be moved manually from other sections
- List for non-series entry containing columns `title`, `decision` and `group` button to archive entry <-- Entries to this secrion will be moved manualy from other sections
- List of undecided entries ny season, contains only title field for now.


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
