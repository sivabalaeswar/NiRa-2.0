# NiRa 2.0 roadmap

## Phase 0 — Preservation and foundation
- [x] Create NiRa-2.0 repository
- [x] Create Backup preservation index
- [x] Pin legacy repositories to recorded commits
- [x] Record architecture principles and migration guardrails
- [ ] Create a self-contained independent archive of each legacy repository
- [ ] Verify Backup repository visibility and private-submodule access

## Phase 1 — Source and requirements audit
- [x] Inspect the candidate Your Friend source tree and document its stated build/device verification status
- [x] Review available licenses and notices; flag undeclared-license repositories
- [x] Map candidate UI, avatar, animation, memory, tool and voice modules
- [ ] Match the user's installed Your Friend APK to an exact source revision
- [ ] Read actual Termux server source and verify service contracts without modifying services
- [x] Draft acceptance matrix for the independent NiRa user experience (execution pending)

See [SOURCE_AUDIT.md](SOURCE_AUDIT.md) for inspected commits, findings, license boundaries and risks.

## Phase 2 — Architecture and contracts
- [x] Draft Android app/module ownership boundaries
- [x] Draft and implement provider-neutral conversation and model interfaces
- [x] Add a single-turn conversation engine with unit tests
- [x] Draft memory schema, provenance and deletion flow
- [x] Draft tool permission and approval model
- [x] Implement fail-closed approval contract and unit tests
- [x] Draft voice interfaces and lifecycle
- [ ] Define and test local/cloud routing policy

See [MODULE_CONTRACTS.md](MODULE_CONTRACTS.md), [TERMUX_SERVICE_CONTRACT.md](TERMUX_SERVICE_CONTRACT.md), [ACCEPTANCE_MATRIX.md](ACCEPTANCE_MATRIX.md) and [PROVIDER_CREDENTIAL_STORAGE.md](PROVIDER_CREDENTIAL_STORAGE.md). These are design/test-plan drafts, not evidence of implementation or passed tests.

## Phase 3 — Incremental integration
- [x] Verify upstream Your Friend Gradle build, unit tests and lint for inspected commit (CI run 43821404869 succeeded)
- [x] Create a dedicated NiRa Android application module and initial native UI shell on `nira/independent-app-foundation` (build verification pending)
- [x] Add initial OpenAI-compatible provider adapter with HTTPS/loopback restrictions (runtime/device test pending)
- [x] Add provider endpoint validation tests and CI test step
- [x] Add Android Keystore-backed provider credential storage and NiRa provider setup UI (device verification pending)
- [x] Wire composer to conversation engine on a background executor (runtime/device test pending)
- [x] Integrate initial NiRa identity prompt assembly (personalization refinement pending)
- [x] Add on-device SQLite chat history persistence and restore (initial implementation)
- [x] Add explicit user-requested memory saving, local memory context injection and user-reviewed deletion UI (initial implementation)
- [ ] Add migration, retention, export/restore and deeper memory retrieval tests
- [ ] Integrate voice into the independent NiRa UI
- [ ] Integrate tools with explicit approval and audit trail
- [ ] Test on Motorola Edge 60 Pro

## Phase 4 — Reliability and release
- [ ] Offline and network-loss behavior
- [ ] Permission and privacy review
- [ ] Performance, battery and lifecycle testing
- [ ] Backup/restore and migration tests
- [ ] Release build and signed artifact workflow
