# Verification record — v2.0.0 (2026-12-26)

Environment: Windows 11, AMD Ryzen 7 7840HS, JDK 21.0.13, Android SDK 36
(platform `android-36`, build-tools `36.0.0`), AGP 8.13.2, Gradle 8.13,
Kotlin 2.2.21, Compose BOM 2025.10.01, Room 2.8.3.

## 1. Data pipeline

```
$env:PYTHONPATH="$PWD\.pylibs;$PWD\calendar-pipeline"
python -m pytest tests/pipeline -q
```

Result: **158 passed, 0 failed, 7 warnings in 34 s**. Warnings are a Skyfield
NumPy 2.5 deprecation inside the astronomy library, not our code.

Datasets (revision `.3`, generator 1.2.0):

| Region | Days | Festivals | Sources | Coverage | Verification |
|---|---:|---:|---:|---|---|
| Malayalam | 1,096 | 76 | 43 | 2026-01-01..2028-12-31 | calculated-and-cross-checked |
| Gujarati | 1,096 | 93 | 43 | 2026-01-01..2028-12-31 | calculated-and-cross-checked |

Independent contract validation (`tools/validate_seed.py --full`): both PASS,
including contiguous days, native-script presence, festival→source integrity,
festival count flags, coverage boundaries and the new day-segment fields.

Astronomy/rule evidence:

- Lahiri ayanamsa matches the published Swiss Ephemeris table to **< 1″**.
- Four official IMD Saka-1948 ingress instants reproduced within **0.6 min**.
- **12/12** Malayalam 2027 month starts match the researched reference table.
- All 2027 reference festival rows reproduce with **zero date mismatches**.
- Rahukalam/Gulikakalam/Yamagandam derive from each day's published
  sunrise/sunset via the documented 8-segment weekday rule; 2,192 region-days
  independently re-derived in pytest.
- Rebuild is byte-identical to the committed JSON (anti-hardcoding test).

## 2. Android runtime data contract

Robolectric imports the **real APK assets** into an in-memory Room database:

```
.\scripts\gradle.ps1 :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest
```

| Flavour | Test class | Tests | Result |
|---|---|---:|---|
| Malayalam | CalendarDataRobolectricTest | 5 | PASS |
| Malayalam | ScreenshotTest | 6 | PASS |
| Gujarati | CalendarDataRobolectricTest | 5 | PASS |
| Gujarati | ScreenshotTest | 6 | PASS |

Anchors verified include 2027-01-15 Makaram 1 / Uttarayan, 2027-08-18 Chingam 1,
2027-09-12 Thiruvonam, 2027-10-29 Diwali and 2027-10-30 Bestu Varas / VS 2084.
The runtime tests also verify dataset-version replacement and the presence of the
three calculated day-segment fields.

## 3. Screenshots

`ScreenshotTest` renders the real Compose screens inside the real vermilion
masthead, footer navigation and regional theme through Robolectric native
graphics. Twelve PNGs are in `screenshots/`:

- `<flavour>-calendar-light.png`
- `<flavour>-calendar-dark.png`
- `<flavour>-calendar-large-text.png`
- `<flavour>-today-light.png`
- `<flavour>-festivals-light.png`
- `<flavour>-settings-light.png`

The render test asserts a valid window and non-empty PNGs, so a blank screen
fails. The large-text capture is at the app's **Extra large** setting (1.30×) and
is part of the review gate.

## 4. Lint and build

```
.\scripts\gradle.ps1 :app:lintMalayalamDebug :app:lintGujaratiDebug
.\scripts\gradle.ps1 :app:assembleMalayalamDebug :app:assembleGujaratiDebug \
                     :app:assembleMalayalamRelease :app:assembleGujaratiRelease
```

- Lint: **0 errors** in both flavours. Remaining warnings are dependency-version
  advisories and unused-API attributes.
- Both release builds succeed with R8 and resource shrinking.
- Release APK size: **1,849,252 bytes** (Malayalam) /
  **1,869,732 bytes** (Gujarati) — down from 2,262,674 / 2,295,442 in v1.1.3 after
  the launcher artwork and About logo moved from PNG to WebP q88 (−435 / −446 KB).
  Includes the ~1.3 MB JSON, the Noto Serif regional font and custom vector icons.
  Screenshots do not ship.
- Debug APK: ≈20.3 MB.
- Build provenance: both APKs were built from a clean tree at the tagged commit
  (`malayalam-v1.2.0` → `57e2de8`, `gujarati-v1.2.0` → `8c6ca96`); the embedded
  `META-INF/version-control-info.textproto` revision equals the tag commit.
- APKs are zipaligned and signed with a local demo key; `apksigner verify`
  confirms v2 + v3 signatures.

Final checksums:

```
7dd9d7422007c381a92afec5c89b13eccc6d90860da55e2ab7f3c7c77c171888  GujaratiCalendar-2027-v1.2.0-release.apk
fb87a1dfcf0e0d6e6ac50a1a8a5cd115f575f7ff546e63fa065dfbbd332ade08  MalayalamCalendar-2027-v1.2.0-release.apk
```

## 5. What was verified for the redesign

- Printed page composition: vermilion masthead, ochre rule, native + English
  month heading, Kollavarsham/Vikram Samvat era, ruled 7-column table, red Sundays
  and festivals, holiday wash, selected/today states, legend and colophon.
- Bundled **Noto Serif Malayalam / Gujarati** (OFL) for native display text;
  license files are inside the APK assets and the repo.
- Custom vector icons for Calendar / Today / Festivals, not generic Material icon
  font glyphs.
- Regional launcher artwork is bundled per flavour
  (`res/drawable/ic_launcher_artwork.png`, 432 px adaptive foreground) with the
  supplied logo shown in the About colophon. The APK resource table and adaptive
  icon XML were checked with `aapt2`.
- Bolder and larger date hierarchy: 30 sp day numeral, 15 sp traditional day,
  11–12 sp detail lines, with the layer removed above 1.3× text scale. Grid text
  fitting is measured against the real cell width; red observances may wrap to two
  lines, nakshatras show only when they fit.
- Full-screen day page with red section bands, panchang, sunrise/sunset,
  Rahukalam, Gulikakalam, Yamagandam, festivals and provenance footer.
- Month key-date strip so observances remain discoverable even when a grid cell
  is too narrow for a full name.
- 50 dp minimum touch cells; 48 dp minimum actions; 11 sp text floor; 13 sp
  body/label floor; no fake controls.

## 5b. Deep audit (v1.2.0)

Five read-only audits (data, UI/UX, accessibility/i18n, state, performance) produced
120 findings; the index and disposition is [audit/README.md](audit/README.md). The
critical/high items fixed in v1.2.0:

- **Gujarati calendar rules** — Diwali is now Kartika Amavasya at pradosh
  (2026-11-08, 2027-10-29, 2028-10-17); the pre-Diwali sequence uses pradosh tithi;
  kshaya-Pratipada months start on the new-moon day (7 starts, incl. Aso 1
  2027-09-30 and Kartak 1 / VS 2085 / Bestu Varas 2028-10-18).
- **Provenance** — 2026/2028 rule-generated festivals are `calculated`; `dataStatus`
  is the weakest component; primary-festival ordering puts regional majors first;
  `priority`, `ruleId` and conflict `notes` reach Room and the UI.
- **State** — errors are caught per request and `retry()` works; payloads carry their
  request key; navigation is clamped to coverage; out-of-range "today" has an explicit
  state; `SavedStateHandle` restores month/search/filter/open day; midnight ticker;
  DataStore corruption handler + non-fatal write failures; search normalisation;
  "Cultural" filters the cultural category.
- **UI/a11y** — singular/plural counts in three languages; English key dates and
  nakshatras; XL red-dot festival marker; dialog system bars; 48 dp selectable filter
  tabs; search field semantics; Gujarati Settings contents; day-cell description no
  longer repeats the weekday; conflict notes shown for review-needed rows.
- **Build** — WebP launcher artwork (−435–446 KB per APK); one TextMeasurer per grid;
  blocking lint; stronger screenshot assertions; clean-tree build from the tagged
  commit (embedded VCS revision checked).

Deferred items are listed in [audit/README.md](audit/README.md).

## 5c. Design v2 — clean white calendar, single-screen month (v2.0.0)

- **Theme**: pure white page (`#FFFFFF`), ink `#161616`, red accent, light-grey
  rules; dark mode near-black `#0E0E0F` with deep-maroon masthead. The cream/beige
  paper palette is gone. See [design-v2.md](design-v2.md).
- **Single-screen month**: the month page no longer scrolls. Today bar, month
  masthead (with Today pill), era/counts line, key-date chips, a height-filling
  ruled table (rows share the remaining height equally for 5- and 6-row months),
  compact legend and info button all fit a 411×914 dp phone. Only the chip strip
  scrolls horizontally when a month has more observances than fit.
- **New interactions**: swipe left/right on the table to change month; tappable
  key-date chips; Today pill when browsing another month; ⓘ info sheet with marks,
  how-to tips, era and data.
- **Cell tuning**: 27 sp numeral, 13.5 sp traditional day, 11 sp detail; a two-line
  red name drops the nakshatra line so no cell exceeds four lines; compact scale at
  ≥1.5× system font; short legend labels at ≥1.25×.
- **Verified on the emulator** (Android 16, 1080×2400): Malayalam December 2026
  (5 rows) and January 2027 (6 rows) fit without scrolling; info sheet; day page;
  month picker; swipe; dark mode; Gujarati December 2026. Robolectric renders for
  both flavours (light, dark, large text, Today, Festivals, Settings).

## 6. Emulator run (v1.2.0, 2026-12-25)

The bundled Android 16 (API 36) emulator booted under WHPX. Both release APKs were
installed and exercised: cold launch, month grid, day page, favourite toggle,
Android Sharesheet, month navigation, festival search, language switch, dark mode,
extra-large text and launcher icon. `logcat -s AndroidRuntime:E` stayed empty.
Device testing found and fixed four issues: Gujarati month-start banner duplicate,
dark-mode masthead contrast, grid text truncation, selected-cell contrast. Full
report: [device-testing.md](device-testing.md); captures in
[device-screenshots/](device-screenshots/).

v1.2.0 was additionally exercised on the emulator for: English mode (English key
dates, nakshatras, singular counts), Cultural filter (3 Malayalam cultural
festivals), singular native counts, Gujarati Settings contents, the XL red-dot
marker, the "at sunrise" caption, a 2029-01-01 device clock (lands on December 2028;
Today shows the out-of-range card), and process-death restore (month + open day
restored). A 200 % system font-scale run was also captured: grid numerals fit on
411 dp; the top-bar eyebrow is now hidden at ≥1.5× to avoid clipping.

## 7. What was not verified (release blockers)

1. **No physical-phone run.** The emulator covers API 36 at 1080×2400; OEM launcher
   masks, low-end cold start, real touch latency and Android 8–12 remain unverified.
2. **No native-speaker sign-off.** Malayalam/Gujarati copy and festival names were
   written/reviewed by the team, not a native editor.
3. **Future official data.** Saka 1949 Rashtriya Panchang was unpublished at build
   time; post-20-April-2027 data is calculated + cross-checked.
4. **Unresolved date conflicts** remain `review-needed`: Chingam 1 (18 vs 17 Aug),
   Vishu (15 vs 14 Apr), Kerala Deepavali (28 vs 29 Oct), Gujarat Dussehra
   (9 vs 10 Oct).
5. **No widget or reminders yet.** Milestone 1 explicitly omits them rather than
   shipping placeholder controls.

## 8. Reproduction shortcuts

- Root README: [../README.md](../README.md)
- Pipeline README: [../calendar-pipeline/README.md](../calendar-pipeline/README.md)
- Accuracy audit: [accuracy-notes.md](accuracy-notes.md)
- Source registry: [sources.md](sources.md)
- Data specification: [calendar-data-spec.md](calendar-data-spec.md)
- Redesign research: [ui-redesign-research.md](ui-redesign-research.md)
- Device testing: [device-testing.md](device-testing.md)
- Branch model: [branching.md](branching.md)



