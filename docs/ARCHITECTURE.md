# NiRa 2.0 — Initial architecture

## Product direction

NiRa is a private, user-controlled assistant with a hybrid local/cloud brain and a persistent identity. It should feel continuous across Android interaction, voice, memory and task execution.

## Proposed layers

### Android app
Owns the user experience, lifecycle, permissions, notification surfaces and device integrations. Keep UI, avatar rendering and animation concerns behind stable interfaces so the current Your Friend experience can be preserved.

### Core orchestrator
Owns conversation turns, context assembly, model/provider routing, tool selection, cancellation, retries and structured results. Provider implementations must be replaceable.

### Personality
Owns identity, conversational style, language behavior, greeting, boundaries and mode-specific behavior. Tamil, Tanglish and English are first-class.

### Memory
Separate short-term conversation state from durable user-approved memory. Memory must be inspectable, provenance-aware and user-controlled. Deletion follows ask-first behavior.

### Voice
Separate speech recognition, text-to-speech, wake-word detection and audio-session management. Push-to-talk is the baseline; wake word "NiRa" is optional.

### Agents and tools
Tools expose typed capabilities with explicit permission checks, clear user-facing descriptions, approval gates and audit records. No silent privileged actions.

## Runtime strategy

- Hybrid cloud + local inference; routing is a policy decision, not hardwired to one provider.
- Android Edge 60 Pro is the primary agent device.
- Existing Termux services are external dependencies and remain untouched until their contracts are documented.
- Keep network endpoints configurable; never assume a port without checking the running service.

## Security baseline

- No secrets in source control.
- Minimize Android permissions and request them at point of use.
- Treat WebView JavaScript bridges, local HTTP endpoints and imported skills/tools as security boundaries.
- Require explicit approval for sensitive or irreversible actions.
- Keep audit logs useful but avoid storing unnecessary personal content.

## Status

This document records the intended boundaries, not a claim that the components are implemented.
