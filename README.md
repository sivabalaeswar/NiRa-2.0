# NiRa 2.0

An independent Android AI assistant owned by the NiRa project.

## Project principle

Preserve the identity, decisions, working ideas, and proven components from the earlier projects while building a maintainable new architecture. Do not blindly port legacy implementation details.

## Source preservation

The previous projects are indexed in the separate [Backup repository](https://github.com/sivabalaeswar/Backup). Original repositories remain untouched. See `docs/LEGACY_INVENTORY.md` before porting anything.

## Initial architecture

- `app/` — Android application shell and user interface
- `core/` — orchestration, model routing, policy and lifecycle
- `memory/` — explicit, inspectable long-term and session memory
- `voice/` — speech input, speech output and wake-word boundary
- `personality/` — NiRa identity, tone, language and interaction rules
- `agents/` — tools, task execution and permission-gated capabilities
- `docs/` — architecture, decisions, security and migration records

## Non-negotiable principles

1. Tamil, Tanglish and English are first-class interaction languages.
2. Hybrid local + cloud intelligence; provider selection stays modular.
3. Push-to-talk is the baseline. Wake-word activation is optional and explicit.
4. Tool actions require clear user permission; no silent privileged actions.
5. Memory is inspectable and user-controlled. Deletion follows the ask-first policy.
6. NiRa owns its UI, UX, branding, navigation and identity. Your Friend is an engineering reference and selective code foundation, not NiRa's product interface.
7. Do not change existing Termux services, ports, databases or working apps during the initial migration.
8. Never commit API keys, tokens, passwords, personal records or private conversation archives.

## Status

Current direction: build an independent NiRa application. Your Friend remains pinned as an upstream engineering reference while its code is audited for selective, license-compliant reuse. See [Decision 0001](docs/DECISIONS/0001-independent-nira-application.md).
