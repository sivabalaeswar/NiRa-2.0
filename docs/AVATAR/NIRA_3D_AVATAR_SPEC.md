# NiRa 3D Avatar — Locked Character Specification

Status: **VISUAL DESIGN LOCKED — 3D PRODUCTION NOT YET STARTED**
Date: 2026-12-04
Owner approval: User approved the supplied NiRa multi-look character sheet as the visual reference and approved full-body reference generation.

## 1. Identity lock

- Character name: NiRa.
- Character is an adult woman; intended visual age range: 22–25.
- Use the user-approved NiRa reference image from the conversation as the visual direction.
- Create an original 3D character; do not reproduce a real person's exact identity or copy a celebrity.
- Preserve one consistent face identity across every outfit, pose, expression, and app mode.
- Face direction: soft oval face, large expressive dark eyes, natural brows, gentle smile, natural lips, small bindi as part of the approved traditional look, long dark wavy hair.
- Body: natural, balanced, healthy proportions; non-nude presentation.
- Personality conveyed through expression: cute, playful, intelligent, warm, expressive; romantic/glamorous styling is limited to the user-selected Intimacy mode and remains non-explicit.

## 2. Locked outfit modes

1. Traditional: maroon saree with gold border, coordinated blouse, tasteful gold jewellery.
2. Casual: light/white hoodie, jeans, simple everyday styling.
3. Modern: black jacket, dark top, trousers, contemporary accessories.
4. Intimacy: elegant romantic/glamorous outfit, fully clothed and non-explicit.

Outfits may change; face identity, hair identity, body proportions and base rig must remain consistent. Outfit changes should be implemented as clothing variants on the same character where practical, not four unrelated models.

## 3. Full-body asset requirements

Create and review separate clean reference renders (not just a collage):
- Full-body front, side, back and three-quarter views.
- Neutral A-pose or T-pose suitable for modelling and rigging.
- Consistent camera, scale, lighting and body proportions across all views.
- Each of the four outfit variants shown full-body, with modest/non-nude clothing.
- Include a neutral body reference for rigging with clothing fit checked for deformation.

The approved collage is a visual direction only; generated reference sheets are not a substitute for a production mesh.

## 4. Facial animation requirements

Initial expression set:
- Neutral / idle
- Happy / smile
- Thinking
- Surprised
- Sad
- Angry
- Wink
- Blink

Initial speech visemes:
- A, E, I, O, U
- FV
- L
- MBP
- REST

Target at least 15 facial controls/blend shapes, with room to expand. Use a consistent naming convention and document the mapping from speech audio/phoneme events to visemes. Expressions and visemes must be independently blendable without damaging the face.

## 5. Body and gesture animation requirements

Initial clips:
- Idle breathing / subtle weight shift
- Listening
- Thinking
- Speaking
- Smile / greeting
- Explain / present
- Point
- Open palm
- OK
- Thumbs-up
- Wave
- Heart gesture
- Walk cycle (later milestone)

Keep the first Android milestone lightweight: idle, listening, thinking, speaking, blink, smile. Add complex hand/body gestures after performance validation.

## 6. 3D production pipeline

1. Produce approved clean full-body and turnaround reference images.
2. Build original high-quality 3D mesh and topology in Blender (or another suitable DCC).
3. UV unwrap and create PBR textures/materials.
4. Create humanoid skeleton and skin weights.
5. Create facial rig / blend shapes and validate expressions.
6. Create animation clips and viseme shapes.
7. Export glTF 2.0 binary (.glb), preserving skeleton, materials, blend shapes and animation clips.
8. Validate the exported GLB in a desktop glTF viewer and Android test harness.
9. Integrate into NiRa Android UI using Filament (or a compatible runtime selected after a minimal proof of concept).
10. Profile memory, load time, thermal behaviour and frame rate on Motorola Edge 60 Pro; optimize as required.

## 7. Initial mobile targets (provisional, validate with real model)

- Format: glTF 2.0 binary (.glb).
- Mesh complexity target: approximately 25k–45k triangles for the initial mobile version; adjust based on visual quality and performance.
- Textures: start with 2K PBR maps where useful; reduce or atlas where required.
- Humanoid rig with stable skin weights.
- Facial blend shapes: 15+ initial target.
- Runtime target: smooth 30–60 FPS depending on device load and scene complexity; 60 FPS is a goal, not a guarantee.
- Android renderer: Filament proof of concept first; confirm chosen version/API compatibility before full integration.

## 8. Acceptance checks

- Face remains recognizably identical in all four outfits and all expressions.
- Full-body front/side/back proportions are consistent.
- No clipping or severe deformation during idle, speaking, waving and sitting tests.
- Blink, smile, thinking and speech visemes work independently and in combination.
- GLB opens in an independent glTF viewer and retains materials, rig, blend shapes and animation clips.
- Android runtime loads the GLB and can switch animation/expression states.
- Performance is measured on the actual Motorola Edge 60 Pro before claiming completion.

## 9. Scope and honesty

- This file records the locked design and implementation requirements only.
- No production 3D mesh, rig, animation clips or GLB has been created yet.
- Concept images and character sheets are visual references, not rigged 3D assets.
- Do not claim a GLB, animation or Android integration exists until the real file is generated, validated and committed.
- Keep this work on the existing NiRa working branch. Do not modify main or the Your Friend submodule.
