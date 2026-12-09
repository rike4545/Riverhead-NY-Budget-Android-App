---
name: app-security-review
description: Defensive security review for this repo. Use when adding or changing code that handles secrets, tokens, user data, network calls, payments, ads consent, file storage, permissions or CI workflows, when reviewing a pull request for security, or when asked whether something is safe.
---

# Security review

This skill is defensive. It is for finding and fixing weaknesses in this repo's own code and configuration. Never write exploits, payloads or attack tooling, and never test against systems this repo does not own.

## How to run a review

1. Scope it: the diff under review, or the files named. For a whole-repo review, go section by section below and skip sections for platforms the repo does not use.
2. For each finding, record the file and line, what can go wrong, who could cause it, and the smallest fix. Rate it high (data exposure, account takeover, payment or consent bypass), medium (needs unusual conditions) or low (hardening).
3. Fix high findings in the same change when the fix is small and local. Otherwise report them; do not widen the change.
4. Verify each fix by building or running the repo's own tests. Never claim a fix works without that output.

## Secrets

- No API keys, tokens, passwords, signing keys, keystores, `.p8`/`.p12`/`.jks` files or service-account JSON in the repo. Check `.gitignore` covers them.
- A secret found in git history is compromised. Deleting the file is not enough: tell the user to revoke and rotate it at the provider. Do not rewrite history without the user's go-ahead.
- Anything shipped inside an app or a web bundle can be extracted. A key in an app is an identifier, not a secret: restrict it at the provider (bundle ID, package name, referrer, allowed APIs) or move the call behind a server.
- Read secrets in CI from Actions secrets, never echo them, and never pass them to steps that run code from a pull request branch you do not trust.

## Data and privacy

- Collect and keep the least user data the feature needs. Say in the privacy policy and store listing what is collected.
- Do not log personal data, tokens or full request bodies.
- Validate everything that comes from outside the app: network responses, deep links, files, pasteboard and shared content. Fail closed with a clear error rather than a crash or a silent default.

## Dependencies

- Prefer the platform's own frameworks over a new package. Before adding one, check it is maintained, its licence and what permissions or network access it brings.
- Keep lockfiles committed (`Package.resolved`, `package-lock.json`, Gradle version catalogs). Dependabot opens update PRs; review majors by hand.

## Android (Kotlin)

- **Exported components.** Every `<activity>`, `<service>`, `<receiver>` and `<provider>` in the manifest sets `android:exported` deliberately. Only the launcher and components that must take outside intents are `true`; validate every extra they receive.
- **Network.** Ship a `network_security_config` with `cleartextTrafficPermitted="false"`. No `usesCleartextTraffic="true"`. No custom `TrustManager` or `HostnameVerifier` that accepts everything.
- **Storage.** Tokens and keys use the Android Keystore (directly or through Tink). Plain `SharedPreferences` and DataStore are for non-sensitive settings. Set `android:allowBackup` and `dataExtractionRules` so sensitive files are excluded from cloud backup and device transfer.
- **Release builds.** `debuggable` is never true in release. Enable R8 (`isMinifyEnabled = true`) with keep rules for reflection users. Strip `Log.d` calls with sensitive data.
- **Signing.** Keystores and passwords stay out of the repo; read them from local `keystore.properties` (gitignored) or CI secrets. Use Play App Signing so a lost upload key can be reset.
- **Intents.** Use `PendingIntent.FLAG_IMMUTABLE` unless mutability is required. Share files through `FileProvider` content URIs, never `file://`.
- **WebView.** Enable JavaScript only when needed, avoid `addJavascriptInterface` on pages you do not control, and keep `setAllowFileAccess(false)`.
- **Permissions.** Request only what the feature uses, at the moment it is needed, and handle denial.

## GitHub Actions

- **Least privilege.** Each workflow declares `permissions:` at the top, starting from `contents: read`, and grants write scopes only to the job that needs them.
- **Pin actions.** Third-party actions are pinned to a full commit SHA with the version in a comment. Dependabot's `github-actions` ecosystem keeps the pins current.
- **Script injection.** Never put `${{ github.event.* }}` text (titles, branch names, comment bodies) straight into a `run:` script. Pass it through `env:` and quote the variable.
- **Untrusted pull requests.** Do not use `pull_request_target` or `workflow_run` to check out and run code from a fork. Jobs that hold secrets run only for branches in this repo.
- **Cost is a control too.** Scheduled and macOS jobs bill against the account's Actions minutes when the repo is private. Keep schedules sparse, add `concurrency:` to cancel superseded runs, and upload artifacts only on failure with short retention.
