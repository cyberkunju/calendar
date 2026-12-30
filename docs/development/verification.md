# Verification record

## All editions (2026-12-30)

| Check | Result |
|---|---|
| Pipeline tests | 178 passed |
| Android unit and screenshot tests (Malayalam, Gujarati) | 88 passed |
| Lint (Malayalam, Gujarati, Hindi, Urdu) | no errors |
| Release APK and bundle for all 32 apps | built; APKs 1.8 to 2.0 MB |
| Emulator | see [device testing](device-testing.md) |
| Folder reorganisation | data rebuilds unchanged from the new paths |

Not verified: native-speaker review, a physical phone, and dates of the 30 new editions beyond the
spot check in [data](../data/README.md).

The record below is for v2.1.3 on 2026-12-29. Its paths are the ones used then.

# v2.1.3 (2026-12-29)

Environment: Windows 11, AMD Ryzen 7 7840HS, JDK 21.0.13, Android SDK 36
(platform `android-36`, build-tools `36.0.0`), AGP 8.13.2, Gradle 8.13,
Kotlin 2.2.21, Compose BOM 2025.10.01, Room 2.8.3.

## 1. Data pipeline

```
$env:PYTHONPATH="$PWD\.pylibs;$PWD\calendar-pipeline"
python -m pytest tests/pipeline -q
```

Result: **178 passed, 0 failed, 9 warnings in 40 s**. Warnings are a Skyfield
NumPy 2.5 deprecation inside the astronomy library, not our code (plus one dash
pytest plugin warning in the host environment).

Datasets (revision `.5`, generator 1.2.2):

| Region | Days | Festivals | Sources | Coverage | Verification |
|---|---:|---:|---:|---|---|
| Malayalam | 1,096 | 76 | 47 | 2026-01-01..2028-12-31 | calculated-and-cross-checked |
| Gujarati | 1,096 | 93 | 47 | 2026-01-01..2028-12-31 | calculated-and-cross-checked |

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
| Malayalam | CalendarDataRobolectricTest | 11 | PASS |
| Malayalam | HoroscopeBehaviourTest | 5 | PASS |
| Malayalam | HoroscopeRepositoryTest | 6 | PASS |
| Malayalam | HoroscopeViewModelTest | 2 | PASS |
| Malayalam | ScreenshotTest | 7 | PASS |
| Gujarati | CalendarDataRobolectricTest | 11 | PASS |
| Gujarati | HoroscopeBehaviourTest | 5 | PASS |
| Gujarati | HoroscopeRepositoryTest | 6 | PASS |
| Gujarati | HoroscopeViewModelTest | 2 | PASS |
| Gujarati | ScreenshotTest | 7 | PASS |

Anchors verified include 2027-01-15 Makaram 1 / Uttarayan, 2027-08-18 Chingam 1,
2027-09-12 Thiruvonam, 2027-10-29 Diwali and 2027-10-30 Bestu Varas / VS 2084.
The runtime tests also verify dataset-version replacement and the presence of the
three calculated day-segment fields.

## 3. Screenshots

`ScreenshotTest` renders the real Compose screens inside the real vermilion
masthead, footer navigation and regional theme through Robolectric native
graphics. Fourteen PNGs are in `screenshots/`:

- `<flavour>-calendar-light.png`
- `<flavour>-calendar-dark.png`
- `<flavour>-calendar-large-text.png`
- `<flavour>-today-light.png`
- `<flavour>-festivals-light.png`
- `<flavour>-horoscope-light.png`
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

- Lint: **0 errors, 21 warnings** in both flavours (20 dependency-version advisories + 1 `ObsoleteSdkInt` on `mipmap-anydpi-v26`, required by AGP for adaptive icons).
- Both release builds succeed with R8 and resource shrinking.
- Unsigned v2.1.3 release APK size: **1,966,065 bytes** (Malayalam) /
  **1,971,173 bytes** (Gujarati), including the `.5` dataset, Noto Serif
  regional font, custom illustrated icons and replacement core vectors (no
  `material-icons-extended`). Screenshots do not ship. Not yet signed or tagged.
- Debug APK: ≈20 MB.
- Previous signed release (v2.1.2, local demo key, v2 + v3 signatures):
  `malayalam-v2.1.2` (`6d1ff26`) and `gujarati-v2.1.2` (`dbcfd75`):

```
4ec5a94f0367f4e534bcc4932622f478b0856e3584cab89c5bb218a06bcacb74  GujaratiCalendar-2027-v2.1.2-release.apk
4c91e16bee6da4b21bd58454b37685371ff83c1b107faed6bf5ae4b73fd44f3c  MalayalamCalendar-2027-v2.1.2-release.apk
```

## 5g. v2.1.3 — full audit fix pass (2026-12-28)

- **Horoscope:** fresh cache hits return `offline = false`; `HoroscopeViewModel` is
  scoped lazily to the Horoscope tab (no startup network calls) and reads
  `settingsFlow` directly (no spurious translation calls for English-mode users);
  `Retry` forces refresh only once; `kotlinx.serialization.json` replaces `org.json`;
  `CancellationException` propagated; batched atomic LRU translation cache; <=450-char
  sentence chunking; partial-translation detection; typed `HoroscopeError` messages;
  `FlowRow` heading with baseline alignment; 48 dp rashi chips; 11 sp chips.
- **Calendar & state:** thread-safe `CalendarRepository` recovery with `Mutex` +
  immutable `DbHolder`; `followingToday` persisted in `SavedStateHandle`; single shared
  `datasetInfoState`; `settingsLoaded` gate avoids cold-start default flash;
  2026 / 2027 / 2028 / All year switcher on Festivals tab with live regions and
  scroll-to-top; error & out-of-range states in `DayDetailSheet`; short-viewport scroll
  fallback in `MonthGrid`; collapsible source registry and honest v2.1.3 edition note
  in Settings; honest `aboutOffline` and English `horoscopeSourceEnglish` copy.
- **Accessibility & build:** 48 dp touch targets across controls, 11 sp eyebrow floor,
  `selectableGroup()` on `CalendarBottomBar`, `heading()` and `mergeDescendants` on
  `PrintAlmanac`, `calendar.db` dropped from backup rules, dead components/drawables
  and `material-icons-extended` removed, `mipmap-anydpi-v26` includes `<monochrome>`
  (removing `mipmap-anydpi-v33`), zero compiler warnings.
- **Datasets (`.4`, generator `1.2.1`):** conflict `notes` propagated to all 2026/2028
  `review-needed` rows; 2027 `MOON-SIGHTING` observances inherit sighting descriptions;
  Adhika-Kartak guard in `gujarati.py` and `_kartak_start`; refined `classical_month`
  selection; `segments.py` docstring aligned; 162 pytest checks pass.
- **Tests:** fixed `മേശ രാശി` → `മേടം രാശി` in `ScreenshotTest.kt`; added
  `HoroscopeRepositoryTest` (6), `HoroscopeViewModelTest` (2), and 2 new checks in
  `CalendarDataRobolectricTest` (11). Total: 26 tests per flavour (52), all passing.

## 5h. v2.1.3 — data and UI pass (2026-12-29)

- **Data (`.5`, generator 1.2.2):** festival rules and holiday flags corrected
  against the Gujarat and Kerala government holiday lists; native descriptions
  added; review-needed rows carry the other date in `altDate`.
- **Month grid:** names shrink or wrap between words, whole lines drop when a cell
  is full, and landscape, short screens and large text scroll the page.
- **Text size:** dialogs and sheets keep the in-app text size.
- **Language:** review-needed days explain the alternate date in the reader's
  language; research notes are no longer shown.
- **Schema v4:** adds `festival.altDate`. Room reseeds from the bundled data on
  upgrade. Favourites live in DataStore and survived an upgrade from the published
  v2.1.2.
- **Tests:** 31 per flavour (62), all passing. Lint: 0 errors, 21 warnings.
- **Emulator:** see [device-testing.md](device-testing.md).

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
120 findings; the index and disposition is [audit/README.md](../history/audit/README.md). The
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

Deferred items are listed in [audit/README.md](../history/audit/README.md).

## 5c. Design v2 — clean white calendar, single-screen month (v2.0.0)

- **Theme**: pure white page (`#FFFFFF`), ink `#161616`, red accent, light-grey
  rules; dark mode near-black `#0E0E0F` with deep-maroon masthead. The cream/beige
  paper palette is gone. See [design-v2.md](../history/design-v2.0.md).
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

## 5d. v2.1.0 — horoscope, realistic almanac grid, illustrated icons

**Horoscope (both flavours).** Fourth bottom tab (ഫലം / ફળ / Horoscope) reading
`https://kexhost.com/api/astro/` for 12 rashis × daily / monthly / yearly.

- Daily: positive, negative, career, love, health, tarot (card + body + career +
  love + health), lucky colour + lucky number. Monthly: 7 sections. Yearly: 10
  sections. All parsed from the live API shapes (verified against the real
  responses on 2026-12-26).
- **Adaptive language:** English mode shows the API text; Malayalam/Gujarati app
  machine-translates the reading (Google Translate `client=gtx`, MyMemory fallback)
  and caches each string by language + SHA-256. Switching language in Settings
  re-renders the reading in the new language. Translation failure falls back to
  English with a visible note.
- **Cache / offline:** raw responses cached (daily 3 h + same IST date; monthly /
  yearly 6 h); network failure falls back to the cached reading with an "Offline
  copy" note; no cache → error card with Retry. 503 → "not ready" error.
- **Emulator (Android 16, 1080×2400):** daily, monthly and yearly fetched and
  translated to Malayalam; rashi switch to Leo; English mode; airplane-mode error
  card for an uncached sign; cached Leo yearly shown offline. Empty crash log.
- **Tests:** `horoscopeScreen` screenshot test per flavour (7 screenshots per
  flavour, 14 PNGs); 9 runtime + 7 screenshot tests per flavour, 0 failures.
- **Permission:** `android.permission.INTERNET` added (horoscope + translation
  only). No account, analytics or location.

**Realistic almanac grid.** Month cells now show numeral (34 sp; 30 sp in 6-row
months) → traditional day → festival (red, up to 2 lines) → nakshatra → tithi (red
for Purnima/Amavasya); fine print 10 sp stepping to 9 / 8.5 sp for the longest
names; darker rules; bolder weekday header; today bar removed so the table gets the
full height. Verified on the emulator for December 2026 (5 rows) and January 2027
(6 rows) — still one screen, no scrolling.

**Illustrated icons.** 20 new vector drawables (`docs/icons.md`): tear-off
calendar, sun, diya, zodiac wheel (bottom bar); calendar brand mark + gold gear
(masthead); 64-unit zodiac emblem (horoscope heading); gold star filled/outline,
share, search, info, chevrons. Rashi glyphs ♈…♓ (text presentation) in the chips
and heading. Verified in light and dark themes on the emulator and in the
Robolectric screenshots for both flavours.

## 5e. v2.1.1 — horoscope heading polish

- The circular zodiac emblem (`ic_horoscope_emblem.xml`) was removed. The selected
  rashi's own glyph (46 sp, vermilion) now occupies the same 54 dp slot at the left
  of the reading heading, optically centred against the two-line heading with a
  1 dp downward nudge (measured: glyph ink centre vs text-block ink centre within
  ~1 dp for ♋ and ♈).
- Masthead icons quieted: `ic_topbar_logo.xml` is now a flat cream calendar outline
  with two binding rings, a header rule and a gold "1"; `ic_topbar_settings.xml` is
  a flat cream gear with a cut-out hub.
- Emulator (Android 16, 1080×2400): Cancer heading, Aries daily reading, calendar
  with quiet masthead — verified; empty crash log. Robolectric screenshots
  regenerated for both flavours (7 per flavour); 9 runtime + 7 screenshot tests per
  flavour, 0 failures.

## 5f. v2.1.2 — glyph optical centring

Measured on-device (pixel ink bounds of the glyph vs the heading's name + rashi
line): the glyph ink sat +2.1 dp (Aries) to +5 dp (descender glyphs) below the
heading ink centre. The glyph is now lifted 1.5 dp (`Modifier.offset(y = (-1.5).dp)`).
After: Aries −0.6 dp, Cancer −0.2 dp. All twelve rashis measured; the remaining
spread is ±2 dp (descender glyphs ♌ ♍ ♏ ♑ sit slightly lower by design).

## 6. Emulator run (v1.2.0, 2026-12-25)

The bundled Android 16 (API 36) emulator booted under WHPX. Both release APKs were
installed and exercised: cold launch, month grid, day page, favourite toggle,
Android Sharesheet, month navigation, festival search, language switch, dark mode,
extra-large text and launcher icon. `logcat -s AndroidRuntime:E` stayed empty.
Device testing found and fixed four issues: Gujarati month-start banner duplicate,
dark-mode masthead contrast, grid text truncation, selected-cell contrast. Full
report: [device-testing.md](device-testing.md); captures in
[device-screenshots/](../screenshots/device/).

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
4. **Unresolved date conflicts** remain `review-needed`. In 2027: Chingam 1
   (18 vs 17 Aug), Vishu (15 vs 14 Apr), Kerala Deepavali (28 vs 29 Oct),
   Uttarayan (14 vs 15 Jan), Gujarat Dussehra (9 vs 10 Oct) and Dev Diwali
   (13 vs 14 Nov).
5. **No widget or reminders yet.** Milestone 1 explicitly omits them rather than
   shipping placeholder controls.

## 8. Reproduction shortcuts

- Root README: [../README.md](../README.md)
- Pipeline README: [../calendar-pipeline/README.md](../../calendar-pipeline/README.md)
- Accuracy audit: [accuracy-notes.md](../data/accuracy-notes.md)
- Source registry: [sources.md](../data/sources.md)
- Data specification: [calendar-data-spec.md](../data/calendar-data-spec.md)
- Redesign research: [ui-redesign-research.md](../history/ui-redesign-research.md)
- Device testing: [device-testing.md](device-testing.md)
- Branch model: [branching.md](branching.md)
