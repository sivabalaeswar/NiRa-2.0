# NiRa 2.0 — Source audit and integration decision

Audit date: 2026-12-04

This is a read-only source audit. No legacy repository, Termux service, port, database or installed app was modified.

## Revisions inspected

| Source | Branch | Commit |
|---|---|---|
| Your Friend (upstream) | main | `49eec413d55c2c17890e9f5b26fe9929b28c44b3` |
| AaNira | main | `ab4f15c5494bcc8f8d6b225010c56c748ccad881` |
| Aadhini-AI | main | `b5929794c7c06621c68aa930d81859b07ed9f3ac` |
| NiRa-Android | main | `533160889a8adf33694adba030125f0207e3d935` |

## 1. Your Friend — strongest Android foundation candidate

Repository: https://github.com/inmsuvo/your-friend

- Android app, Java 17, AGP-based Gradle build, Gradle wrapper present, minSdk 26, target/compile SDK 35, package `com.suvo.agent`.
- The README describes a layered app: pure-Java core, Android adapters, SQLite/Keystore data, device/tool integrations, voice, character rendering and UI.
- Core contracts include `AgentHost`, `MemoryStore`, `CapabilityProvider`, `Approver`, `Gfx` and `LlmClient`.
- Agent flow is documented as prompt assembly → streaming model call → schema validation → capability check → approval policy → tool execution → audit. Context compaction, loop detection, cancellation and task limits are documented.
- Memory uses SQLite + FTS, categories, source, importance, tags, expiry, pinning, usage tracking, ranking and secret filtering.
- Character layer includes procedural 2D Aiko/Haru, custom character specs, animation, lip sync, floating companion and optional VRM rendering.
- Voice layer supports Android TTS, external voice services, microphone input and optional hands-free mode.
- README reports 36 built-in tools and extensive device features. These are source claims, not independently device-verified by this audit.

### Build and device verification status

The upstream README explicitly says the Gradle/AGP build and real-device run had not yet happened at the inspected revision; its progress file lists compile checks and unit tests but still marks the full Gradle build and device testing pending. Therefore do not treat every feature as production-verified. The user-reported installed APK 0.1.5 has not been matched byte-for-byte or commit-for-commit to this upstream source revision.

### License / attribution

Repository metadata and LICENSE identify Apache-2.0. NOTICE requires retaining the credit line **“Your Friend — Original project by Suvo.”** and the NOTICE file in redistributions/derivative works. Preserve LICENSE and NOTICE in any derived distribution and add NiRa's own changes separately. The optional OmniVoice model weights are CC BY-NC 4.0 and must not be bundled into a commercial build without a separate license decision. Do not assume every external service/model inherits the app's Apache license.

### Integration decision

Use Your Friend as the candidate Android application base only after the installed APK/source revision is matched and the first CI build passes. Preserve its UI, character/animation, chat and settings experience as a protected baseline. Integrate NiRa identity, memory and core behavior behind interfaces; do not replace the visible experience wholesale.

## 2. AaNira — valuable bridge and feature reference

Repository: https://github.com/sivabalaeswar/AaNira (private)

- React Native 0.88 / React 19.3, TypeScript 6, Android native Kotlin bridge.
- README identifies it as an AmitAI 4.7.0-derived private Android client.
- Contains memory screen and deterministic remember/recall commands; the memory store is a simple user-visible, editable JSON-note store with deduplication and keyword ranking.
- Android manifest includes microphone, foreground service, overlay, boot, scheduling, wake lock and storage-related permissions, plus share intents.
- Baseline notes identify separate services: NiRa Master 8765, Aadhini Core 8766, V3 test runtime 8768, and AaNira's loopback MCP 8140. It explicitly says these services are not modified and that actual Aadhini Core integration is pending audit.

### License / attribution

This repository does not declare a root license in GitHub metadata or the inspected root files. Its README preserves AmitAI upstream documentation/attribution. Do not copy or redistribute AaNira implementation code into NiRa 2.0 until the applicable AmitAI source license and all third-party notices are verified. Treat the architecture and observed behavior as an internal reference meanwhile.

### Integration decision

Reuse its bridge contract knowledge, memory UX requirements, and feature behavior as reference material. Do not hard-code any service API from assumptions; first inspect the actual Termux service source and test its endpoints read-only.

## 3. Aadhini-AI — architecture and product requirements source

Repository: https://github.com/sivabalaeswar/Aadhini-AI

- Repository is a modular AI-OS/platform knowledge base with Android, core, platform, agents, backend, frontend, API, database, architecture, prompts and docs areas.
- Its stated vision covers modular memory, reasoning, planning, automation and security.
- Memory documentation distinguishes Temporary, Permanent and Archive memory; new information starts Temporary and is promoted after validation; retrieval should be explainable.
- Migration plan explicitly says extract and group knowledge, remove duplication, preserve architecture and improve readability rather than copying source documents verbatim.

### License / attribution

No root license is declared in repository metadata. Treat its implementation/documentation as internal project material; do not publicly redistribute its contents as open-source until ownership and license are clarified. Internal migration into the same owner's private project should still preserve provenance and document copied material.

### Integration decision

Use as the product/architecture reference. Extract useful requirements into NiRa 2.0 docs with source paths and commit references. Avoid copying placeholder interfaces or treating them as working engines without implementation tests.

## 4. NiRa-Android — legacy avatar and bridge reference

Repository: https://github.com/sivabalaeswar/NiRa-Android

- Kotlin Android app, package `com.nira.companion`, minSdk 26, compile/target SDK 35.
- Main screen is a WebView loading Three.js 0.165 and a bundled `Freya.glb` model (about 74.4 MB).
- Kotlin bridge supplies Tamil-first TTS, native speech recognition, device info and JavaScript callbacks.
- HTML client calls `http://127.0.0.1:8765/health` and `/chat` every five seconds / per message.
- Manifest permits cleartext traffic; WebView enables JavaScript, file/content access and mixed content ALWAYS_ALLOW. This is a security-hardening target before any production reuse.
- The app's README is only a placeholder; no root license is declared. Gradle wrapper is absent in the inspected tree; one workflow expects `./gradlew`, so that workflow cannot work as written without adding a wrapper or changing the build.
- Freya.glb must be preserved as a legacy asset; do not assume it is the final avatar for NiRa 2.0.

### Integration decision

Preserve the avatar and Tamil voice/speech behavior as a selectable legacy character/experience. Do not port the permissive WebView settings or loopback fetch implementation without redesigning origin, transport, authentication and request validation.

## 5. Cross-project integration map

| NiRa 2.0 concern | Primary source | Supporting source | Decision |
|---|---|---|---|
| Android app shell and UI | Your Friend | AaNira | Preserve Your Friend UX baseline; verify exact installed source first |
| Agent loop / tool lifecycle | Your Friend | Aadhini architecture | Candidate core; retain external approval boundary and tests |
| Memory | Your Friend SQLite/FTS | AaNira visible notes; Aadhini memory taxonomy | Design unified, user-inspectable memory with provenance and ask-before-delete |
| Personality / identity | NiRa project requirements | Aadhini prompts/docs | Keep independent from UI and model provider |
| Voice | Your Friend voice interfaces | NiRa-Android Tamil speech/TTS; AaNira Vosk | Tamil/Tanglish/English, push-to-talk baseline, wake word optional |
| Avatar / animation | Your Friend character framework | NiRa-Android Freya GLB | Keep existing Your Friend avatar/animations; make Freya optional until user chooses |
| Termux / local runtime | AaNira baseline + Aadhini Termux docs | NiRa-Android loopback client | Read-only service contract audit before any connection changes |
| Permissions / safety | Your Friend tool policy | NiRa user requirements | Ask-first for all actions beyond harmless reads; no autonomous privileged actions |

## 6. Critical risks and blockers

1. **Installed APK/source mismatch:** the upstream source versionName is 0.1.5, but that alone does not prove it matches the user's installed APK. Capture APK package/version/signature and compare against the repository build before integration.
2. **Unverified build:** first Gradle CI build for Your Friend is a gate; do not port 587-file tree wholesale before build/test verification.
3. **License boundaries:** Your Friend Apache-2.0 with mandatory NOTICE retention; AaNira, Aadhini-AI and NiRa-Android have no declared root license in the inspected metadata. No public redistribution of their source without resolving rights.
4. **Private AaNira submodule:** Backup uses a submodule pointer; authenticated GitHub access is required. Submodule pointer is not a self-contained source archive.
5. **Public repository visibility:** Backup and NiRa-2.0 currently report public visibility. Do not put secrets, private conversation exports, signing material or private user data in either.
6. **Termux services:** 8765, 8766, 8768 and 8140 are recorded in project notes, but no live endpoint has been called or modified in this audit.
7. **WebView security:** legacy NiRa-Android allows mixed content and cleartext; production implementation needs a narrower transport and origin policy.
8. **Permissions:** Your Friend and AaNira declare broad optional device capabilities. NiRa 2.0 must request capabilities only when enabled and explain why, retaining Android consent screens.
9. **Third-party voice assets:** OmniVoice model weights are non-commercial CC BY-NC 4.0; keep optional and out of the default app bundle pending license review.

## 7. Next implementation sequence

1. Resolve installed Your Friend APK identity and source revision.
2. Trigger and inspect Your Friend CI build, tests and lint; fix upstream-only build issues in a NiRa branch, not the upstream repo.
3. Produce self-contained source archives/mirrors for the three old repositories; retain exact commit IDs and licenses. Do not delete originals.
4. Read the actual Termux server source and map health/chat/memory/provider APIs without sending production writes.
5. Define NiRa 2.0 interfaces and acceptance tests before porting code.
6. Port the minimum vertical slice: preserved UI → NiRa identity prompt → provider call → visible conversation → explicit memory save/recall.
7. Add voice and tool execution only after permission and audit tests pass.

## Audit conclusion

Your Friend is the strongest technical Android base in the inspected sources, while Aadhini-AI supplies product architecture, AaNira supplies useful bridge/memory behavior references, and NiRa-Android supplies the Freya avatar and Tamil speech prototype. The correct path is a controlled integration, not a blind merge or a rewrite from scratch.
