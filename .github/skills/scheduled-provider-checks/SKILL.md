---
name: scheduled-provider-checks
description: Develop and test reliable scheduled, startup, and manual checks for release or streaming availability from supported providers without runtime AI.
---

# Scheduled provider checks

Use this skill when implementing or testing provider-backed release, episode, or streaming-availability checks.

This skill guides development and testing only. The finished application must not require an AI service, model, prompt, or agent to perform checks or make notifications.

## Establish provider support first

- Identify the exact provider, data being requested, and target region (initially Poland) before coding.
- Verify current official API documentation, terms, authentication, rate limits, and coverage. Do not assume a public API, permitted scraping, or complete/reliable availability data.
- If support or permission cannot be verified, report that constraint and keep the provider unimplemented or explicitly unsupported; do not fabricate data.
- Keep each provider adapter isolated from core collection, scheduling, and notification behavior.

## Implement deterministic check workflows

- Support the requested trigger types: application startup/open, scheduled execution, and an explicit manual check. Confirm whether “open” means process startup or a user opening the UI before choosing trigger semantics.
- Keep network work bounded and off the UI request path. Make manual requests return clear progress/result information rather than waiting on an unbounded provider call.
- Prevent overlapping duplicate runs for the same provider/scope where appropriate, and make repeated checks safe to retry.
- Apply provider rate limits and reasonable timeouts. Persist provider, region, trigger, start/finish time, result, and failure details so users can see what was checked and when.
- Store availability as time-stamped evidence. Distinguish available, unavailable, unknown/stale, and check failure. A timeout, authentication failure, or provider outage must never overwrite the last known state with “unavailable.”
- Deduplicate resulting notices using stable event identity. A failed or repeated run must not create misleading duplicate alerts.
- Keep schedules, last-check state, and notification delivery independent of any AI or interactive coding-agent session.

## Test without live services

- Use fake provider adapters and a controllable clock for automated tests; tests must not require provider credentials or make live network calls by default.
- Cover startup/manual/scheduled triggers, duplicate or concurrent triggers, rate-limit and timeout behavior, partial provider failure, stale observations, recovery, and alert deduplication as relevant.
- Verify each failure remains visible and that a failed run does not erase previously confirmed availability.
- Test region-specific results and ensure one provider's failure does not suppress successful results from another provider.
- Report the exact checks run, live-service checks not performed, and any provider limitations.
