# CONTEXT

Short working state for the next session (person or AI). Read this first, then `README.md`.
Keep it under ~40 lines. Update it at the end of every working session. This repo is public: keep this file technical — no credentials, business plans or private notes.

## Current focus
- Native Android companion to the Riverhead Budget app; not yet published.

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

## Pick up here
PR #68 (the next-meeting fix, the topic menu, terms of office and the 2026 result) waits for the website's PR #256: until that merges, the parity check fails and the build does not run. Then re-run the check. The changed screens have not been seen on a device: look at All topics, one topic, Candidate Watch and Officials & Pensions. Next: native screens still shown only as web pages.

_Last updated: 2026-12-23_
