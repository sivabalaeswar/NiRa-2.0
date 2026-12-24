# NiRa 2.0 — Integration plan

Status: planning baseline, 2026-12-04. This plan is based on the read-only source audit in SOURCE_AUDIT.md.

## Guiding choice

Do not merge all repositories or copy every feature. Build a NiRa-owned Android application and UI. Audit Your Friend as a candidate source of selectively reusable engineering components after build and source verification; do not inherit its screens, branding or character identities. Use Aadhini-AI as the product architecture reference. Use AaNira as a bridge and user-visible memory reference. Keep NiRa-Android's Freya avatar and Tamil speech prototype as optional legacy assets/adapters.

## Independent NiRa experience

NiRa owns its UI, UX, navigation, app name, package identity, visual language, onboarding and user-facing wording. The Your Friend UI is not a protected product baseline and must not be copied or merely relabelled.

Audit upstream behavior and component boundaries to understand how its chat, provider, memory, voice, character and approval systems work. Reuse only implementation components that are technically separable, license-compatible and covered by NiRa tests. Build NiRa screens independently. Upstream Aiko/Haru characters and branding are not inherited by default; evaluate reusable rendering/animation mechanics separately from artwork and character identity.

## Module ownership

| Module | Owns | Must not own |
|---|---|---|
| app | Android lifecycle, screens, navigation, permissions, notifications | model prompts, memory ranking policy |
| core | conversation orchestration, model routing, task state, cancellation | Android UI or persistent storage implementation |
| personality | identity, language, style, modes and response boundaries | provider credentials or device permissions |
| memory | schemas, promotion rules, retrieval policy, provenance, retention | UI and model-provider implementation |
| voice | STT/TTS abstractions, audio session and wake-word lifecycle | silent microphone activation |
| agents | tool definitions, schema validation, risk classification, approvals, audit | bypassing Android permissions |
| integrations | Termux, local services, external APIs and adapters | hard-coded undocumented endpoints |

## Memory design contract

Adopt the best compatible ideas from the inspected sources:

1. Aadhini taxonomy: Temporary, Permanent and Archive.
2. Your Friend record concepts: category, source, importance, tags, expiry, pinned, usage and timestamps.
3. AaNira UX: every saved item must be visible, editable and individually deletable.
4. NiRa policy: new information starts temporary; promotion requires validation or explicit user request; deletion asks first.
5. Secret filtering before persistence and before logs.
6. Retrieval must explain why a memory was selected.

No old memory database is migrated automatically until schema and export/import tests exist.

## Identity contract

- Keep NiRa identity separate from app character/avatar data.
- Support Tamil, Tanglish and English.
- Preserve conversational continuity and mode state without pretending to have a human inner life.
- Keep normal, work, task, emotional and guardian modes as proposed modes; define exact behavior and boundaries before enabling them.
- NiRa's avatar and animation identity will be a separate product decision. Upstream rendering mechanics may be evaluated independently from upstream characters, artwork and branding; do not silently import Aiko/Haru or Freya as NiRa's identity.

## Tool permission contract

Default to ask-first for all non-read-only actions. No NEVER_ASK / unrestricted autonomous mode in the initial NiRa build. Every tool call must pass:
1. schema validation;
2. capability availability check;
3. risk classification;
4. user approval where non-read-only;
5. Android's own system consent where applicable;
6. redacted audit logging;
7. cancellation and timeout handling.

The model, prompt, web page, imported file or skill cannot grant permissions or change this policy.

## Provider and local service contract

- Cloud and local providers are interchangeable through one provider interface.
- Store credentials only in Android Keystore-backed storage; never in prompts, memory, logs or Git.
- Do not assume the recorded loopback ports are active or expose the same API.
- First document and probe service health endpoints read-only; never send chat/memory writes during contract discovery.
- Keep 8765, 8766, 8768 and 8140 unchanged unless a separately tested migration is approved.

## First vertical slice acceptance criteria

The first runnable NiRa 2.0 build is not considered ready until it can:

- launch the independent NiRa Android UI with NiRa-owned branding and package identity;
- show NiRa identity and greet in the user's selected language;
- send a normal text turn through a configured provider;
- render the response without breaking streaming/chat history;
- save a memory only on explicit request;
- display, edit and delete a memory, with confirmation before deletion;
- operate without any Termux service running;
- keep API keys out of logs, source and exported diagnostics;
- pass unit tests and Android build checks.

## Work order

### A. Verification gates
- Match installed Your Friend APK package/version/signature to a source revision.
- Run upstream Gradle build, unit tests and lint from CI; inspect logs.
- Confirm license/NOTICE handling for any code that may be redistributed.
- Create self-contained archives of the legacy projects.

### B. Contracts before implementation
- Define `ConversationEngine`, `Provider`, `PersonalityProfile`, `MemoryRepository`, `VoiceInput`, `VoiceOutput`, `ToolPolicy`, `ApprovalRequest`, `AuditSink`.
- Add interface tests and fake implementations.
- Document the service API contract from the actual Termux source.

### C. Incremental integration
- Create a NiRa-owned Android app module and development branch; keep the upstream source pinned and untouched.
- Add identity/personality as a separate module.
- Add memory adapter only after schema tests.
- Add local Termux adapter only after endpoint contract verification.
- Add Tamil voice behavior behind existing voice interfaces.
- Design NiRa's own screens and identity; selectively reuse non-visual engine/rendering components only after source and license review.

## Explicit non-goals for the first build

- No Rust rewrite.
- No new OS/kernel layer.
- No automatic migration/deletion of old databases.
- No changes to live Termux services.
- No silent wake-word always-on behavior.
- No broad accessibility/Shizuku automation until per-tool risk and consent behavior is verified.
- No avatar redesign.
