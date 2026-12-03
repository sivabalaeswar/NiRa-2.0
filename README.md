# NiRa 2.0

A clean, modular continuation of Aadhini / NiRa.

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
6. Preserve the existing Your Friend UI/avatar/animations when integrating that app; do not replace them without a deliberate decision.
7. Do not change existing Termux services, ports, databases or working apps during the initial migration.
8. Never commit API keys, tokens, passwords, personal records or private conversation archives.

## Status

Phase 0 — repository foundation and legacy inventory. No legacy source has been copied into this repository yet.
