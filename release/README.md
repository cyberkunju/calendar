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
| Dataset | `gujarati-2027.3` (1,096 days, 2026-01-01…2028-12-31) |
| Calendar | Vikram Samvat, amanta lunar, Kartakadi |
| Reference location | Ahmedabad (23.0225 N, 72.5714 E) |
| Release asset | `GujaratiCalendar-2027-v2.0.0-release.apk` |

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

**v2.0.0** — clean white calendar, single-screen month. The cream paper look is
replaced by a pure-white page with red ink and a red masthead (near-black dark
mode). The month page now fits one screen without scrolling: compact today bar,
month masthead with a Today pill, era/counts line, tappable key-date chips, a
height-filling ruled table, compact legend and an info sheet. Swipe left/right to
change month; tap the month title to jump; tap ⓘ for marks, tips and data. See
[`docs/design-v2.md`](../docs/design-v2.md). Dataset `gujarati-2027.3`. Signed with
a local demo key (not Play production). See the repository
[Releases](https://github.com/cyberkunju/calendar/releases) and
[`docs/device-testing.md`](../docs/device-testing.md).

APK SHA-256 is in [`dist/SHA256SUMS.txt`](../dist/SHA256SUMS.txt) on `main`.



