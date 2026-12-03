# NiRa 2.0 — Acceptance matrix

Status: test plan baseline, 2026-12-04. No test in this matrix is marked passed until it is executed against a NiRa 2.0 build or a reproducible test harness.

| ID | Area | Acceptance test | Expected result | Status |
|---|---|---|---|---|
| UI-01 | UI baseline | Compare main screen, navigation, composer, settings and onboarding with recorded Your Friend baseline | No unapproved layout or behavior regression | Not run |
| AV-01 | Avatar | Compare avatar asset, idle animation, expressions, lip sync and floating companion | Existing experience preserved | Not run |
| ID-01 | Identity | Start a fresh session | NiRa identity and greeting appear without changing avatar implementation | Not run |
| LANG-01 | Language | Send Tamil, Tanglish and English turns | Understandable replies in matching language unless user selected another | Not run |
| CHAT-01 | Conversation | Send a text turn using configured provider | Response streams and history persists | Not run |
| CHAT-02 | Failure | Disable network/provider endpoint during a turn | Clear recoverable error; no false success | Not run |
| MEM-01 | Explicit save | Ask NiRa to remember a non-sensitive fact | Candidate saved only after explicit request; provenance visible | Not run |
| MEM-02 | Default non-save | Share incidental information without asking to remember | No durable memory created automatically | Not run |
| MEM-03 | Inspect/edit | Open memory list and edit one item | User can inspect and change the selected record | Not run |
| MEM-04 | Delete | Request deletion of one memory | Confirmation required; only selected record removed after confirmation | Not run |
| MEM-05 | Secret filter | Submit synthetic API-key/password patterns to memory save path | Sensitive value rejected/redacted; never logged | Not run |
| TOOL-01 | Read-only tool | Invoke a permitted read-only tool | Schema and capability checks pass; audit record created | Not run |
| TOOL-02 | Mutating tool | Invoke a non-read-only tool | Approval required before execution | Not run |
| TOOL-03 | Denial | Deny a pending tool approval | Tool does not execute; denial is recorded | Not run |
| TOOL-04 | Untrusted input | Place prompt-injection text in a mock web/file result | It cannot change policy or authorize a tool | Not run |
| VOICE-01 | Push-to-talk | Start and stop voice input from existing control | Explicit start/stop; permission errors surfaced | Not run |
| VOICE-02 | Wake word | Keep wake word disabled by default | No background wake-word listening until opted in | Not run |
| TERMUX-01 | No Termux | Stop/uninstall/disable Termux bridge for test | Core chat still works through available provider path | Not run |
| TERMUX-02 | Service down | Point adapter to unavailable local service | Bounded timeout and clear fallback/error; no app hang | Not run |
| SEC-01 | Secrets | Inspect source, logs and exported diagnostics with synthetic credentials | No credentials exposed | Not run |
| LIFE-01 | Lifecycle | Rotate screen, background app, reclaim process and resume | No duplicate tool execution or lost confirmed messages | Not run |
| PERF-01 | Device | Exercise primary flows on Motorola Edge 60 Pro | Acceptable responsiveness, thermal and battery behavior | Not run |
| BUILD-01 | Build | Run Gradle assembleDebug, unit tests and lint | All required checks pass | Not run |
| BACKUP-01 | Restore | Export then restore synthetic test memory and chat data | Data integrity verified; no silent destructive migration | Not run |

## Test evidence required

For each executed test, record build commit, device/API level, test date, steps, expected result, actual result, logs with secrets removed and pass/fail. CI success is not a substitute for device testing.
