# Other Features

This document describes cross-cutting distribution and data-management capabilities. Requirements may move between **Required** and **Optional features** as deployment and backup options are confirmed.

## Required

### Windows distribution package

- Provide a Windows installer or an equivalent supported installation package.
- Make credential setup explicit and allow the MAL client ID to be entered for the current user or for all users, as supported by the chosen installer.
- Store credentials and environment configuration outside source control and outside the collection database.
- Preserve the existing database and user configuration during application upgrades.
- Document a clean-install, upgrade, and uninstall path.
- On uninstall, ask whether local collection data should be preserved or removed.

### Database backup and restore

- Support export of collection data to an external backup file.
- Support import of an exported backup into a fresh installation.
- Validate backup format and version before import.
- Preview import changes and report conflicts or rows that require manual review.
- Keep provider-specific payloads and source observations inside the backup.
- Preserve manual edits and relationships during export and restore.
- Perform database migrations automatically or with clear recovery instructions; never silently discard existing data.

## Optional features

- Add scheduled local database backups with a configurable retention period.
- Add manual backup and restore dialogs with explicit success and recovery status.
- Add encrypted or password-protected backups if the selected file format and key handling are practical.
- Add collection export formats for external analysis, while clearly marking that a plain export may not preserve every source observation or relationship.
- Add optional sync through a user-selected cloud folder or other provider.
- Add an activity log for imports, migrations, provider checks, exports, and restore operations.
- Add diagnostic information that is safe to share and automatically excludes credentials and personal data.
- Add a database health check for migration state, locked files, and storage availability.
- Add a first-run setup assistant for database location, MAL credentials, and optional background synchronization.
- Add a portable or containerized deployment for users who do not want a Windows installer.
- Add settings for backup location and storage limits.
