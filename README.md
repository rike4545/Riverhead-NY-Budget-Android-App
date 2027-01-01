# Riverhead NY Budget App for Android

**The Town of Riverhead's budgets, taxes, payroll and Town Board decisions, in a
native Android app.**

An independent, unofficial app for residents of the Town of Riverhead, New York,
built from the Town's own records and New York State's open data. It is the
Android companion to the [iPhone app](https://github.com/rike4545/Riverhead-NY-Budget-iOS-App)
and to [Riverhead Budget Live](https://rike4545.github.io/Riverhead-NY-Budget-Web-App/),
the website both apps take their data from.

## Status

In development, and not on Google Play yet. All five tabs work, with more than 50
screens between them. The newest ones, from December 23, 2026 (All topics and its
topic pages, and the terms of office on the election screens and the Scorecard),
have been built by GitHub but not yet checked on a phone.

---

## What is in it

### Home
The Town tax on a typical home at the adopted 2027 rates, and the latest from Town
Hall. Then the question you came with: what a budget word means, what the budget
does to your tax bill, where the money goes, what to ask at a meeting, how your
Board member voted, or where a number came from. Links to Town services follow.

### Budget
- **Where the money is:** all 19 funds in the 2027 adopted budget, down to
  departments and lines; the General Fund from 2005 to 2027; fund balance against
  the Town's 15% floor; reserves beside other Suffolk towns; and the Community
  Preservation Fund.
- **What it costs you:** your Town tax at the adopted 2027 rate, a calculator for
  levy changes, the tax cap and Riverhead's overrides, housing, the credit rating
  and debt.
- **What the record shows:** tests on the Town's published figures with the
  arithmetic shown, lines that are budgeted too low or come and go, what changed
  from year to year, snow costs, and road spending per mile.
- **Who works here:** payroll, job titles, overtime, separation pay, health
  insurance buy-backs, police pay steps, and pay in other towns. A list of employees
  starts with a name and a total. "See details" opens the rest, and each person's
  years and full Town service are on the website.
- **The 2027 model:** this app's own projection, spending cuts and simulator, made
  in September 2026, before the Board adopted the budget on November 17. Each
  screen sets the model beside what was adopted.

### Civic
- **Town Board Scorecard,** with campaign filings read live from the State Board of
  Elections. Its grades are informal, not official findings.
- **Town Board Votes:** every meeting since January 2025, with who moved each
  resolution and how each member voted.
- **Candidate Watch,** with the unofficial November 3 Supervisor result, the
  candidates' proposals weighed for cost and benefit, and how the Board was
  elected.
- **Procurement Watch, Campaign Donation Ethics, Officials & Pensions, Plurality &
  Oversight** and **Defamation Risk Analysis.**

### Tools and More
A guide to budget words, a toolkit for turning a concern into a question on the
record, the **Source Trail** (which document backs each number), retirement
waivers, and links to the Town's own pages.

### The website's pages
**All topics,** in the More tab, lists all 115 entries in the website's menu
(December 30, 2026) under its nine topics and in its colors, with a search of their
names and descriptions. A page opens on the website, where a page with an earlier
year's dollars has a button to adjust them for inflation. *Search all records* opens the
app's own search, which covers budget lines, pay, votes and the pages of the Town's
financial documents.

On every pull request a check compares that list with the website's menu, and fails
if a page is missing or extra.

### Working for everyone
The app aims for WCAG 2.1 AA, the standard a
[federal rule](https://www.ada.gov/resources/2024-03-08-web-rule/) sets for state
and local government websites and apps. It is not a government app, so the rule does
not bind it. Words have at least 4.5 to 1 contrast, text follows the phone's font
size, section titles are headings, and each slider, switch and chart says what it is
and what it shows. That comes from reading the code: no one has used the app with
TalkBack yet, which is the test that counts. If something doesn't work for you, tell us
from [the support page](https://rb98.xyz/index.html#support), with a short form or an
email. The app links to it under **More**.

---

## Where the figures come from

The data is inside the app: JSON files built by the website's pipeline from the
Town's budgets, audits, payroll and meeting records. A daily job copies the shared
ones here (`.github/workflows/sync-web-data.yml`). Don't edit those by hand;
`shared-data/manifest.json` in the
[website's repository](https://github.com/rike4545/Riverhead-NY-Budget-Web-App)
lists them. The website is the source of truth: where a figure here disagrees with
it, the website is right.

- **Terms of office** come from one shared file, `office-terms.json`, so the app
  and the website say the same thing about when a term ends.
- **Only the Scorecard needs a connection.** Every other screen works from the data
  in the app. When you are online, the Town Board's meetings and votes come from the
  website, so a new meeting shows up without an app update. Links to the website and
  the Town open in your browser.

---

## Build

You need JDK 17 and the Android SDK (API 36). Open the repository in Android
Studio, or run:

```sh
./gradlew testDebugUnitTest assembleDebug
```

The debug app is written to `app/build/outputs/apk/debug/app-debug.apk`. It runs on
Android 8.0 (API 26) and later.

To compare the page list with the website's menu, with only Node and a checkout of
the website beside this one:

```sh
node scripts/verify-web-parity.mjs ../Riverhead-NY-Budget-Web-App/web/lib/site-menu.ts
```

GitHub runs both on every pull request. The unit tests cover how the app reads the
Board's meetings (`MeetingFilesTest.kt`) and what it holds and shows about Town
employees (`PayrollPrivacyTest.kt`).

## How it is put together

- Kotlin and Jetpack Compose, with one navigation graph and one view model for each
  screen that loads data.
- `app/src/main/java/com/riverheadny/budget/`: `data/` loads and models the data,
  and `ui/screens/` holds the screens by tab.
- `app/src/main/assets/data/`: the bundled data.
- `CLAUDE.md` has the working rules for Claude Code, and `CONTEXT.md` says where the
  work stands.

It is a native port, not a line-for-line copy of the iPhone app. The budget
simulator is one screen with the same formulas, where the iPhone app has several.
Some of the iPhone app's tools are not here yet, among them Ask AI, the capital
projects map and the contract cost estimator.

---

## Important disclaimer

This app is not produced by, affiliated with, or endorsed by the Town of Riverhead,
its officials, or its departments, or by any campaign, candidate or party. It gives
no legal, financial or emergency advice, and it cannot guarantee that its source
data is accurate, complete or current. For official information, go to
[townofriverheadny.gov](https://www.townofriverheadny.gov).

## License

This project is licensed under the [Creative Commons Attribution 4.0
International license](https://creativecommons.org/licenses/by/4.0/) (CC BY 4.0).
You may share and adapt it if you give credit, link to the license and say what you
changed. [LICENSE](LICENSE) has the full text. Third-party files keep their own
licenses.
