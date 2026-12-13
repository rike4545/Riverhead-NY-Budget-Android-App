---
name: port-screen
description: Port one iOS SwiftUI screen from the Riverhead iOS app to this Android Jetpack Compose app. Use when asked to port, add or bring over an iOS view, screen or tab to Android.
argument-hint: "<iOS view name, for example FundBalanceTrendView>"
---

# Port an iOS screen to Android

Port the iOS view named in $ARGUMENTS. The iOS app is
rike4545/Riverhead-NY-Budget-iOS-App. Read the Porting section of CLAUDE.md
first.

1. Find the iOS source. Search the iOS repo for `struct $ARGUMENTS: View`, and
   read the view and any helper types it uses in the same file.
2. Find the data it reads. Check whether the figures come from JSON in the iOS
   bundle, from `BudgetStages`, or are hard-coded. Load JSON through
   `AssetRepository` with a model in `data/models`. Keep hard-coded figures with
   their citation from the iOS source.
3. Find the closest existing Android screen under `ui/screens` and match its
   structure, theme and components.
4. Write the Compose screen. If it needs data, add a ViewModel with `LoadState`.
   Use the same names as the iOS view where the content is the same.
5. Register the route in `Routes` (`ui/navigation/RootTab.kt`) and in
   `RiverheadNavHost.kt`. Add a shortcut in `BudgetHubScreen.kt` or
   `MoreScreen.kt`.
6. Commit on a new branch from `main`, push, and open a draft PR. List the iOS
   file it mirrors, the figures that still need checking against the Town's
   record, and anything that behaves differently from iOS.
7. Read the `build-and-test` check. Fix the first compile error and push again.
