# Your Friend source reuse audit — first pass

Inspected upstream revision: `inmsuvo/your-friend@49eec413d55c2c17890e9f5b26fe9929b28c44b3`

This is a source-level review, not proof of device behavior. No upstream repository or submodule content was modified.

## Confirmed structural findings

| Source area | What the inspected code shows | NiRa decision |
|---|---|---|
| `App.java` | Android Application lifecycle, crash handling, locale setup, startup maintenance and foreground tracking | Rebuild NiRa lifecycle deliberately; do not copy branding/log tags blindly |
| `AppGraph.java` | Large manual dependency graph wiring storage, provider, memory, tools, device capabilities, Termux, voice and agent runtime | Use the composition-root pattern, but create a smaller NiRa graph with explicit module boundaries |
| `AgentRuntime.java` | Android-facing runtime coordinating multiple chat sessions, listeners, tasks and approval state | Candidate behavior reference; separate orchestration contract from Android/UI dependencies |
| `LlmClient.java` | Small provider abstraction for chat, streaming listener, cancellation and provider configuration | Strong candidate seam for a NiRa-owned provider interface/adapter |
| `MemoryStore.java` | Storage abstraction for add/update/delete/get/search/list/use tracking | Candidate seam; NiRa needs provenance, taxonomy, validation and ask-first deletion around it |
| `ToolExecutor.java` | Validates tool arguments/schema, checks capability, classifies risk, consults approval policy, executes with cancellation/timeout and emits lifecycle events | Reusable design pattern; NiRa must enforce its stricter approval policy outside model prompts |
| `ApprovalPolicy.java` | Supports ASSIST, CONFIRM, AUTONOMOUS and NEVER_ASK; CONFIRM allows LOW-risk calls without prompting | Do not inherit unchanged. NiRa policy requires approval for every non-read-only operation |
| `ui/MainActivity.java` | Directly binds upstream character view, companion binder, speech, settings, navigation and chat runtime | Do not transplant this screen. Build NiRa UI independently and connect through NiRa-owned interfaces |
| `AndroidManifest.xml` / Gradle | Upstream package is `com.suvo.agent`, deep links use `yourfriend://`, theme and resources are upstream-specific; app also uses native C++/NDK and multiple integrations | NiRa app has its own package `com.nira.app`; import capabilities individually, not the entire manifest/build wholesale |

## First reuse priorities

1. Provider protocol and streaming/cancellation abstractions.
2. Pure-Java agent loop and JSON/schema validation after dependency review.
3. Memory ranking and SQLite/FTS concepts behind NiRa's own memory schema.
4. Tool lifecycle, capability checks, cancellation, timeouts and audit patterns.
5. Voice interfaces and speech lifecycle after permission/lifecycle review.

## Must be rewritten or isolated

- All upstream UI screens, navigation, labels, themes, icons and app identity.
- Upstream character identities and artwork (Aiko/Haru) unless separately selected and licensed for the intended use.
- Upstream package names, deep-link schemes, app shortcuts, notification labels and service names.
- Approval policy defaults, especially NEVER_ASK and LOW-risk auto-allow.
- Android-specific code inside core contracts where NiRa needs plain JVM interfaces.

## Security gates before reuse

- Verify each tool's actual side effects and risk classification.
- Verify capability checks cannot be bypassed through direct calls.
- Verify audit redaction and secret filtering.
- Verify cancellation and timeout behavior.
- Review every dependency, model and asset license independently.
- Keep Apache-2.0 LICENSE and applicable NOTICE attribution for redistributed upstream-derived code; mark modified files.

## Current NiRa implementation

- Independent Android module: `nira-app`
- Application ID: `com.nira.app`
- Independent native UI shell: `nira-app/src/main/java/com/nira/app/MainActivity.java`
- NiRa identity contract: `core/.../identity/NiRaIdentity.java`
- NiRa fail-closed tool approval contract: `core/.../tools/NiRaToolPolicy.java`
- Automated core test and APK build workflow: `.github/workflows/nira-verify.yml`

The shell is not yet connected to a model provider, conversation engine, persistent memory, speech or device tools. Those are future integration steps, not current features.
