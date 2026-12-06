# CONTEXT

Short working state for the next session (person or AI). Read this first, then `README.md`.
Keep it under ~40 lines. Update it at the end of every working session. This repo is public: keep this file technical — no credentials, business plans or private notes.

## Current focus
- Native Android companion to the Riverhead Budget app; not yet published.

## Decisions locked
- Canonical data comes from the web repo (`sync-web-data.yml`); don't hand-edit synced data.

## Verify (run before calling anything done)
```bash
./gradlew testDebugUnitTest assembleDebug   # needs JDK 17 + Android SDK
# Parity check and other commands: see CLAUDE.md
```
Expected: `BUILD SUCCESSFUL`. Same command as CI (`android.yml`). Data syncs daily from the web repo.

## Open questions / deferred
- Open PR #42 ports iOS budget screens (Tax Impact, Fund Balance Trend, ...).
- Open PRs #35 (JDK 17 patch), #37 (Aikido: backup off), #45/#46 (deps).

## Pick up here
Review PR #42.

_Last updated: 2026-12-06_
