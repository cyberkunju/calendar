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
| Release asset | `GujaratiCalendar-2027-v1.2.0-release.apk` |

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

**v1.2.0** — deep-audit edition. Five read-only audits (data, UI/UX, accessibility,
state, performance; 120 findings) plus an emulator matrix. Highlights: Gujarati
Diwali now follows Kartika Amavasya at pradosh (2026-11-08, 2028-10-17) and
kshaya-Pratipada months start on day 1 (Aso 1 2027-09-30, Kartak 1 / VS 2085 /
Bestu Varas 2028-10-18) — dataset `gujarati-2027.3`; honest 2026/2028 provenance;
primary-festival priority; conflict notes shown; error states + working retry;
request-keyed payloads; coverage clamping and out-of-range Today; SavedStateHandle
restore; midnight ticker; DataStore corruption handler; search normalisation;
"Cultural" filter by category; singular/plural counts; English key dates and
nakshatras; XL red-dot festival marker; dialog system bars; 48 dp selectable filter
tabs; search semantics; regional Settings contents; WebP artwork; hoisted
TextMeasurer; blocking lint; clean-tree build from the tagged commit. Full index:
[`docs/audit/README.md`](../docs/audit/README.md). Signed with a local demo key (not
Play production). See the repository
[Releases](https://github.com/cyberkunju/calendar/releases) and
[`docs/device-testing.md`](../docs/device-testing.md).

APK SHA-256 is in [`dist/SHA256SUMS.txt`](../dist/SHA256SUMS.txt) on `main`.



