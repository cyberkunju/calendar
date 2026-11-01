# UI design review — India Calendar 2027 (Compose / Material 3)

Owner: `android-ui` (task-3). Scope: `android/app/src/main/java/com/bharatcalendar/ui/**`
except `CalendarViewModel.kt`, plus this `docs/ui-review/` folder.

Status: **compile-verified and assembled for both flavours**; runtime appearance and
data content are not visually verified yet (no seed JSON in `content/` and the bundled
emulator cannot boot in this sandbox — see Verification).

---

## 1. What was built

```
ui/
├── IndiaCalendarApp.kt              root: theme, strings, Scaffold, 4 routes, global sheet
├── CalendarViewModel.kt             (owned by Lead — untouched; retry() consumed read-only)
├── theme/
│   ├── CalendarColors.kt            paper/ink palette + generated M3 scheme + contrast guard
│   ├── CalendarTypography.kt        serif display/headline, sans body, shapes
│   └── CalendarTheme.kt             MaterialTheme + text scale + system-bar appearance
├── copy/
│   ├── Copy.kt                      typed Copy/AppCopy catalogs: Malayalam + Gujarati
│   ├── AppStrings.kt                mode resolution, names, dates, descriptions, share text
│   ├── CopyText.kt                  bilingual text composable (native primary + EN secondary)
│   └── ...
├── navigation/CalendarDestinations.kt  routes + bottom destinations
├── components/
│   ├── CalendarTopBar.kt            auto-height top bar, Settings action / Back
│   ├── CalendarBottomBar.kt         custom auto-height bar: Calendar · Today · Festivals
│   ├── TodayStrip.kt                today strip, Today hero, HolidayBadge, MonthHeader
│   ├── MonthGrid.kt                 Sunday-start 7-column grid + legend
│   ├── DayCell.kt                   numeral, native sublabel, dot, today ring, selection
│   ├── MonthYearPickerDialog.kt     year stepper + 12 month radio cells
│   ├── FestivalRow.kt               list row, detail block, holiday badge, verification
│   ├── InfoRows.kt                  label/value rows, panchang rows
│   ├── ErrorStates.kt               global error banner + error card with retry
│   ├── LoadingSkeletons.kt          static skeletons (no shimmer / no infinite motion)
│   ├── EmptyStateCard.kt            out-of-range / no-results state
│   ├── PaperCard.kt, SectionHeading.kt
├── screens/
│   ├── CalendarScreen.kt
│   ├── DayDetailSheet.kt
│   ├── TodayScreen.kt
│   ├── FestivalsScreen.kt
│   └── SettingsScreen.kt
└── util/ShareText.kt                Android Sharesheet helper
```

Exact root signature required by `docs/ui-api.md`:

```kotlin
@Composable
fun IndiaCalendarApp(viewModel: CalendarViewModel, regionConfig: RegionConfig)
```

`MainActivity` is unchanged and calls it. The UI reads only public `CalendarViewModel`
state/actions; it never touches Room, DataStore, assets or `BuildConfig` directly.

---

## 2. Design system

### 2.1 Palette (contract: paper `#FBF7EF`, dark `#151412`, regional accent)

Neutrals are fixed constants; accent roles are **derived from `RegionConfig`** so a
flavour can never ship a mismatched scheme:

- `primary` = regional accent (`#0F5B52` teal / `#2C3E77` indigo)
- `primaryContainer` = 16 % accent over paper (light) / 36 % over night surface (dark)
- `secondary` = regional secondary accent (`#B7791F` gold / `#C26A1B` saffron), darkened
  only as far as needed to reach 4.5:1 when used as text
- `tertiary`, `error`, `outline`, `surfaceContainer*` and inverse roles are all generated
  from the same inputs, so both flavours and both themes stay coherent.

Every text-bearing role is passed through `readableOn(...)`, which lerps toward
black/white until WCAG 4.5:1 is met (non-text ring/dot roles use 3:1). Measured results
from the shipped algorithm:

| pair (worst flavour) | light | dark |
|---|---|---|
| onBackground / background | 15.86 | 14.84 |
| onSurfaceVariant / background | 7.30 | 9.90 |
| onPrimary / primary | 7.96 | 7.94 |
| onPrimaryContainer / primaryContainer | 7.98 | 10.43 |
| secondary / background (gold text) | 4.89 | 10.47 |
| onSecondaryContainer / secondaryContainer | 5.44 | 10.66 |
| festival dot / background (graphic ≥3:1) | 5.58 | 11.16 |

Note: the contract's gold/saffron secondaries are **not** 4.5:1 on paper as-is
(`#B7791F` on `#FBF7EF` ≈ 3.4:1), so they are used verbatim for container fills and
darkened for text; the printed calendar look is preserved without failing contrast.

### 2.2 Typography and text scale

- Serif (`FontFamily.Serif` → system Noto Serif, with Noto Sans script fallback):
  Gregorian display numerals, month title, hero day, festival date badges, sun times.
- Sans (`FontFamily.Default` → system Noto Sans Malayalam / Gujarati): all body copy,
  labels, headings in native script.
- `TextSizeOption` is applied by overriding `LocalDensity.fontScale` with
  `systemFontScale × option.scale` (1.0 / 1.15 / 1.30). Nothing uses a hard-coded text
  height; screens scroll and cards/rows grow.

### 2.3 Edge-to-edge and system bars

`enableEdgeToEdge()` stays in `MainActivity`. `CalendarTheme` runs a `SideEffect` that
sets, from the **app** theme, not the system theme:

```kotlin
WindowCompat.getInsetsController(window, view).apply {
    isAppearanceLightStatusBars = !darkTheme
    isAppearanceLightNavigationBars = !darkTheme
}
```

On API 26–28 the navigation bar colour is set to the app paper/night colour (those
versions cannot be fully edge-to-edge). Top bar applies `statusBarsPadding()`;
bottom navigation applies `WindowInsets.navigationBars`; Scaffold supplies the
remaining content insets.

---

## 3. Navigation and state

- Navigation Compose routes: `calendar`, `today`, `festivals`, `settings`.
- Bottom bar has exactly the three required destinations, custom-built (auto-height)
  so bilingual labels and 130 % text do not clip; each item is ≥56 dp tall, 48 dp icon
  target, `Role.Tab` + `selected` semantics.
- Tab switching uses `popUpTo(startDestination){saveState=true}` + `restoreState=true`
  + `launchSingleTop`, so per-tab state (scroll, picker) survives for the session.
- Settings is reached only from the top-bar Settings icon and gets a top-bar Back arrow;
  the bottom bar is hidden on the Settings route.
- Month, today, search query and filter live in the view model, so they survive
  navigation and configuration changes.
- One day-detail sheet is hosted at the root: it can be opened from a grid cell, from a
  festival row on the Festivals screen, or from the Today hero. Its "View month" action
  sets the VM month, closes the sheet and switches to the Calendar tab.

---

## 4. Screens

### Calendar
1. **Today strip** (`primaryContainer`): "Today", full civil date, native traditional
   date, first festival with dot; tap → Today tab; skeleton line while seeding.
2. **Month header**: `‹ Month Year ›`, month title is the picker button
   (`chooseMonthYear` click label), chevrons are 48 dp with month content descriptions,
   disabled at dataset coverage edges.
3. **Go to today** appears only when browsing away from the current month.
4. **Grid**: Sunday-first, 7 columns, large serif Gregorian numeral, native traditional
   sublabel (month name included when a traditional month starts), festival dot, today
   ring (`1.5 dp` primary), selected fill (primary) while its detail sheet is open.
   Cells merge descendants and expose one spoken description containing the civil date,
   traditional date, weekday, "today", public holiday and every festival name — the dot
   is never the only carrier of meaning.
5. **Legend** under the grid explains dot and ring in words.
6. States: calm static skeleton while the seed/Room read runs, error card with honest
   Retry (`viewModel.retry()`), out-of-coverage empty card naming the dataset range.

### Day detail sheet
Full civil date (weekday included) as heading, favourite star toggle
(`IconToggleButton`, 48 dp, state-dependent description), explicit weekday and
public-holiday chips, traditional-date panel, panchang rows only when present (otherwise
a "not available for this day" line), festivals with reviewed descriptions + holiday
marker + verification label, data-status footer, calculated-panchang/reference-location
footnote, Share via the Android Sharesheet, and View month.

### Today
Very large serif Gregorian day with month/year and weekday, traditional date panel,
today's festivals (description + holiday marker), panchang rows, sunrise/sunset card
with explicit caption `"… calculated for {referenceLocation} (IST)"` (from
`DatasetInfo.referenceLocationName`; never invented), and a full-width View month
action. The hero is tappable and opens the day sheet.

### Festivals
Search field matching native **and** English names (VM does the filtering), clear icon,
All/Holidays/Cultural chips (single-line bilingual labels via `compact()`), visible
count, list grouped by Gregorian month. Month header jumps the calendar to that month;
rows show date badge, native name with English secondary (bilingual), Gregorian +
traditional date and a textual public-holiday badge, and open the day sheet. Empty
states distinguish "no search results" from "nothing in this filter" and offer the
matching reset action.

### Settings
Real controls only: language (native / English / bilingual), theme (system / light /
dark), text size (normal / large / extra-large) as radio-semantics rows with 52 dp
targets; read-only dataset card (ID, verification, coverage dates, generated date,
contents counts, reference location); About card stating that panchang values are
calculated, that the app is offline-only, and the dataset coverage. No fake toggles.

---

## 5. Localization strategy

- `ui/copy/Copy.kt` holds a typed `AppCopy` catalogue (one field per string, `Copy(native,
  english)`) with complete Malayalam and Gujarati sets; English is shared writing.
- `AppStrings` resolves NATIVE / ENGLISH / BILINGUAL:
  - NATIVE → native script only;
  - ENGLISH → English only;
  - BILINGUAL → native primary plus a smaller English secondary line for labels and
    dates; tight controls use a single-line `native · English` form.
- Gregorian month/weekday names are localized; **traditional** dates, months, tithi,
  paksha, nakshatra, festival names/descriptions are taken verbatim from `DayEntity` /
  `FestivalEntity` (no transliteration, no conversion of native strings).
- Dataset status strings (`verified`, `calculated`, `review-needed`,
  `calculated-and-cross-checked`, `reference-verified`) are mapped to localized labels;
  unknown values render as "unknown"/"unavailable" rather than guessing.

---

## 6. Accessibility checklist

| Requirement | Implementation |
|---|---|
| 48 dp targets | 48 dp icon buttons; 52 dp settings/festival/group rows; 56 dp nav items; 58 dp min day cells; M3 chips/buttons keep 48 dp touch expansion |
| Icon-only descriptions | prev/next month & year, settings, back, banner dismiss, clear search, favourite toggle (state-dependent), share (also has a text label) |
| Headings | month title, section headings, empty/error card titles, day-sheet date |
| No colour-only meaning | festival dot has legend + spoken text; today ring has legend + "today" in description; selection also sets semantic `selected`; holidays always have a text badge |
| Large text | whole screens scroll; cards/rows/bars auto-height; no fixed text heights; top bar and bottom bar are custom auto-height; only the Serif *numeral* is single-line (numerals never wrap) |
| Contrast | generated scheme enforces ≥4.5:1 for text (measured table above); graphic roles ≥3:1 |
| Motion | no infinite animations and no custom animations; static skeletons; only standard Material ripples and the M3 bottom-sheet entrance are inherited |
| Screen readers | merged cell/row semantics with full descriptions; `liveRegion` on loading/error surfaces; decorative icons have `null` descriptions |

Known gap: seven columns on a 320 dp-wide device give ≈43–45 dp cell width. The
contract's 7-column printed-calendar layout makes 48 dp per cell geometric impossible
below ~352 dp; on current phone widths (360 dp+) cells are ≥48 dp. Recorded rather than
hiding it by shrinking the grid.

---

## 7. Loading / error / empty states

| Surface | Loading | Error | Empty |
|---|---|---|---|
| Calendar grid | static 7×5 skeleton + skeleton today strip | error card: title, explanation, technical message, Retry | "outside the bundled data range" + coverage range + Go to today |
| Today | heading/hero/card skeleton | error card with Retry | traditional date/panchang shown as "unavailable" when the day row is absent |
| Festivals | static row skeleton | error card with Retry | search vs filter vs dataset empty, with reset action |
| Settings dataset | loading line + skeletons | falls back to "unavailable" per field | n/a |
| Global | — | dismissible `errorContainer` banner (liveRegion polite) with technical detail | — |

Skeletons are static (no shimmer / pulse) so nothing animates indefinitely while the
one-time seed import runs.

---

## 8. Verification

Commands run from the workspace root with the project helper:

```powershell
.\scripts\gradle.ps1 :app:compileMalayalamDebugKotlin   # BUILD SUCCESSFUL
.\scripts\gradle.ps1 :app:assembleMalayalamDebug :app:assembleGujaratiDebug  # BUILD SUCCESSFUL
.\scripts\gradle.ps1 :app:lintMalayalamDebug            # BUILD SUCCESSFUL
```

APKs produced:

- `android/app/build/outputs/apk/malayalam/debug/app-malayalam-debug.apk`
- `android/app/build/outputs/apk/gujarati/debug/app-gujarati-debug.apk`

Lint: 0 lint errors in `com/bharatcalendar/ui`; the 3 project errors reported by lint
are pre-existing and outside this task's scope (`android:windowLightNavigationBar`
minSdk in `res/values/themes.xml` + `local.properties` escaping). The two
`ModifierParameter` style warnings in this tree were fixed.

Not verified visually:

- **No calendar seed JSON exists yet** (`content/malayalam`, `content/gujarati` are
  empty as of this review), so only the graceful first-launch error/empty paths can be
  exercised at runtime; grid, festivals, panchang and share content need the generated
  dataset.
- The bundled emulator image cannot boot inside this sandbox (the pre-made AVD points at
  a missing `android-37.0` image; a replacement AVD on the installed `android-36`
  image initialises graphics and then exits before adb attach). No screenshots were
  captured; no UI instrumentation tests were added because test sources are outside this
  task's write scope.

## 9. Follow-ups / risks

1. After the data team lands `content/<region>/calendar-2027.json`, re-run
   `assembleMalayalamDebug` + `assembleGujaratiDebug`; the sync tasks will copy the seed
   into the APK assets and the grid/festival/panchang paths become data-exercised.
2. Traditional-date sublabels longer than a cell ellipsize at 130 % text (full value is
   always in the spoken description and the day sheet). Acceptable for a printed-style
   grid, but worth a device check.
3. The M3 `ModalBottomSheet` entrance/dismissal uses Material's standard spring; the
   contract asks for ≤200 ms motion. No custom or infinite animation was added, but the
   sheet motion itself is framework-owned. A custom sheet with a 180 ms tween is the
   fallback if the lead reads the motion rule strictly.
4. System font scale beyond ~1.6 combined with the Extra-large option makes the grid
   pages tall rather than clipped; verify on a real large-font device during QA.
5. `DayDetailSheet` is hosted at the app root; when opened from Festivals it overlays
   that tab by design (the sheet is a day detail, not a festival detail). Confirm this
   interaction is wanted in review.
