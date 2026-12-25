# CONTEXT

Short working state for the next session (person or AI). Read this first, then `README.md`.
Keep it under ~40 lines. Update it at the end of every working session. This repo is public: keep this file technical — no credentials, business plans or private notes.

## Current focus
- Native Android companion to the Riverhead Budget app; not yet published.
- Merged December 23, 2026 (PR #68): the website's nine-topic menu, terms of office and the 2026 result. The parity check and the full build pass on `main`.

## Decisions locked
- Canonical data comes from the web repo (`sync-web-data.yml`); don't hand-edit synced data.
- The Board's meetings and votes come from the website when the phone is online, and from the app's own copy otherwise (`MeetingFiles.kt`), as on the iPhone. Only the Scorecard needs a connection.
- WCAG 2.1 AA is the target. The Town's sky, teal, gold, mint and coral are darkened in `Theme.kt` because these screens use them for words.
- The menu follows the website's nine topics; terms of office come only from the synced `office-terms.json`.
- The 2027 model (`budget-2027-prediction.json`, `budget-2027-lines.json`) is a copy of the website's archived September model (`budget-2027-*-september.json`), kept as it was made. The daily sync does not touch it, and screens that show it say what the Board adopted.

## Verify (run before calling anything done)
```bash
./gradlew testDebugUnitTest assembleDebug   # needs JDK 17 + Android SDK
# Parity check and other commands: see CLAUDE.md
```
Expected: `BUILD SUCCESSFUL`. Same command as CI (`android.yml`). Data syncs daily from the web repo.

## Open questions / deferred
- Navigation Compose stays on 2.9.5: 2.10 needs AGP 9.1 and compileSdk 37.
- The tax calculator shows General Town and Highway only; sewer, refuse and equalization figures come back once traced to an official 2027 record.
- GitHub lists this repo as public, but `CLAUDE.md` still calls it private and warns about billed Actions minutes.

## Pick up here
No one has tried the app with TalkBack, or at the largest font size, on a phone: do that first (sliders on the tax calculator, the budget simulator, Fund Balance Trend). No one has seen the home card and the votes screens change over to the website's copy on a device either. No one has seen PR #68's screens on a device yet: look at All topics, one topic, Candidate Watch, Officials & Pensions and the Town Board Scorecard, whose campaign figures now come from every committee a member has had (`CampaignMath.kt`, the same rules as the website). Next: native screens for pages that still open on the website.

_Last updated: 2026-12-25_
