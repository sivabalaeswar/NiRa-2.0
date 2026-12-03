# NiRa 2.0 roadmap

## Phase 0 — Preservation and foundation
- [x] Create NiRa-2.0 repository
- [x] Create Backup preservation index
- [x] Pin legacy repositories to recorded commits
- [x] Record architecture principles and migration guardrails
- [ ] Create a self-contained independent archive of each legacy repository
- [ ] Verify Backup repository visibility and private-submodule access

## Phase 1 — Source and requirements audit
- [ ] Inspect Your Friend source revision and compare with the installed APK
- [ ] Review licenses and notices for every candidate codebase
- [ ] Map reusable UI, avatar, animation, memory, tool and voice modules
- [ ] Document existing Termux service contracts without modifying services
- [ ] Write acceptance tests for the preserved user experience

## Phase 2 — Architecture and contracts
- [ ] Define Android app module boundaries
- [ ] Define core conversation and provider interfaces
- [ ] Define memory schema, provenance and deletion flow
- [ ] Define tool permission and approval model
- [ ] Define voice interfaces and lifecycle
- [ ] Define local/cloud routing policy

## Phase 3 — Incremental integration
- [ ] Build the smallest runnable Android shell
- [ ] Integrate personality and prompt assembly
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
