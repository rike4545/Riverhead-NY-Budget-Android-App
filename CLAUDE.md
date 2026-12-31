# Riverhead NY Budget App (Android): notes for Claude

A Kotlin and Jetpack Compose app about the Town of Riverhead, NY's budgets,
taxes, payroll and Town Board decisions. It is not yet published. Its readers
will be residents, and every figure in it has to trace to an official record.
The website (rike4545/Riverhead-NY-Budget-Web-App) is the source of truth: when
a figure here disagrees with the website, the website's data and `web/lib/` are
right. The iOS app (rike4545/Riverhead-NY-Budget-iOS-App) is the sibling this
app follows for screens and tab names.

## Project context

- This repo is rike4545/Riverhead-NY-Budget-Android-App. Cloud sessions cannot
  reach the Android project on the owner's Mac, so always work from this repo
  and its GitHub branches, not a local checkout.
- When porting a feature from the iOS app, treat the iOS implementation as the
  source of truth for layout, data flow and naming. Reuse the Android theme and
  shared components rather than copying iOS styling.

## Layout

- `app/src/main/java/com/riverheadny/budget/`: `data/` (loading and models)
  and `ui/screens/` (home, budget, civic, tools, more, search). There is one
  NavHost, with one ViewModel per data screen.
- `app/src/main/assets/data/`: bundled JSON, copied from the website's
  `web/public/data/`.
- `data/MeetingFiles.kt`: the Board's list of meetings, its schedule and each
  meeting's votes. A screen shows the app's copy at once, then the website's when
  the phone is online, as the iPhone app does. Load them through `AssetRepository`
  and collect `meetingUpdates` to redraw.
- `ui/screens/more/WebParityScreen.kt`: the catalog of every website page, in
  the website's nine topics and their colors (115 pages as of December 31,
  2026). A page opens in the browser.
- `scripts/verify-web-parity.mjs`: checks that catalog against the website's
  menu, `web/lib/site-menu.ts`. A missing or extra page fails; a different name
  or place is only listed.
- `data/models/OfficeTerms.kt`: who holds each elected office, and until when,
  read from the synced `office-terms.json`. Never type a term's dates into a
  screen.
- `.github/workflows/`: `android.yml` (parity check, then build) and
  `sync-web-data.yml` (daily copy of shared datasets from the website).
- `.claude/agents/`: `riverhead-domain-expert` (figures and framing) and
  `android-ml-expert`.

## Commands

```bash
# Parity check (node only). Needs a checkout of the website repo.
node scripts/verify-web-parity.mjs ../Riverhead-NY-Budget-Web-App/web/lib/site-menu.ts

# Build and unit tests (needs JDK 17 and the Android SDK)
./gradlew --no-daemon testDebugUnitTest assembleDebug
```

A cloud session has no Android SDK, so CI is the compiler there: push to a
draft PR and read the checks. The unit tests are in `app/src/test`. Code that uses
no Android class, such as `MeetingFiles.kt`, can be compiled and tested in a plain
Kotlin project before pushing.

## Android install and build errors

- Before changing code for an install failure, decide whether the cause is the
  device or emulator. `INSTALL_FAILED_INSUFFICIENT_STORAGE` and
  "Requested internal only, but not enough space" mean the device's internal
  storage is full.
- Check with `adb shell df -h /data`. Free space on the device, uninstall old
  builds, or wipe the emulator (Device Manager, then Wipe Data). Say so before
  proposing a manifest or build change.
- `android:installLocation="auto"` only lets the system choose external storage
  where the device has it. It does not free space on a full internal partition.

## Porting iOS screens

- One screen or a small batch per draft PR, branched from `main`. Keep each
  PR's diff to the screens it adds.
- Map SwiftUI views to Compose screens. Use `RiverheadTheme` colors from
  `ui/theme`, `PageColumn`, `LoadStateView` and the currency helpers in
  `ui/components`, and `MutedText` and `CardSurface` for secondary text and
  cards.
- Accessibility (WCAG 2.1 AA): words use `MutedText` or a `Brand` color from
  `ui/theme`, each at least 4.5 to 1 on a card and on the page. A card's title is
  `Modifier.semantics { heading() }`. Each `Slider` and `Switch` has a
  `contentDescription`, and a slider a `stateDescription` with its amount. A chart
  that prints no figures says them in a `contentDescription`.
- Load data through `AssetRepository` with a model in `data/models`, and a
  ViewModel that exposes `LoadState`. Do not hard-code data that the iOS app
  loads from JSON.
- Register each route in `Routes` (`ui/navigation/RootTab.kt`) and in
  `RiverheadNavHost.kt`, and link it from the Budget hub or More screen.
- Figures copied from the iOS source keep their citations. Mark any figure
  that has not been checked against the Town's record in the PR description.
- CI is the only compiler here, so read the `build-and-test` log after each push
  and fix the first error before pushing again.

## Rules

- Work on the branch the session gives you and open draft pull requests. Never
  merge and never push to `main`: the owner merges.
- CI checks out the website's `main`. A new website route therefore fails the
  parity check here until the website PR merges. Merge the website first, then
  re-run this repo's failed job.
- This repo is private, so CI bills Actions minutes. A job that ends in seconds
  with no runner means the account's minutes or spending limit ran out, not that
  the code failed.
- Don't hand-edit `assets/data/budget-supplement/{lines,outliers,reductions}.json`,
  `assets/data/payroll/{records,titles-by-year}.json` or
  `assets/data/office-terms.json`. The daily sync
  overwrites them from the website, whose `shared-data/manifest.json` lists
  them. Other bundled data is copied by hand, so check it against the website's
  current file before trusting it.
- A list of employees starts with a name and a total, and their job and kinds of pay open on request. The app holds no
  payroll file number. Follow someone from year to year by `PayrollRecordRaw.person`, never by `n`: the reports write some
  names two ways. `PayrollPrivacyTest` checks all three.
- `usesCleartextTraffic` stays false: every link is https.
- Commit messages and pull requests say what changed and why, in prose.

## Accuracy

- Quote a figure from its record and cite it in the copy. Leave it blank rather
  than guess, and say why.
- Hard-coded figures go stale. When the Town publishes a newer record, search
  the Kotlin sources for the old figure and update every copy. Example: the 2025
  audit (accepted September 1, 2026, Resolution 2026-834) gives unassigned
  General Fund balance as $28,829,513. The unaudited Annual Financial Report's
  figure was $29,671,084.
- The Town's fund-balance policy is Resolution 918 of 2011: a 15% floor and no
  ceiling. Never present a 20% target as Town policy.
- Frame findings as likely concerns for residents, not legal or audit
  determinations.
- Never put personal email addresses, keys or tokens in code or data.

## Working state and handoff

Read `CONTEXT.md` before starting: current focus, locked decisions, verify commands, open questions.

Standing rules:
- Ads: one fixed 320x50 banner only. Do not add native, interstitial, app-open, rewarded or adaptive/large banner ads.
- Never describe the app as free (app copy, README, store text, PR descriptions, code comments).
- Do not request or trigger Codex reviews (e.g. "@codex review") on pull requests.
- Prefer complete, compiling file replacements over fragments; no placeholder or "coming soon" screens.
- Nothing is done until the checks in `CONTEXT.md` pass. Report plainly when UI tests, device-only or network-dependent checks could not run.

## Session handoff
When asked to "wrap up" / "session handoff", or before clearing a long session:
- Update `CONTEXT.md` (focus, decisions, open questions, "Pick up here", date). Keep it short — this repo is public.
- Then reply in chat with a handoff summary: where it started; what shipped (PRs/commits); key files;
  running state (simulators, servers) with how to stop them; verification commands and results;
  deferred items; one-line "pick up here".
