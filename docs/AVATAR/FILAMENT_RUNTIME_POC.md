# Filament Runtime Proof of Concept — Dependency Gate

Date: 2026-12-04

## Decision
Use Google's Filament Android runtime with its glTF loader as the first rendering backend for NiRa's mobile GLB proof of concept.

Official project: https://github.com/google/filament

## Pinned artifacts
All three artifacts must stay on the same release:
- `com.google.android.filament:filament-android:1.56.0`
- `com.google.android.filament:gltfio-android:1.56.0`
- `com.google.android.filament:filament-utils-android:1.56.0`

The version is pinned as a coherent, known Android sample release for the initial dependency-resolution gate. Re-evaluate only after the app build and emulator proof of concept; do not mix Filament artifact versions.

## Current change
The dependencies are added to `nira-app/build.gradle` on the NiRa working branch. No app view or renderer lifecycle code has been added yet.

## Why this is a gate
The first CI run must prove Maven resolution, D8/R8 compatibility, APK packaging and emulator startup with the native Filament libraries. Only after that passes should we add the SurfaceView/ModelViewer integration.

## Next implementation tasks
1. Confirm the dependency-only build and emulator test pass.
2. Add a NiRa-owned Filament avatar view/controller with explicit lifecycle handling.
3. Load a small, original or permissively licensed local GLB test asset.
4. Preserve `CharacterView` as fallback on asset/renderer initialization failure.
5. Add emulator UI smoke coverage for both the fallback and GLB-ready states.
6. Test on Motorola Edge 60 Pro before detailed avatar modelling.

## Constraints
- Min SDK 26, compile/target SDK 35, Java 17.
- No change to chat, provider, memory, keyboard or safe-area behaviour.
- No Your Friend assets or branding.
- Do not claim 3D rendering works until the model is actually visible in emulator and on the target phone.
