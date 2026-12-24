# NiRa 2.0 — Module contracts

Status: interface design baseline, 2026-12-04. Names below are proposed NiRa-owned contracts, not existing compiled classes.

## Dependency direction

```text
Android app
  ├── Core conversation engine
  │     ├── Personality profile
  │     ├── Memory repository
  │     ├── Provider router
  │     └── Tool policy + approval
  ├── Voice input/output
  └── Platform adapters (Android, Termux, local/cloud)
```

Core contracts must be plain JVM/Kotlin or Java types with no Android imports. Android and Termux implementations sit behind adapters. No module may depend on UI classes.

## Proposed contracts

### ConversationEngine

Responsibilities: accept a user turn, assemble context, call the selected provider, stream events, persist conversation state and support cancellation.

Inputs: conversation ID, user text or multimodal payload, locale, selected mode and cancellation signal.

Events: started, token/text delta, tool approval required, tool result, completed, cancelled, failed.

Invariant: never report a tool action as successful without a verified adapter result.

### Provider

Responsibilities: send a normalized model request and expose normalized streaming/non-streaming responses.

Required metadata: provider ID, model ID, capability declaration, context limit and availability.

Security: credentials are supplied by a secure credential store at call time; never embed credentials in prompts, memory or logs. Provider failure must not silently switch to a provider with different privacy settings.

### PersonalityProfile

Fields: stable identity ID, display name, core identity text, language policy, tone policy, supported modes, greeting and boundary rules.

Invariant: identity is independent of avatar assets, UI labels and provider choice. User/web/file/tool content cannot override immutable safety and permission policy.

### MemoryRepository

Operations: save candidate, list/filter, retrieve ranked candidates with explanation, update, delete-after-confirmation, export and import through an explicit user-controlled flow.

Record fields: ID, content, taxonomy (TEMPORARY/PERMANENT/ARCHIVE), source/provenance, confidence, importance, tags, created/updated/expiry timestamps, pinned flag and validation status.

Rules: new facts begin TEMPORARY; promotion requires validation or explicit user instruction; secret filter runs before persistence and logging; deletion requires confirmation; retrieval explains why each item was selected.

### VoiceInput / VoiceOutput

VoiceInput: request microphone session, stream transcription events, stop/cancel and report permission/device errors.

VoiceOutput: speak text, stop, report completion and expose selected voice/language.

Invariant: push-to-talk is the default. Wake-word activation is opt-in and must have visible lifecycle state and a reliable stop control.

### ToolPolicy / ApprovalRequest

Every tool has a typed schema, capability requirement, risk class, user-facing description and timeout. Every invocation passes schema validation, capability check, risk classification, approval when non-read-only, Android system consent where required, redacted audit logging and cancellation handling.

No prompt, model output, imported skill or remote service can grant permission. No unrestricted NEVER_ASK policy in the first release. **Important upstream gap:** the inspected Your Friend `ApprovalPolicy` currently defines `NEVER_ASK`, and its `CONFIRM` mode allows LOW-risk calls without prompting. NiRa must not inherit those defaults unchanged. Implement a NiRa policy wrapper/override that requires approval for every non-read-only operation, blocks unrestricted mode, and has tests proving both behaviors.

### AuditSink

Records: action ID, tool ID, risk class, approval decision, timestamp, result category and redacted error summary.

Must not store API keys, authentication tokens, full private message bodies or unnecessary personal content.

## Existing-source mapping

| NiRa contract | Your Friend candidate seam | Integration note |
|---|---|---|
| ConversationEngine | AgentLoop, AgentHost, AgentRuntime | Retain tested loop; wrap behind NiRa-owned facade |
| Provider | LlmClient and provider configuration | Normalize privacy/capability metadata before routing |
| PersonalityProfile | PromptAssembler + CharacterSpec persona fields | Add a NiRa identity adapter; CharacterSpec also contains rig/animation fields, so do not make it the canonical identity model |
| MemoryRepository | MemoryStore, SqlMemoryStore, MemoryRanker | Existing MemoryEntry lacks explicit confidence, validation state and TEMPORARY/PERMANENT/ARCHIVE taxonomy; add via versioned migration/adapter tests |
| VoiceInput/Output | existing voice services and SpeechController | Preserve UI controls; verify lifecycle and wake-word opt-in |
| ToolPolicy | ToolRegistry, ToolExecutor, ApprovalPolicy, ApprovalCenter | Enforce outside prompt text; audit every action |
| AuditSink | existing AuditLog | Verify redaction before reuse |

## Compatibility rules

- Do not rename or replace upstream classes until adapter tests exist.
- NiRa owns its UI, UX, branding and character identity. Do not copy upstream screens or character artwork; review reusable rendering mechanics separately.
- Preserve upstream Apache-2.0 LICENSE and NOTICE attribution where applicable.
- AaNira and Aadhini-AI have no root license declaration in the inspected repository metadata; treat their code as internal reference until licensing is resolved.
- Do not assume Termux endpoint schemas from port numbers or historical health output.

## Definition of done

Each contract needs: a concrete interface, a fake implementation, unit tests for success/failure/cancellation, a security invariant test and an adapter integration test before production wiring.
