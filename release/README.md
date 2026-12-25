# Malayalam Calendar 2027 — release branch

This is the **release branch** for the Malayalam product. It shares the full
platform history with `main`; it is not a forked codebase. See
[`docs/branching.md`](../docs/branching.md) for the branch model.

## Identity

| Field | Value |
|---|---|
| Product | Malayalam Calendar 2027 (മലയാളം കലണ്ടർ 2027) |
| Application ID | `com.bharatcalendar.malayalam` |
| Gradle flavour | `malayalam` |
| Dataset | `malayalam-2027.3` (1,096 days, 2026-01-01…2028-12-31) |
| Calendar | Kollavarsham solar, 12 sidereal months, rule C |
| Reference location | Thiruvananthapuram (8.5241 N, 76.9366 E) |
| Release asset | `MalayalamCalendar-2027-v2.0.0-release.apk` |

## Release checklist

- [ ] `main` merged forward; tests green on `main`.
- [ ] Dataset manifest and checksum checked.
- [ ] Native Malayalam copy review signed off.
- [ ] `.\scripts\gradle.ps1 :app:assembleMalayalamRelease` succeeds.
- [ ] APK installed on a low-end Android 8+ device and cold-start measured.
- [ ] With `workflow` token scope, activate
      `ci/github-actions/app-release.yml` as `.github/workflows/app-release.yml`.
- [ ] Sign with the production key, compute SHA-256 and attach to a GitHub Release.
- [ ] Tag format: `malayalam-vX.Y.Z`.

## Current release

**v2.0.0** — clean white calendar, single-screen month. The cream paper look is
replaced by a pure-white page with red ink and a red masthead (near-black dark
mode). The month page now fits one screen without scrolling: compact today bar,
month masthead with a Today pill, era/counts line, tappable key-date chips, a
height-filling ruled table, compact legend and an info sheet. Swipe left/right to
change month; tap the month title to jump; tap ⓘ for marks, tips and data. See
[`docs/design-v2.md`](../docs/design-v2.md). Dataset `malayalam-2027.3`. Signed with
a local demo key (not Play production). See the repository
[Releases](https://github.com/cyberkunju/calendar/releases) and
[`docs/device-testing.md`](../docs/device-testing.md).

APK SHA-256 is in [`dist/SHA256SUMS.txt`](../dist/SHA256SUMS.txt) on `main`.



