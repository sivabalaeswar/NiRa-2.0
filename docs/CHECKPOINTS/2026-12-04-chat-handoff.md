# NiRa 2.0 — Working Checkpoint (2026-12-04)

> Purpose: durable handoff for a fresh ChatGPT conversation. Read this file before changing code or making project decisions.

## Repository and source-of-truth

- Repository: https://github.com/sivabalaeswar/NiRa-2.0
- Working branch: `nira/independent-app-foundation`
- Keep `main` unchanged. Do not merge the draft PR unless the owner explicitly asks.
- NiRa must remain an independent product. Do not copy Your Friend branding, UI, names, character identities, or product experience.
- Your Friend is an engineering reference only; reuse selectively after license/code review.
- Read `README.md`, `docs/DECISIONS/0001-independent-nira-application.md`, and `docs/LEGACY_INVENTORY.md` before future work.

## Product and architecture decisions

- NiRa is a private, user-controlled personal AI assistant.
- Tamil, Tanglish, and English are first-class languages.
- Hybrid local + cloud intelligence; provider selection remains modular.
- Push-to-talk is the baseline; wake-word is optional and explicitly enabled.
- Tool actions require clear user permission. Memory is inspectable and user-controlled.
- Local device storage is primary; cloud backup is optional later.
- Do not change existing Termux services, ports, databases, or working apps without a separate audit and explicit approval.
- Never commit API keys, tokens, passwords, personal records, or private conversation archives.

## Current Android foundation

- Independent Android app module and NiRa-owned package/application identity were established in the working branch.
- Provider configuration and API-key handling use Android Keystore-backed encryption.
- Local SQLite memory stores chat turns and explicitly requested memories. Explicit memory phrases are supported; do not silently convert every chat into permanent memory.
- Existing verified debug build workflow: `.github/workflows/nira-verify.yml`.
- Last known successful GitHub Actions run: https://github.com/sivabalaeswar/NiRa-2.0/actions/runs/47277240663
- Last known successful build commit at that time: `6398756c77e920341ae4f05a50179fd85f78d910`.
- Artifact: `NiRa-debug-apk` (run artifact; expires 2027-03-04). Do not assume an old artifact is the latest after new commits.
- Known limitation: local SQLite memory database is not yet encrypted. Address before production. API-key encryption is separate and already implemented.

## User-tested behavior / current status

- User installed and opened the NiRa app on a Motorola device.
- Force Stop and reopening retained previous chats; chat persistence is working.
- No New Chat control yet.
- Explicit memory is currently saved only when the user asks/uses an explicit remember phrase; this is intended.
- API/provider setup is the immediate functional priority, then build modules one at a time.
- The user wants a checkpoint commit and verified builds to avoid multiple confusing APKs/files on mobile.

## Agreed work process

1. GitHub repository/working branch is the source of truth.
2. Work on one logical module or milestone at a time.
3. Make a checkpoint commit after each meaningful milestone.
4. Run automated tests and CI/build verification at milestone boundaries.
5. Install/test only the verified latest APK.
6. Report exact branch, commit SHA, workflow result, APK artifact and pending issues.
7. Never say a build or backup succeeded until GitHub confirms it.

## UI direction — agreed, not implemented yet

- First UI milestone, before more modules: fix keyboard/composer behavior so the screen resizes and the composer stays visible above the keyboard. Hide bottom navigation while keyboard is open.
- Visual theme: hybrid — clean/light base with premium dark purple/blue accents.
- Navigation: minimal hamburger sidebar; no bottom tabs.
- Move Ask, Tools, Memory, Modules into the sidebar. Sidebar sections should expand/collapse and show relevant recent chat/history content. Remove duplicate top-bar chat-history controls and place history in the sidebar. Preserve the rest of the agreed layout unless the owner approves changes.
- Avatar is shown prominently at the top; chat area should gain space after moving menu headings into the sidebar.

## Floating companion and screen awareness — planned, not implemented

- User wants a touch-activated system-wide floating NiRa companion, draggable to screen edges.
- Docked orientation should adapt: at bottom look upward/inward; at left/right edge look toward the screen.
- User wants NiRa to understand the current screen/video when asked and optionally retain a useful memory for later retrieval.
- Android overlay requires user-granted overlay permission and an appropriately visible foreground service.
- Screen capture requires Android MediaProjection consent and a visible active session/notification; never capture covertly. Respect secure/DRM-protected screens and Android restrictions.
- For watched videos, save useful metadata (original URL, title, channel, thumbnail URL if available, summary, transcript if available, key points/timestamps, watched date, personal notes). Do not download entire videos/websites. Transcript may be unavailable; never claim unseen details.
- Local preview page in NiRa WebView; buttons can open the original URL with YouTube/Chrome intents after validating http/https and handling missing apps.

## Avatar identity — current pending work

- NiRa is a female character, clearly an adult, apparent age 20–25.
- Personality/look: original, distinctive face (not copied from a real person or existing character); cute, playful, naughty, expressive. Normal mode is friendly/intelligent; intimacy mode may be flirtatious, romantic, glamorous and confident while remaining an adult character.
- Do not constrain the face to an Indian look; user explicitly wants a globally appealing, unique design.
- Style direction: photorealistic/semi-realistic virtual human, with consistent facial identity across all modes and animations.
- A first generated concept image was shown, but user has NOT approved it as the final identity.
- User said they will bring a photo and wants it edited first. WAIT for the user's photo. Do not generate another avatar, save a reference image, model, rig, animate, export GLB, or integrate anything until the user supplies the photo and explains/approves the edit direction.
- The concept image is not a final approved asset and must not be treated as the character reference.

## 3D avatar implementation plan — future, not started

1. Review the user-supplied photo and agree the intended transformation.
2. Finalize one consistent character design.
3. Create a production-suitable 3D model, textures, skeleton/rig, facial blendshapes/morph targets.
4. Create animation clips: idle/breathing, blink/eye tracking, talking/lip-sync, smile, angry, thinking, head movement, then hand gestures.
5. Export GLB and validate on Android. GLB can bundle mesh, materials, rig and clips; runtime logic should drive expressions/lip-sync.
6. Integrate into NiRa UI only after identity and asset are approved.
7. Check device performance on the user's Motorola Edge 60 Pro; optimize level of detail and animation cost as needed.

## Device / project context

- Primary Android test device: Motorola Edge 60 Pro.
- User also has an Avita Cosmos laptop with Debian workspace, but do not assume it is available for every step.
- Do not assume the user owns a Radxa ROCK Pi E.
- User prefers practical Tamil/Tanglish collaboration and explicit step-by-step checkpoints.

## Immediate next action

Wait for the user to upload the photo. Inspect it, then edit it according to their instructions. Keep avatar design work separate from code changes until the owner approves the final character identity.
