# India Calendar 2027 — shared foundation + two reference apps

A Kotlin + Jetpack Compose, offline-first calendar platform for India's regional
calendars. **Milestone 1** delivers the shared foundation and the two reference
applications that the blueprint asks for first:

| App | Package | Region | Calendar | 2027 dataset |
|---|---|---|---|---|
| Malayalam Calendar 2027 | `com.bharatcalendar.malayalam` | Kerala | Kollavarsham solar, 12 sidereal months | `malayalam-2027.5` |
| Gujarati Calendar 2027 | `com.bharatcalendar.gujarati` | Gujarat | Vikram Samvat, amanta lunar, Kartakadi | `gujarati-2027.5` |

This is intentionally **not** 32 near-identical shipping apps yet. The architecture,
data contract, build flavour machinery and accuracy process are in place for all 32;
the first two apps exercise a solar and a lunisolar tradition end-to-end.

![Malayalam calendar, light](screenshots/malayalam-calendar-light.png)

More screenshots: [Malayalam Today](screenshots/malayalam-today-light.png) ·
[Malayalam Festivals](screenshots/malayalam-festivals-light.png) ·
[Malayalam Settings](screenshots/malayalam-settings-light.png) ·
[Malayalam dark](screenshots/malayalam-calendar-dark.png) ·
[Gujarati calendar](screenshots/gujarati-calendar-light.png) ·
[Gujarati Today](screenshots/gujarati-today-light.png) ·
[Gujarati Festivals](screenshots/gujarati-festivals-light.png) ·
[Gujarati Settings](screenshots/gujarati-settings-light.png) ·
[Gujarati dark](screenshots/gujarati-calendar-dark.png) ·
[Malayalam large text](screenshots/malayalam-calendar-large-text.png) ·
[Gujarati large text](screenshots/gujarati-calendar-large-text.png)

---

## What a user can do today

- Open the app and immediately see **today's civil date and traditional date**, with
  a compact today strip, no login, no network, no location permission.
- Browse **every 2027 month**, plus the full **2026–2028** range, with a familiar
  Sunday-start seven-column grid.
- See the correct regional date for each day: Malayalam `തുലാം 15`, Gujarati
  `આસો વદ ૭` / paksha-tithi in the grid.
- Browse **verified and calculated festivals**, search in the native script or
  English, filter holidays/cultural observances, and jump to the month.
- Open any day for the full traditional date, weekday, tithi, paksha, nakshatra,
  festival details, sunrise/sunset for the dataset's reference location, favourite
  star and Share sheet.
- Read the interface in the **native language by default**, switch to English or
  bilingual mode, choose large/extra-large text, and use dark mode.
- Work fully offline after install. The shipped data covers 1,096 days.
- Read the **horoscope** (ഭാവിഫലം / ભવિષ્યફળ) for any of the 12 rashis — daily,
  monthly or yearly — from the public kexhost API, **machine-translated into the
  app language** (Malayalam / Gujarati) and cached for offline reading. This is the
  only feature that uses the network; see [docs/horoscope.md](docs/horoscope.md).

The release APKs are about **1.9 MB** each including the full 2026–2028 dataset and bundled regional serif fonts.

---

## Install

Signed demo builds are attached to
[GitHub Releases](https://github.com/cyberkunju/calendar/releases); they are not committed.
After downloading:

```powershell
adb install -r MalayalamCalendar-2027-v2.1.2-release.apk
adb install -r GujaratiCalendar-2027-v2.1.2-release.apk
```

They are signed with a **local demo key** so they can be installed side by side;
this key is not a Play release key. [`dist/SHA256SUMS.txt`](dist/SHA256SUMS.txt) has the
APK checksums.

## Build from source

Requirements: JDK 21, Android SDK platform/build-tools 36, and Python 3.12 for the
data pipeline. On this machine `scripts/gradle.ps1` supplies the local JDK 21,
Android SDK, Gradle home and writable Java temp directory automatically.

```powershell
# 1. generate the two seed datasets (only needed after pipeline changes)
$env:PYTHONPATH = "$PWD\.pylibs;$PWD\calendar-pipeline"
python -m calendar_pipeline build --all
python -m calendar_pipeline validate --all
python -m pytest tests/pipeline -q

# 2. build both apps
.\scripts\gradle.ps1 :app:assembleMalayalamDebug :app:assembleGujaratiDebug

# 3. run the runtime data contract + screenshot harness
.\scripts\gradle.ps1 :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest
```

Release build:

```powershell
.\scripts\gradle.ps1 :app:assembleMalayalamRelease :app:assembleGujaratiRelease
```

The Gradle project lives at the repository root; the Android module is
`android/app`, with `malayalam` and `gujarati` product flavours. Each flavour gets
its own application ID, launcher name, accent colour and bundled seed asset.

---

## Accuracy: what is verified and what is not

This is the most important part of the product, and it is deliberately not
overstated.

- Official **IMD Rashtriya Panchang (Saka 1948)** covers only
  **2026-03-22 … 2027-04-20**. The Saka 1949 edition was not published on
  2026-11-01. Dates after 20 April 2027 are **astronomically calculated and
  cross-checked** against two independent panchang publishers, not government
  verified. The dataset label is `calculated-and-cross-checked` everywhere.
- Astronomy is computed offline from **JPL DE421 + Skyfield**, with a Lahiri /
  Chitrapaksha ayanamsa. The four official 2027 sankranti instants reproduced
  within **0.6 minutes**; the ayanamsa matches the published Swiss Ephemeris
  table to **< 1 arcsecond**.
- All **12/12 Malayalam 2027 month starts** reproduce the researched reference
  table exactly.
- 2027 festival dates come from the researched reference layer; 2026 and 2028 dates
  are rule-generated and marked `calculated` or `review-needed`.
- Where the official Gujarat or Kerala holiday lists for 2026 and 2027 differ, the
  list is applied (for example Uttarayan 14 January 2027 and Kerala Milad-un-Nabi
  14 August 2027).
- Conflicts are kept visible instead of silently resolved. These 2027 rows remain
  `review-needed`, with the other date in `altDate`:
  - Chingam 1: **18 Aug** (17 Aug alternative)
  - Vishu: **15 Apr** (IMD festival list says 14 Apr)
  - Kerala Deepavali: **28 Oct** (29 Oct alternative)
  - Uttarayan: **14 Jan** (15 Jan alternative)
  - Gujarat Dussehra: **9 Oct** (10 Oct alternative)
  - Dev Diwali: **13 Nov** (14 Nov alternative)
- Sunrise/sunset, tithi, nakshatra and month boundaries are for the reference
  location only: **Thiruvananthapuram** for Malayalam, **Ahmedabad** for Gujarati.
  The UI labels this explicitly.
- Native-script orthography and cultural copy have **not yet been signed off by a
  native reviewer**. That is a release gate, not a claim we can make from code.

Full audit trail, page-level citations and the source registry:
[docs/accuracy-notes.md](docs/accuracy-notes.md) ·
[docs/sources.md](docs/sources.md) ·
[docs/calendar-data-spec.md](docs/calendar-data-spec.md) ·
[content/reference/research-summary.md](content/reference/research-summary.md).

---

## Architecture

```
.
├── android/app/                one Android app, 32 future product flavours
│   └── src/main/java/com/bharatcalendar/
│       ├── data/               Room entities/DAO, seed importer, DataStore settings
│       ├── model/              settings, dataset metadata, region config
│       └── ui/                 Compose theme, copy catalogues, screens, components
├── calendar-pipeline/          Python + Skyfield data production engine
├── content/
│   ├── malayalam/              canonical 2026–2028 seed + CSV/SQLite QA artifacts
│   ├── gujarati/
│   └── reference/              2027 festival CSVs, official-list corrections, sources
├── docs/                       contract, accuracy notes, sources, UI/branching notes
├── tests/pipeline/             178 pytest checks
├── tools/validate_seed.py      independent contract validator for app seeds
├── screenshots/                rendered screens (Robolectric native graphics)
├── branding/                   supplied logo concepts + derived launcher/store assets
├── dist/                       checksums + release notes (APKs live in GitHub Releases)
├── CONTRIBUTING.md             branch model, data-accuracy gates, review rules
└── ci/github-actions/          ready-to-activate CI + per-app release workflows
```

### Branches and releases

- `main` — the shared foundation and both reference flavours.
- [`app/malayalam`](https://github.com/cyberkunju/calendar/tree/app/malayalam) and
  [`app/gujarati`](https://github.com/cyberkunju/calendar/tree/app/gujarati) —
  release branches for each product, not divergent code forks.
- Signed APKs live in
  [GitHub Releases](https://github.com/cyberkunju/calendar/releases), never in Git.
  See [docs/branching.md](docs/branching.md) for the reasoning and the release
  commands.

Key choices:

- **Room is the runtime source of truth.** The app ships versioned JSON and imports
  it exactly once into Room in a transaction. This avoids the Room prepackaged-
  database identity-hash trap while keeping startup offline and instant (≈1,200 rows).
- **User data is separate.** Preferences and favourites live in DataStore, so future
  dataset updates cannot erase them.
- **No backend, no account; calendar data needs no network.** Today, 2027 and the
  adjacent year transitions work without connectivity. Only the Horoscope tab (and
  its optional translation) uses `INTERNET`.
- **Your own events, widgets and reminders.** Events (and birthdays by star or
  tithi) are kept in the app's preferences, included in Android backup like saved
  days. Reminders use an exact alarm and ask for notification permission only when
  one is switched on. The Today and Month widgets are plain `RemoteViews`, with no
  extra library.
- **One shared UI, regional identity.** Accent colour, script, date rules, festival
  data and launcher identity are flavour inputs; the navigation and accessibility
  behaviour are shared.
- **Print type, not anonymous UI type.** Each flavour bundles Noto Serif
  Malayalam or Noto Serif Gujarati (OFL) for display text, while body copy stays
  sans for readability. Icons are one outline set
  (Tabler, MIT) plus an oil lamp drawn for this app; see [docs/icons.md](docs/icons.md). Font license files ship in Android assets and in
  [`licenses/`](licenses/).
- **Regional launcher identity.** The supplied Malayalam/Gujarati calendar-cover
  artwork is used as the adaptive launcher icon and as the About mark. It is
  rounded-cropped and derived into 432 px foregrounds and 512 px store icons
  rather than shipping the 2 MB originals; Android 13 monochrome icons use a
  clean calendar-page vector. See
  [`docs/branding-notes.md`](docs/branding-notes.md).
- **Data production is Python-only.** The phone never calculates astronomy at
  runtime, which keeps low-end devices fast and consistent.

See [docs/technical-contract.md](docs/technical-contract.md) and
[docs/ui-api.md](docs/ui-api.md).

---

## Verification

Run:

```powershell
$env:PYTHONPATH = "$PWD\.pylibs;$PWD\calendar-pipeline"
python -m pytest tests/pipeline -q
python tools\validate_seed.py --full content\malayalam\calendar-2027.json content\gujarati\calendar-2027.json
.\scripts\gradle.ps1 :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest
```

Data checks for dataset revision `.5`:

| Check | Result |
|---|---|
| Pipeline pytest | **178 passed**, ~45 s |
| Independent seed validator | 2 × 1,096 days, 76/93 festivals, 47 sources, full coverage |

Android build, unit-test, lint and emulator results from earlier releases are recorded
in [docs/verification.md](docs/verification.md).

Evidence and limitation notes: [docs/verification.md](docs/verification.md) and
[docs/device-testing.md](docs/device-testing.md).

### Device testing

The bundled Android 16 emulator now boots under WHPX. v1.1.3 was installed and
exercised on it; device testing found and fixed four issues (Gujarati month-start
duplicate, dark-mode masthead contrast, grid text truncation, selected-cell
contrast). Device captures are in [docs/device-screenshots/](docs/device-screenshots/).

v1.2.0 followed a five-track deep audit (data, UI/UX, accessibility/i18n, state,
performance) — 120 findings, with the critical and high items fixed. See
[docs/audit/README.md](docs/audit/README.md) for the index and disposition.

**v2.1.3 — data and UI pass.** Festival dates and holiday flags were corrected
against government holiday lists (dataset `.5`). Month cells, dialogs and sheets
now fit large text, short screens and long festival names. Both flavours were
exercised on the emulator; see [docs/device-testing.md](docs/device-testing.md).

**v2.1.2 — glyph centring.** The rashi glyph in the horoscope heading is lifted 1.5 dp so its ink sits optically centred on the two-line heading (measured within 0.6 dp for Aries and Cancer).

**v2.1.1 — horoscope polish.** The round zodiac emblem on the horoscope heading is gone; the selected rashi's own glyph (♈ … ♓) now takes that 54 dp slot, large and optically centred. The masthead calendar mark and gear are now quiet flat cream icons instead of the gradient versions.

**v2.1.0 — horoscope + illustrated icons.** A fourth bottom tab shows daily,
monthly and yearly readings for all 12 rashis from the public kexhost API. The API
is English-only, so the app machine-translates the reading into Malayalam or
Gujarati when the app language is native, caches the translation, and falls back to
English with a note if translation fails. Readings are cached for offline use; an
error card with Retry appears when offline with no cache. This adds the INTERNET
permission (horoscope + translation only — the calendar stays offline). See
[docs/horoscope.md](docs/horoscope.md).

The generic Material glyphs are replaced by a hand-drawn, multi-colour icon set in
the red / gold / cream palette: a tear-off calendar, a golden sun, a brass diya and
a zodiac wheel in the bottom bar; a calendar brand mark and an ornate gold gear in
the masthead; a 64-unit zodiac emblem on the horoscope screen; gold star, share,
search, info and chevron art elsewhere. See [docs/icons.md](docs/icons.md).

**v2.0.0 — clean white calendar, single-screen month.** The cream paper look is
replaced by a pure-white page with red ink and a red masthead (near-black dark
mode). The month page now fits one screen without scrolling: compact today bar,
month masthead with a Today pill, era/counts line, tappable key-date chips, a
height-filling ruled table, compact legend and an info sheet. Swipe left/right to
change month; tap the month title to jump; tap ⓘ for marks, tips and data. See
[docs/design-v2.md](docs/design-v2.md).

**Still not verified:** a physical phone (OEM launcher masks, low-end cold start,
real touch latency), Android 8–12, and native-speaker sign-off. Those remain the
next release gates.

---

## What is next

1. Native-speaker review of the two datasets and UI copy; close the `review-needed` rows.
2. Re-verify 2027 against the Saka 1949 Rashtriya Panchang when it publishes.
3. Add a
   multi-city sunrise/sunset selector (the data contract already supports adding a
   location profile).
4. Turn the remaining 30 regional profiles into flavours only after each has a
   genuine regional dataset and reviewer; follow the Play "minimum functionality"
   policy, as the blueprint warns.
5. Add screenshot + accessibility instrumentation tests on real devices/emulators
   and a low-end benchmark profile.

The shared foundation is deliberately boring where it should be: simple navigation,
one source of truth, one date contract, calm typography, and no network dependency.





