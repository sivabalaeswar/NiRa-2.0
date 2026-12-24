# NiRa Avatar UI Milestone — Pre-Implementation Checkpoint

Date: 2026-12-04
Branch: nira/independent-app-foundation
Purpose: checkpoint before starting the first in-app NiRa avatar UI milestone.

## Locked product decisions
- NiRa remains an independent Android application. Do not modify main or merge the draft PR.
- Approved character visual reference: user-approved NiRa multi-look image in the conversation.
- Character: original adult female virtual companion, visually 22–25.
- One consistent face/body identity across four clothing modes: Traditional (maroon saree), Casual (light hoodie + jeans), Modern (black jacket + trousers), Intimacy (elegant, fully clothed, non-explicit romantic styling).
- Natural, balanced body proportions.
- Facial animation targets: idle, blink, smile, thinking, surprised, sad, angry, wink; speech visemes A/E/I/O/U/FV/L/MBP/REST.
- Body/gesture targets later: listening, speaking, explain/present, point, open palm, OK, thumbs-up, wave, heart, walk.
- Detailed specification: docs/AVATAR/NIRA_3D_AVATAR_SPEC.md

## User's current implementation request
- Add a NiRa avatar presentation to the existing Android app UI and make the app load/show the avatar.
- Add/adjust the UI first and build a debug APK for device testing.
- Use the engineering structure/architecture patterns from the Your Friend app as a reference, but preserve NiRa's independent identity, package, UI, branding, character and feature decisions. Do not copy its product UI or brand assets.
- Work in a small, verifiable milestone; commit source and verify CI/build before claiming the APK is ready.

## Pre-existing foundation (last verified)
- App module: nira-app/
- Application ID: com.nira.app
- Java 17, compile/target SDK 35, min SDK 26.
- MainActivity: nira-app/src/main/java/com/nira/app/MainActivity.java
- Manifest: nira-app/src/main/AndroidManifest.xml
- Last previously verified base build was commit 6398756c77e920341ae4f05a50179fd85f78d910 (this predates avatar spec/checkpoint commits).
- API key storage uses Android Keystore-backed encryption.
- Local SQLite memory store exists; DB encryption remains a production hardening task.
- Existing CI: .github/workflows/nira-verify.yml

## Implementation guardrails
- Before editing, inspect the current app structure and exact upstream reference source/license.
- Reuse only suitable engineering patterns, not upstream branding, UI, icons, names, app identity or copyrighted visual assets.
- Keep existing provider/API/memory behavior intact.
- Keyboard/composer must remain visible when keyboard opens (adjustResize); no bottom navigation. Hamburger sidebar is the agreed direction.
- First UI milestone may provide a clearly labeled avatar placeholder/preview if a production GLB is not yet available. Never claim a generated concept image is a rigged 3D GLB.
- A real GLB requires a production mesh, rig, materials, blend shapes and animation clips. Do not fabricate or rename an image as GLB.
- Test app launch, existing chat/API settings and memory flows, plus build/CI.
- Report exact commit, workflow status, APK artifact and known limitations.

## Immediate next work
1. Inspect repository files and upstream Your Friend structure/license.
2. Choose a minimal NiRa-owned avatar runtime integration path compatible with current app.
3. Implement UI integration and placeholder/preview asset honestly labeled if GLB is not yet built.
4. Run tests and CI; commit only verified changes.
