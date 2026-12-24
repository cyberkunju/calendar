# Verification record — v1.1.3 (2026-12-25)

Environment: Windows 11, AMD Ryzen 7 7840HS, JDK 21.0.13, Android SDK 36
(platform `android-36`, build-tools `36.0.0`), AGP 8.13.2, Gradle 8.13,
Kotlin 2.2.21, Compose BOM 2025.10.01, Room 2.8.3.

## 1. Data pipeline

```
$env:PYTHONPATH="$PWD\.pylibs;$PWD\calendar-pipeline"
python -m pytest tests/pipeline -q
```

Result: **150 passed, 0 failed, 6 warnings in 33 s**. Warnings are a Skyfield
NumPy 2.5 deprecation inside the astronomy library, not our code.

Datasets (revision `.2`):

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
- Release APK size: **2,262,674 bytes** (Malayalam) /
  **2,295,442 bytes** (Gujarati), including the ~1.3 MB JSON, the Noto Serif regional
  font and custom vector icons. Screenshots do not ship.
- Debug APK: ≈19.8 MB.
- APKs are zipaligned and signed with a local demo key; `apksigner verify`
  confirms v2 + v3 signatures.

Final checksums:

```
5461d0861ff104cae5385343e9d540d657b667c5d7c21f0aa29e45c11e9eaf57  GujaratiCalendar-2027-v1.1.3-release.apk
430c3f6cfd030adeeb6fd0ef75cabe4f00e1ab3be6a7da29eaa52e755974632e  MalayalamCalendar-2027-v1.1.3-release.apk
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

## 6. Emulator run (v1.1.3, 2026-12-25)

The bundled Android 16 (API 36) emulator booted under WHPX. Both release APKs were
installed and exercised: cold launch, month grid, day page, favourite toggle,
Android Sharesheet, month navigation, festival search, language switch, dark mode,
extra-large text and launcher icon. `logcat -s AndroidRuntime:E` stayed empty.
Device testing found and fixed four issues: Gujarati month-start banner duplicate,
dark-mode masthead contrast, grid text truncation, selected-cell contrast. Full
report: [device-testing.md](device-testing.md); captures in
[device-screenshots/](device-screenshots/).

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



