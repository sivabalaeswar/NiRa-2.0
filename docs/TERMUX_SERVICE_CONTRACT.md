# NiRa 2.0 — Termux service contract

Status: discovery draft, 2026-12-04. This is deliberately not an implementation-ready API specification.

## Known deployment notes

Earlier project notes recorded these local ports:

| Service label | Recorded port | Current status |
|---|---:|---|
| NiRa Master | 8765 | Not live-verified in this audit |
| Aadhini Core | 8766 | Not live-verified in this audit |
| V3 test runtime | 8768 | Not live-verified in this audit |
| AaNira Android MCP loopback | 8140 | Not live-verified in this audit |

These values are historical notes only. They are not proof that a process is running, that the port is bound, or that the API contract remains unchanged.

## Source inspection result

The accessible Aadhini-AI repository README describes a modular knowledge-base layout with a `backend/` area, but does not identify an executable server entry point or API schema. Its `TERMUX_SETUP.md` describes building an Android APK via Gradle; it is not documentation for the live Termux AI bridge. Guessed paths such as `backend/main.py` and `aadhini-core/main.py` were not present at those paths.

Previously recorded Termux health output included:

```json
{
  "status": "ok",
  "service": "Aadhini AI Bridge",
  "openai_key_configured": true,
  "gemini_key_configured": true,
  "openai_model": "gpt-5",
  "gemini_model": "gemini-2.5-flash"
}
```

This is a historical health response, not a current probe. Historical notes also mention `/health` and `/chat`, but request/response schemas, authentication, streaming behavior, persistence semantics and error codes have not been verified from the actual running server source.

## Required contract before adapter implementation

For each service, inspect the actual entry point, router registration, request models, response models, middleware and storage adapters. Record:

- bind address and port; loopback-only guarantee
- health endpoint and exact response schema
- chat endpoint method, request schema, response schema and streaming protocol
- provider selection and credential ownership
- conversation/session identifiers and history persistence
- memory read/write/list/update/delete endpoints, if any
- authentication or caller authorization
- timeouts, cancellation, retries, rate limits and error format
- logs and secret redaction
- startup command, process lifecycle and recovery behavior

## Safety constraints

- Discovery must remain read-only: no chat submissions, memory mutations, database migrations or service restarts.
- Do not change ports 8765, 8766, 8768 or 8140 during discovery.
- Do not put API keys, tokens, personal data or raw memory dumps in this repository.
- Treat loopback HTTP as a trust boundary. Require caller authentication or a narrowly scoped local pairing mechanism before allowing privileged operations.
- NiRa Android must continue to function when Termux is stopped or unavailable.
- Do not implement an adapter against guessed endpoints or historical notes.

## Exit criteria

This document can be upgraded to a normative API contract only after the exact server source and current runtime behavior are inspected and the schemas are captured with secrets and personal content redacted.
