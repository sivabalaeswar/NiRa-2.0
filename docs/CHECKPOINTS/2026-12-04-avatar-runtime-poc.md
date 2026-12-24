# NiRa Avatar Production — Checkpoint 2026-12-04

## Verified starting point
- User confirmed the latest app/CI milestone is done and approved moving to the next step.
- Working branch: `nira/independent-app-foundation`.
- Starting HEAD: `050a81f21db9e17bc03e474084a73a9778a66197`.
- The independent NiRa app and its chat/provider/memory foundations remain the source of truth.
- The latest workflow adds unit-test, APK build, and Android emulator smoke-test stages.
- Do not modify `main`, close/merge the draft PR, or alter the pinned Your Friend submodule.

## Avatar status at checkpoint
- The approved character design is locked in `docs/AVATAR/NIRA_3D_AVATAR_SPEC.md`.
- The current `CharacterView.java` is a procedural 2D preview only.
- No production 3D mesh, rig, facial blend shapes, animation clips, or GLB has been created.
- Outfit controls currently change 2D preview styling; they are not full 3D clothing variants.

## Next milestone selected
**Milestone A — Android 3D runtime proof of concept.**

Before spending effort on a detailed character mesh, prove that the independent NiRa Android app can:
1. initialize a mobile 3D renderer safely;
2. load a small local glTF/GLB asset;
3. display it inside the existing avatar area without breaking chat/composer/safe-area behaviour;
4. release renderer resources correctly on pause/destroy;
5. preserve the existing 2D preview as a safe fallback.

## Guardrails
- First inspect and confirm renderer version/API compatibility with the app's min SDK (26), compile SDK (35), Java 17, and target device (Motorola Edge 60 Pro).
- Use a known permissively licensed test GLB with attribution/license recorded, or create a tiny original test asset. Do not use another app's branding or character assets.
- Keep renderer isolated behind a NiRa-owned view/controller boundary; do not entangle chat/provider/memory code.
- Do not claim a real NiRa character exists until a genuine original GLB with mesh/materials/rig/animations is created and validated.
- Run CI and emulator tests after the runtime proof of concept. Report actual results, not expected results.

## Acceptance criteria
- A local GLB is loaded and visible in the app's avatar region on emulator.
- The app returns to the 2D fallback if the asset or renderer fails.
- No regression in home screen, composer, sidebar, provider settings, or chat.
- Renderer lifecycle cleanup is covered and CI passes.
- User tests the resulting build on Motorola Edge 60 Pro before we proceed to detailed character production.

## Not in this milestone
- Detailed face sculpting, four final outfit meshes, skinning, 15+ blend shapes, visemes, and final animation set. Those follow only after runtime viability is proven.
