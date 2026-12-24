# Decision 0001 — NiRa is an independent application

Date: 2026-12-04
Status: Accepted by the project owner

## Decision

NiRa 2.0 is to become its own Android application with its own visual identity, UI, navigation, wording, package identity and product experience. It must not be a rebranded Your Friend interface, and Your Friend-specific names or character identities must not leak into NiRa's user-facing screens.

The Your Friend repository is a source of engineering patterns and selectively reusable implementation code. It is not the product identity or the UI specification for NiRa. We will inspect the actual implementation, understand its runtime behavior, and then either:
- reuse compatible Apache-2.0 code with the required LICENSE/NOTICE and modified-file notices; or
- implement an independent NiRa equivalent when reuse would preserve unwanted product coupling, UI, branding or policy.

## Product boundaries

- Product: NiRa.
- Android UI and UX: designed and owned by NiRa.
- Core: NiRa-owned contracts for conversation orchestration, provider routing, memory, voice and tools.
- Foundation reuse: selective, documented, license-compliant reuse only after code review and tests.
- Identity: NiRa identity is independent of provider, avatar, UI labels and source project names.
- Permissions: every non-read-only tool action requires explicit user approval; never inherit a permissive upstream default without a tested NiRa policy.
- Languages: Tamil, Tanglish and English are first-class.
- Voice: push-to-talk baseline; wake-word is optional and explicitly enabled.
- Local services: existing Termux services, ports and databases remain untouched until separately audited and approved.

## License and attribution

The inspected Your Friend source revision is Apache License 2.0 and includes a NOTICE file. Any redistributed derivative that contains its code must include the license and preserve applicable notices/attribution, mark modified files appropriately, and include third-party notices. Apache-2.0 does not grant rights to the original project's trademarks or artwork. Each dependency and asset must be reviewed under its own license. Do not assume AaNira or Aadhini-AI source code is reusable under an open-source license where no root license is declared.

## Implementation sequence

1. Keep the upstream submodule and main branch unchanged as source provenance.
2. Work only on a NiRa-owned feature branch.
3. Audit source modules and identify exact UI, runtime, storage, provider, voice and tool boundaries.
4. Establish NiRa package/application identity and a minimal NiRa-owned Android shell.
5. Build the NiRa UI independently; do not copy upstream screens or branding.
6. Port/reuse one capability at a time behind NiRa-owned interfaces, with tests and attribution.
7. Verify debug build and device behavior before proceeding to the next capability.

## Explicit non-goals

- No blind fork-and-rename.
- No automatic copy of every upstream feature.
- No Rust rewrite as part of this migration.
- No changes to live Termux services or existing databases.
- No deletion or modification of the original upstream repository.
