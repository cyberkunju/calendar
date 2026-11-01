# Gujarati Calendar 2027 — release branch

This is the **release branch** for the Gujarati product. It shares the full
platform history with `main`; it is not a forked codebase. See
[`docs/branching.md`](../docs/branching.md) for the branch model.

## Identity

| Field | Value |
|---|---|
| Product | Gujarati Calendar 2027 (ગુજરાતી કેલેન્ડર 2027) |
| Application ID | `com.bharatcalendar.gujarati` |
| Gradle flavour | `gujarati` |
| Dataset | `gujarati-2027.2` (1,096 days, 2026-01-01…2028-12-31) |
| Calendar | Vikram Samvat, amanta lunar, Kartakadi |
| Reference location | Ahmedabad (23.0225 N, 72.5714 E) |
| Release asset | `GujaratiCalendar-2027-v1.1.2-release.apk` |

## Release checklist

- [ ] `main` merged forward; tests green on `main`.
- [ ] Dataset manifest and checksum checked.
- [ ] Native Gujarati copy review signed off (including paksha/tithi terms).
- [ ] `.\scripts\gradle.ps1 :app:assembleGujaratiRelease` succeeds.
- [ ] APK installed on a low-end Android 8+ device and cold-start measured.
- [ ] With `workflow` token scope, activate `ci/github-actions/app-release.yml` as `.github/workflows/app-release.yml`.
- [ ] Sign with the production key, compute SHA-256 and attach to a GitHub Release.
- [ ] Tag format: `gujarati-vX.Y.Z`.

## Current release

**v1.1.2** — print-calendar redesign: vermilion masthead, ruled month table,
larger bold date hierarchy, Noto Serif Gujarati display type, custom footer icons,
month key-date strip and a full-screen day page with calculated
Rahukalam/Gulikakalam/Yamagandam. Dataset revision `gujarati-2027.2`.
Signed with a local demo key (not Play production). See the repository
[Releases](https://github.com/cyberkunju/calendar/releases).

APK SHA-256 is in [`dist/SHA256SUMS.txt`](../dist/SHA256SUMS.txt) on `main`.


