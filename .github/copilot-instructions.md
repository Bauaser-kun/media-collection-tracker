# Project instructions

## Product context

This is a personal media collection tracker, initially focused on anime. It should help replace manual Word/Excel tracking and website checks. The anticipated collection starts above 1,000 entries and will grow over time.

Core product concepts include titles, collection metadata, and typed relationships between titles (for example sequel, prequel, or spin-off). Future release notifications may use REST APIs or other supported integrations for streaming and anime services. Do not assume a provider offers a public API, permits a particular integration, or has reliable coverage; verify capabilities and terms before implementing one.

## Technology direction

- Prefer Java and Spring Boot to keep the main application in the language the owner wants to learn and read.
- Prefer server-rendered Thymeleaf pages for a simple UI before introducing a separate JavaScript frontend.
- Prefer PostgreSQL for persistent collection data and relationships. Do not use flat JSON files as the primary store for the growing, editable collection.
- These are project defaults, not a substitute for confirming versions, deployment, and integration choices before implementation.

## Engineering guidance

- Read existing code and project documentation before making changes; preserve established patterns.
- Keep changes focused, straightforward, and readable. Avoid unnecessary abstractions and dependencies.
- Model title relationships explicitly and preserve their relationship type and direction.
- Keep external service integrations isolated from core collection behavior. Make provider limitations and failures visible rather than silently inventing or dropping release data.
- Never commit credentials, tokens, personal data, or populated local database files. Use environment-based configuration and document safe setup.
- Add focused tests for new behavior and run the narrowest relevant build or test command. Report commands that could not be run.
- Update the README when setup or user-visible behavior changes.
- Do not create agent or skill definitions unless explicitly requested.
