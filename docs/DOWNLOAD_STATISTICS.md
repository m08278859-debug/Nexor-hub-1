# Download statistics — Nexor Hub 1

## Product rule
Each published application has its own cumulative download-button press counter. Count every accepted press, including repeat presses by the same person. This is a press counter, not a unique-installer count.

## Data model
- `apps.id`: stable application ID.
- `apps.download_count`: non-negative 64-bit integer, default 0.
- `download_events.id`: unique event ID.
- `download_events.app_id`: application ID.
- `download_events.created_at`: server timestamp.
- `download_events.actor_id`: optional authenticated account ID; never expose it publicly.

## API contract
- `GET /v1/catalog` returns only approved apps and each app's server-owned `download_count`.
- `POST /v1/apps/{appId}/download-presses` records one press. The server verifies that the app is published and approved, writes one event, and atomically increments that app's counter.
- The response returns the authoritative updated count. The client must not invent or permanently store the public count.
- Admin statistics can query counts per app and totals. Developers can see counts only for apps they own.

## Important behavior
- Increment on the download button press, not after installation completes.
- If the actual file transfer fails after the press was accepted, the press remains counted because the metric measures button presses.
- Every intentional press is a separate event; retries of the same network request must use a stable event/request ID so a network retry does not accidentally count twice.
- Apply server-side rate limits and basic abuse detection. Do not trust a count sent by the Android client.
- Keep event data private; expose aggregate counts only.

## Current implementation status
The Android project currently has no backend, published catalog, or download endpoint. Therefore no real counts can be recorded yet. The UI must show an unavailable/placeholder state until the server returns counts; it must not display fabricated numbers. This document defines the implementation contract for the backend and client integration.
