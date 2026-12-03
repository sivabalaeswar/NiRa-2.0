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
- [ ] Read actual Termux server source and document service contracts without modifying services
- [ ] Write acceptance tests for the preserved user experience

See [SOURCE_AUDIT.md](SOURCE_AUDIT.md) for inspected commits, findings, license boundaries and risks.

## Phase 2 — Architecture and contracts
- [ ] Define Android app module boundaries
- [ ] Define core conversation and provider interfaces
- [ ] Define memory schema, provenance and deletion flow
- [ ] Define tool permission and approval model
- [ ] Define voice interfaces and lifecycle
- [ ] Define local/cloud routing policy

## Phase 3 — Incremental integration
- [x] Verify upstream Your Friend Gradle build, unit tests and lint for inspected commit (CI run 43821404869 succeeded)
- [ ] Build the smallest runnable NiRa Android shell on a dedicated branch
- [ ] Integrate NiRa identity and prompt assembly
- [ ] Integrate memory behind a tested interface
- [ ] Integrate voice without changing the baseline UI
- [ ] Integrate tools with explicit approval and audit trail
- [ ] Test on Motorola Edge 60 Pro

## Phase 4 — Reliability and release
- [ ] Offline and network-loss behavior
- [ ] Permission and privacy review
- [ ] Performance, battery and lifecycle testing
- [ ] Backup/restore and migration tests
- [ ] Release build and signed artifact workflow
