# CONTEXT

Short working state for the next session (person or AI). Read this first, then `README.md`.
Keep it under ~40 lines. Update it at the end of every working session. This repo is public: keep this file technical — no credentials, business plans or private notes.

## Current focus
- Native Android companion to the Riverhead Budget app; not yet published.
- Merged December 23, 2026 (PR #68): the website's nine-topic menu, terms of office and the 2026 result. The parity check and the full build pass on `main`.

## Decisions locked
- Canonical data comes from the web repo (`sync-web-data.yml`); don't hand-edit synced data.
- The menu follows the website's nine topics; terms of office come only from the synced `office-terms.json`.

## Verify (run before calling anything done)
```bash
./gradlew testDebugUnitTest assembleDebug   # needs JDK 17 + Android SDK
# Parity check and other commands: see CLAUDE.md
```
Expected: `BUILD SUCCESSFUL`. Same command as CI (`android.yml`). Data syncs daily from the web repo.

## Open questions / deferred
- Navigation Compose stays on 2.9.5: 2.10 needs AGP 9.1 and compileSdk 37.
- The tax calculator shows General Town and Highway only; sewer, refuse and equalization figures come back once traced to an official 2027 record.
- Two sentences still call the 2027 police contracts unsettled, but the Board approved both on November 17, 2026 (Resolutions 2026-1020 and 2026-1021): `SpendingReductionScreen.kt` ("About this package & scope") and `CandidateCostBenefitScreen.kt`. The website's wording is right; copy it.
- GitHub lists this repo as public, but `CLAUDE.md` still calls it private and warns about billed Actions minutes.

## Pick up here
No one has seen PR #68's screens on a device yet: look at All topics, one topic, Candidate Watch and Officials & Pensions. Next: the two sentences above, then native screens for pages that still open on the website.

_Last updated: 2026-12-23_
