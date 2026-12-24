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
| Dataset | `malayalam-2027.2` (1,096 days, 2026-01-01…2028-12-31) |
| Calendar | Kollavarsham solar, 12 sidereal months, rule C |
| Reference location | Thiruvananthapuram (8.5241 N, 76.9366 E) |
| Release asset | `MalayalamCalendar-2027-v1.1.3-release.apk` |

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

**v1.1.3** — device-tested edition. First release verified on an Android 16
emulator: fixed dark-mode masthead contrast, measured grid text fitting (no more
ellipsized nakshatra/festival names), selected-cell contrast and the Gujarati
month-start duplicate. Includes the print-calendar redesign: vermilion masthead,
ruled month table, larger bold date hierarchy, Noto Serif Malayalam display type,
custom footer icons, month key-date strip and a full-screen day page with
calculated Rahukalam/Gulikakalam/Yamagandam. Dataset revision `malayalam-2027.2`.
Signed with a local demo key (not Play production). See the repository
[Releases](https://github.com/cyberkunju/calendar/releases) and
[`docs/device-testing.md`](../docs/device-testing.md).

APK SHA-256 is in [`dist/SHA256SUMS.txt`](../dist/SHA256SUMS.txt) on `main`.



