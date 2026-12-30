# Performance, Build & Release-Engineering Audit — India Calendar 2027 v1.1.3

Audit date: 2026-12-25 · Branch: `app/gujarati` @ `4fe4e00` (`gujarati-v1.1.3`) · Scope: Android app, Gradle build, CI/release, tests.
Method: read-only inspection of sources, git history, `dist/` and `releases/` APKs, `android/app/build/**` outputs/reports, and the existing lint/test XML. No Gradle invocation, no source edits, no device/emulator run. Everything in **Measurements** is directly observed from artifacts; anything labelled *estimate* is reasoning, not a measurement.

---

## Summary

The app itself is in good shape for its size: R8 + resource shrinking are on, the release APK is a single 2.65 MB dex plus a 115 KB-compressed JSON seed, no keystore or secret is committed, checksums match, and all 22 Robolectric tests and 150 pipeline tests pass. Nothing found here is a crash bug.

The most serious problems are in **release integrity and verification**, not in the Kotlin:

1. **The v1.1.3 APKs were not built from their release tags.** Both APKs embed VCS revision `5c6a802`, which is 3 commits behind `gujarati-v1.1.3` (`4fe4e00`) and 4 minutes older than the `fix(ui): device-testing fixes` commit `a2b29ec`. The binaries do contain the UI fixes (dex no longer contains the old `ml-IN` truncation literal that v1.1.2 had), so they were compiled from a **dirty working tree** at `5c6a802`; the same pattern exists in v1.1.2. The shipped binaries cannot be reproduced from either the tag or the embedded revision. **PERF-01**
2. **CI is inert.** `.github/` is empty (only templates under `ci/github-actions/`), `ci.yml` only triggers on `main`, and `lint { abortOnError = false; checkReleaseBuilds = false }` means lint can never fail a build. v1.1.3 was tagged and published with zero CI runs. **PERF-02**

Runtime performance is **not measured anywhere** (no Macrobenchmark, no startup timing, no frame timings; the release checklist item "cold-start measured" is unchecked). The highest-value runtime risks I can see from the code are:

- a **`TextMeasurer` created inside every `DayCell`** plus synchronous measuring during composition (35–42 measurers and up to ~84 text layouts per month screen), added by the last-minute device-testing fix; **PERF-05**
- **all destination state flows are collected at the root** (`IndiaCalendarApp`), which defeats every `WhileSubscribed(5 s)` and keeps the festival table observer alive on every tab; **PERF-06**
- the month switch emits a **stale `MonthUiState`** (new month + previous month's days) before the fresh Room result, so the whole grid is composed twice per navigation; **PERF-07**
- the grid is an **eager `Column`/`Row` of 35–42 cells with `IntrinsicSize.Min` rows**, forcing an extra intrinsic-measure pass over every cell's text; **PERF-09**
- **no application baseline/startup profile**: the merged profile is 3,313 lines of library rules and **zero** `com.bharatcalendar` rules; **PERF-03**
- first launch reads a 1.32 MB JSON as one String, parses 40,830 fields, and writes 1,249 rows inside one transaction on `Dispatchers.IO` — structurally sane, but completely unmeasured; **PERF-04 / PERF-11**.

The easiest concrete size win is **~20 % of the APK**: the two PNGs per flavour (539 KB Gujarati / 533 KB Malayalam) are stored uncompressed and account for **23.5 %** of the package. Re-encoding them as WebP q85 shrinks them to ~84–88 KB, saving **~455 KB / ~445 KB**. **PERF-08**

| Severity | Count | IDs |
|---|---:|---|
| Critical | 2 | PERF-01, PERF-02 |
| High | 9 | PERF-03 … PERF-11 |
| Medium | 9 | PERF-12 … PERF-20 |
| Low | 9 | PERF-21 … PERF-29 |

**Release verdict:** do **not** call v1.1.3 provenance-complete. The binary is very likely functionally what was tested on the emulator (it contains the fixes), but it is not buildable from the tag, never ran in CI, is signed by a demo key only, and has no recorded startup/jank numbers. A clean rebuild from `4fe4e00` (or a `v1.1.4`) with the CI/clean-tree gates in PERF-01/02 is needed before treating these checksums as authoritative.

---

## Critical

### PERF-01 — v1.1.3 APKs were built from a dirty tree; embedded revision is not the release tag
- **Severity:** Critical
- **Where:** `dist/GujaratiCalendar-2027-v1.1.3-release.apk!/META-INF/version-control-info.textproto`, same for Malayalam; tags `gujarati-v1.1.3` / `malayalam-v1.1.3`; `android/app/build.gradle.kts:19-20`; `releases/v1.1.3/release.json`
- **What is wrong:** Both v1.1.3 APKs carry `revision: "5c6a80209980d7a4d5025a0eb763329ad8ec5489"`. That is *not* the tagged source: `gujarati-v1.1.3 → 4fe4e00`, `malayalam-v1.1.3 → 7bb09d4`, and `a2b29ec` ("fix(ui): device-testing fixes — dark masthead, measured grid fitting, month-start banner") sits between the embedded revision and the tag. The binary was therefore built before the code it claims to ship was committed. Because the working tree was dirty, AGP recorded only `HEAD` and gives no way to recover the real source.
- **Evidence:**
  - Embedded revision in **both** v1.1.3 APKs (and in the matching `build/outputs/apk/*/release/*-unsigned.apk`): `5c6a80209980d7a4d5025a0eb763329ad8ec5489`.
  - Timeline (from git `%ci`): `5c6a802` committed **03:45:05**; release artifacts written **04:00:05–04:00:43** (mapping 04:00:05/04:00:33; unsigned APKs 04:00:08/04:00:35; signed APKs in `dist/` 04:00:41/04:00:43); `a2b29ec` committed **04:04:26**; merge `3943cb8` 04:04:56; `4fe4e00`/"release" commit 04:05:05; `7bb09d4` 04:04:51. Source files (`DayCell.kt`, `MonthGrid.kt`, `CalendarTheme.kt`, `build.gradle.kts`) have mtime 04:04:56, i.e. after the build.
  - `5c6a802` only touches `.gitignore`; between `gujarati-v1.1.2` and `5c6a802` there are **no Android source changes** (only docs/merge commits). Yet v1.1.3 `classes.dex` is **+3,088 bytes** (Gujarati, 2,644,472 → 2,647,560) and **+3,092 bytes** (Malayalam) larger than v1.1.2 — so the build compiled uncommitted code.
  - That uncommitted code is `a2b29ec`: v1.1.2 dex contains the literal `ml-IN` (old `BreakIterator.getCharacterInstance(Locale.forLanguageTag("ml-IN"))` truncation in `DayCell`); v1.1.3 dex does **not** (`ml-IN`: 1 → 0 in both flavours). So the dirty build did include the measured-fitting fix, but the recorded revision understates the source by 3 commits.
  - v1.1.2 has the same defect: both v1.1.2 APKs embed `fa24d92` while the tag is `e4f028c`; the logo commit `357f489` ("feat(branding): ship supplied regional logo…") comes *after* `fa24d92`, yet the v1.1.2 APK already contains `brand_logo.png` (283,919 B) and `ic_launcher_artwork.png`.
  - `releases/v1.1.3/release.json:6` records `"gitTag": "v1.1.3"`, a tag that does not exist (`git tag -l` has only `gujarati-v1.1.3`, `malayalam-v1.1.3`, and older per-flavour tags).
- **Suggested fix:** rebuild from a clean checkout of the tag in CI, not from a developer working tree. Gate the release task on `git status --porcelain` being empty; stamp the app with `git rev-parse HEAD` plus a dirty flag via `buildConfigField` and verify it matches the tag; republish v1.1.3 (or cut v1.1.4) with fresh SHA-256s; attach a build-provenance attestation (e.g. SLSA/GitHub artifact attestation or a signed `BUILDINFO` containing tag→commit→APK hash→mapping hash). Treat the current v1.1.3 checksums as local-only until rebuilt.

### PERF-02 — CI never runs on release branches/tags, and lint is configured so it can never fail
- **Severity:** Critical (release engineering)
- **Where:** `ci/github-actions/ci.yml:3-6,52-68`; `ci/github-actions/app-release.yml:12-16,44-49`; `android/app/build.gradle.kts:100-103`; empty `.github/`; `ci/README.md:3-6`
- **What is wrong:** The only workflows are templates outside `.github/workflows`, so GitHub runs nothing. Even if `ci.yml` were copied in as-is, it triggers only `push` to `main` and `pull_request` — **never `app/gujarati`, `app/malayalam`, or `*-v*` tags** — so the branch that actually shipped v1.1.3 (`app/gujarati`) and the release tag are outside CI. And `lint { abortOnError = false; checkReleaseBuilds = false }` makes the "Lint" CI step non-blocking (it succeeds with lint errors) and skips lint for release variants.
- **Evidence:**
  - `git ls-files .github` → empty; `Get-ChildItem .github -Force` → 0 entries. `ci/README.md:3-6` explains the token lacked `workflow` scope, so templates were never activated.
  - `ci.yml:3-6`: `on: push: branches: [main]; pull_request:` — no branch/tag filter for app branches. Current branch `app/gujarati`; tags `gujarati-v1.1.3`/`malayalam-v1.1.3` exist locally and were pushed, but no workflow listens.
  - `build.gradle.kts:100-103`: `lint { abortOnError = false; checkReleaseBuilds = false }`. CI (`ci.yml:57-61`) runs `lintMalayalamDebug`/`lintGujaratiDebug` as a separate step, so errors would not fail the job.
  - `release/README.md:26` still has the checklist item "activate app-release.yml" unchecked; no `.github/workflows` exists, and `app-release.yml` would only build unsigned artifacts (`app-release.yml:46-49`).
  - Verification document (`docs/verification.md`) and `release.json` therefore describe a **manual local run**, not a CI run; nothing in the repo records a CI run URL or run ID for v1.1.3.
- **Suggested fix:** commit the workflows to `.github/workflows/`; run `ci.yml` on `main`, `app/**`, and tags (`gujarati-v*`, `malayalam-v*`); add `workflow_dispatch`; make lint fail on errors (`abortOnError = true`), enable `checkReleaseBuilds = true` for release, and adopt a lint baseline only if the team accepts the existing warnings; make `app-release.yml` build *and verify* (apksigner/zipalign/sha256/size budget) on tag; add branch protection/required checks and a `concurrency` group to cancel superseded runs.

---

## High

### PERF-03 — No application baseline profile or startup profile ships; the only profile is library-generated
- **Severity:** High
- **Where:** `android/app/build.gradle.kts:111-148` (no `androidx.baselineprofile` / `baseline-prof.txt` / macrobenchmark module); `android/app/src/main/` has no `baseline-prof.txt`; `dist/...apk!/assets/dexopt/baseline.prof`
- **What is wrong:** The APK does contain `assets/dexopt/baseline.prof` (4,487 B Gujarati / 4,486 B Malayalam) and `.profm` (572 B), which looks like profile support, but it is entirely AGP-merged **library** rules. Zero lines in the merged profile reference app code, and there is no `startup.prof`. The app's own startup path — `BharatCalendarApplication.onCreate` → `CalendarSeeder` → kotlinx.serialization → Room `replaceCalendar` → `CalendarViewModel` init → Compose first frame → `DayCell` text measurement — gets no AOT/JIT profile help on first run, which is exactly where the low-end-device cold-start risk is.
- **Evidence:**
  - `android/app/build/intermediates/merged_art_profile/gujaratiRelease/mergeGujaratiReleaseArtProfile/baseline-prof.txt`: **3,313 lines**, 259,744 B, **1,373 wildcard rules**, **0 lines containing `bharatcalendar`**; content begins `# Baseline Profiles for navigation-runtime`, with rules dominated by `androidx.*` (e.g. 338 lines under `androidx`).
  - After R8 wildcard expansion, `combined_art_profile/.../baseline-prof.txt` is 8,980 lines and only **4 lines** reference app code (`MainActivity.<init>` plus one obfuscated `com.bharatcalendar.data.local.c` Room callback) — all artefacts of library rules, not an app profile.
  - No `androidx.baselineprofile` plugin, no `baseline-prof.txt` under `android/app/src`, no `:baselineprofile`/macrobenchmark module in `settings.gradle.kts:23-25`, no `profileinstaller` dependency declared (it arrives transitively, e.g. via activity).
  - `generateReleaseBaselineProfile` is not configured; `assets/dexopt/startup.prof` is absent from the zip.
- **Suggested fix:** add the `androidx.baselineprofile` Gradle plugin and a `:baselineprofile` macrobenchmark module; generate a profile for cold start, calendar scroll, month navigation, day open, festival search, and settings; ship it under `src/main/baseline-prof.txt` (and `src/<flavor>/` if needed); optionally add `androidx.profileinstaller` startup profile via `androidx.startup`; then verify the compiled `baseline.prof` size grows beyond library-only and that Macrobenchmark shows startup improvement on a release build.

### PERF-04 — First-launch seed import is heavy, duplicated across five callers, and has no measured budget
- **Severity:** High
- **Where:** `android/app/src/main/java/com/bharatcalendar/data/seed/CalendarSeeder.kt:40-68,70-82,84-105`; `CalendarRepository.kt:41-71`; `BharatCalendarApplication.kt:24-27`; `CalendarViewModel.kt:129-151,153-162,221-230`
- **What is wrong:** On every fresh install (and on every dataset-id change), the app (a) reads the whole 1.32 MB asset into one UTF-16 `String` via `readText()`, (b) parses 1,096 day objects × 36 fields + 93 festivals × 12 + 43 sources × 6 = **40,830 leaf fields** with kotlinx.serialization, (c) validates with an O(festivals × days) nested scan, then (d) deletes 4 tables and inserts **1,249 rows** (1,096 days + 93 festivals + 43 sources + 17 metadata) with **~40,864 bind parameters** inside one transaction. All of this is correct and on `Dispatchers.IO`, but the user stares at a static skeleton for its whole duration, the work is triggered from five places at once, and no one has measured it on a real low-end phone even though the release checklist explicitly asks for a cold-start measurement.
- **Evidence:**
  - Sizes: `assets/calendar-2027.json` 1,320,643 B (Gujarati) / 1,311,457 B (Malayalam); structure from the actual JSON: `days` 1,096, `festivals` 93/76, `sources` 43; day record has **36 fields**, all 1,096 populated for 34 of them.
  - Generated SQL (`build/generated/ksp/gujaratiRelease/.../CalendarDao_Impl.kt:40`): one `INSERT OR REPLACE INTO day (...36 columns...) VALUES (?×36)`; `insertDays` (`:228-230`) loops the list; `replaceCalendar` (`:244-251`) wraps in `performInTransactionSuspending` — i.e. one transaction is correct, but 1,096 statement steps for days alone.
  - `validate()` (`CalendarSeeder.kt:102-104`) does `seed.festivals.all { f -> seed.days.any { it.epochDay == f.epochDay } }` → worst case 93 × 1,096 ≈ **101,928** comparisons (≈half that on average).
  - Startup callers: `BharatCalendarApplication.onCreate` launches `ensureSeeded()` (`:24-27`); `datasetInfo` uses `SharingStarted.Eagerly` and calls `repository.datasetInfo()` → `seedIfNeeded()` (`CalendarViewModel.kt:221-230`); plus `monthState`, `todayState`, `festivalsState` each go through `CalendarRepository.observe*` → `seeder.seedIfNeeded()` (`:42,54,64`). That is **5 concurrent callers** on cold start, coalesced only by `Mutex` + `@Volatile cached` (`CalendarSeeder.kt:30-51`). It is correct, but 4 of the 5 are redundant wake-ups.
  - Post-import Room footprint observed in Robolectric: `calendar.db` **675,840 B** plus `calendar.db-wal` **741,632 B** (before checkpoint) — i.e. >1.4 MB of first-run writes to produce a 0.62 MB content database.
  - No timing assertion or benchmark exists (see PERF-11); `README.md:174` calls startup "instant" with no number; `release/README.md:25` "cold-start measured" is still unchecked; `docs/device-testing.md:37` only says "cold launch … OK, no crash".
  - Estimate (not measured): decoding 1.3 MB / 41 k fields + ~1,250 inserts in a WAL transaction will likely land in the low hundreds of ms on a recent phone and roughly 2–4× that on a 2018-era low-end device; that is a guess and should be replaced with a Macrobenchmark/StartupTiming number before it is quoted anywhere.
- **Suggested fix:** first measure it (Macrobenchmark `StartupTimingMetric` on a release build, cold start after `adb shell am force-stop`/install, one low-end device or emulator profile). Then, in order of expected return: (1) collapse the 5 callers to one warm-up in `Application` (or make `datasetInfo` non-eager) so only one coroutine does the work; (2) add a `StartupProfile`/baseline profile and re-measure; (3) consider shipping a prebuilt Room DB via `createFromAsset` (accepting a schema-version check against a small `room_master_table`/metadata row) or a compact binary seed so first launch does a fast copy instead of parse+insert; (4) if JSON stays, drop derivable fields (`isHoliday`, `isFestival`, `festivalCount`, `primaryFestival*` ≈ **10.2 %** of day JSON bytes), replace `validate`'s nested scan with a `HashSet<Long>`, and use `decodeFromStream`/a streaming reader if kotlinx.serialization version permits; (5) set a budget (e.g. seed+first frame ≤ 400 ms on the reference device) and assert it in CI.

### PERF-05 — Every `DayCell` creates its own `TextMeasurer` and runs synchronous text layout during composition
- **Severity:** High (main-screen jank risk; introduced by the v1.1.3 device-testing fix)
- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/components/DayCell.kt:109-117,133-139,141-158`; `MonthGrid.kt:159-200`
- **What is wrong:** `val textMeasurer = rememberTextMeasurer()` is called inside `DayCell`, so the month grid instantiates **one `TextMeasurer` per cell** (30–42 per month) instead of one per grid/screen. Each has its own default 8-entry layout cache, which a cell never fills (each cell measures at most 2 strings). On first composition of a month, every cell then calls `fitsOneLine()` up to twice (`nakshatraFits` for all days with a nakshatra, and `tertiaryFits` for every cell with a festival/holiday/special tithi/nakshatra) — i.e. roughly **60–84 full text layouts** on the main thread in one frame, on top of the actual `Text` layout that Compose will do for drawing. The `remember(text, style, width)` wrappers avoid re-measuring on plain recomposition, but do nothing about the first composition after every month change or configuration/font-scale change, and the 42 caches are pure retained memory.
- **Evidence:**
  - `DayCell.kt:109` `val textMeasurer = rememberTextMeasurer()`; `:133-139` `fitsOneLine` calls `textMeasurer.measure(...)` directly in composition; `:142-144` and `:156-158` call it inside `remember` blocks.
  - `MonthGrid.kt:159-200` composes all cells for the month eagerly (`for (row in 0 until rowCount) { Row { for (column in 0 until 7) { … DayCell(...) } } }`) — 35 cells for a 5-row month (e.g. Nov 2026), 42 for a 6-row month.
  - For November 2026 both seeds: 30 day cells, 35 slots; a 31-day month starting on Saturday would be 37 slots/31 day cells, a 30-day month starting on Saturday = 42 slots/30 day cells. Worst case 42 `TextMeasurer`s; typical 31–37.
  - This code was added in `a2b29ec` (see PERF-01): `DayCell.kt` grew 137 lines changed in the v1.1.2→v1.1.3 diff, and the old `BreakIterator` path was removed. The "fix" traded truncation for main-thread text measurement.
- **Suggested fix:** hoist a single `val textMeasurer = rememberTextMeasurer(cacheSize = 256)` (or a bigger cache sized to the month's distinct strings) into `MonthGrid` and pass it (or a `(String, TextStyle) -> Boolean` fit lambda) to `DayCell`; keep the per-cell `remember` keys so a fit is computed once per string/style/width; hoist `redTertiaryStyle`/`nakshatraStyle` out of the cell too (see PERF-20). Consider precomputing the fits in a `remember(days, festivalsByDay, cellWidthPx, fontScale)` map in `MonthGrid` so composition does no layout at all. Validate with Macrobenchmark `FrameTimingMetric` for month swipe and with `dumpsys gfxinfo` jank counts before/after.

### PERF-06 — All destination state flows are collected at the root; `WhileSubscribed` is neutralised and every tab's Room query runs all the time
- **Severity:** High
- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/IndiaCalendarApp.kt:50-58`; `CalendarViewModel.kt:113-127,137-151,164-199,201-219`; `CalendarRepository.kt:41-71`
- **What is wrong:** `IndiaCalendarApp` calls `collectAsStateWithLifecycle()` for nine flows at the top of the tree, before the `NavHost`. Because those collectors never leave composition when the visible destination changes, every `stateIn(..., SharingStarted.WhileSubscribed(5_000))` in the ViewModel stays subscribed for the whole Activity lifetime. Concretely: `festivalsState` starts `observeAllFestivals()` (full `SELECT * FROM festival` → 93 rows, filter to 2027 in memory) at cold start and keeps it active while the user only looks at the calendar; `dayDetail` combines `_detailDate` and `settings` all the time; `todayState` and `monthState` are both always active. Any change to any of these nine states invalidates the entire `IndiaCalendarApp` recompose scope (Scaffold, top/bottom bars, NavHost, all lambdas) — including every keystroke in the festival search box, which only the festivals tab needs.
- **Evidence:**
  - `IndiaCalendarApp.kt:50-58`: 9 `collectAsStateWithLifecycle()` calls, none inside a `composable {}` destination.
  - `CalendarViewModel.kt:164-199`: `festivalsState = combine(allFestivals, _festivalQuery, _festivalFilter) { … }` with `WhileSubscribed(5_000)`; `allFestivals` (`:153-162`) is `repository.observeAllFestivals()` mapped to `filter { it.date.startsWith("2027-") }`. `observeAllFestivals()` is `SELECT * FROM festival ORDER BY …` (`CalendarDao.kt:46-47`) — 93 rows in Gujarati, 76 in Malayalam, no WHERE clause.
  - The `WhileSubscribed(5_000)` on `monthState`/`todayState`/`festivalsState`/`dayDetail` would release queries 5 s after leaving a tab, but only if the collectors were scoped to the destination; at root they never stop.
  - `MonthUiState`/`TodayUiState` etc. are re-created on every emission; root recomposition is cheap for skipped children, but `onOpenToday = { navigateToPrimary(...) }` (`IndiaCalendarApp.kt:137`) captures `navigateToPrimary` (`:78-86`), which is recreated on every recomposition and not remembered, so the lambda identity changes and the destination composables cannot be skipped reliably. `viewModel::openDay` etc. are new bound references per recomposition as well.
- **Suggested fix:** move each `collectAsStateWithLifecycle` call inside its `composable(route) { … }` block (or pass `StateFlow` into the screen and collect there) so `WhileSubscribed` actually unsubscribes; alternatively keep root collection but only for what is truly global (`settings`, `globalError`) and hoist the rest. `remember(navController, currentRoute) { navigateToPrimary }` (or `rememberUpdatedState` patterns) so callbacks stay stable. For `festivalsState`, either keep the query active only on the festivals tab or filter the 2027 rows in SQL (`WHERE date LIKE '2027-%'`) instead of materialising all rows and filtering in Kotlin. If `festivalsState` is only collected on that tab, the whole-table query disappears from cold start.

### PERF-07 — Month navigation renders a stale `MonthUiState` (new month + old month's days) and composes the grid twice
- **Severity:** High (jank and visible flicker on the primary interaction)
- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:105-127` (also the same pattern at `:129-151`)
- **What is wrong:** `monthData` is a cold flow; `monthState = combine(_month, monthData) { month, data -> MonthUiState(month, data.days, …) }`. When `_month` changes, `combine` emits immediately with the **new** month and the **last emitted** `MonthData`, which still belongs to the previous month. So `MonthGrid` first receives `(newMonth, oldDays)` — every `daysByEpoch[epochDay]` lookup misses, so 35–42 empty cells are composed and measured — then a second `MonthUiState` arrives when the new Room query completes and all 42 `DayCell`s recompose with real data. `MonthEraAndStats` also briefly displays the previous month's era/statistics under the new month's header. `todayState` has the same shape when `refreshToday()` moves to a new date on resume: new date + yesterday's panchang/observances until the day query returns.
- **Evidence:**
  - `CalendarViewModel.kt:105-111` `monthData = combine(_month, _reloadTick) { month, _ -> month }.flatMapLatest { repository.observeMonth(it) }`; `:113-119` `combine(_month, monthData) { month, data -> MonthUiState(month = month, days = data.days, festivalsByDay = data.festivals.groupBy(…), loading = false) }`. Kotlin Flow's `combine` retains the latest value of each upstream; it does not clear `monthData`'s last value when `flatMapLatest` switches.
  - `CalendarScreen.kt:168-176` passes `monthState.days` straight to `MonthGrid`; `MonthGrid.kt:61` builds `daysByEpoch` from those days; `:175-186` renders a `DayCell(day = daysByEpoch[epochDay])` for every in-month day — on the stale emission every `day` is `null`, so sublabels/festival lines vanish and `remember` keys for fits change, causing re-measure when the fresh data lands.
  - With the current per-cell `TextMeasurer` (PERF-05) this is doubled work on every month arrow tap and picker selection; even without it, it is a guaranteed extra recomposition + layout frame.
  - The `loading=false` flag on the stale emission also prevents `CalendarScreen`'s skeleton branch (`showSkeleton = monthState.loading && days.isEmpty()`) from masking the transient state.
- **Suggested fix:** make the data carry its month and reject mismatches: either define `data class MonthData(val month: YearMonth, val days: …, val festivals: …)` and in the combine emit `MonthUiState(month, loading = data.month != month)` with `days = if (data.month == month) data.days else emptyList()`; or use `_month.flatMapLatest { m -> repository.observeMonth(m).map { MonthUiState(m, it.days, …) } }` with a `onStart { emit(MonthUiState(m, loading = true)) }` so the only emission for a month is its own data. Add a unit test on the ViewModel with a `TestDispatcher` that asserts no emission pairs a new `month` with non-empty `days` from another month. Do the same for `todayState`.

### PERF-08 — Two PNGs are 23.5 % of the APK and are stored uncompressed; WebP q85 would save ~455 KB (~20 %)
- **Severity:** High (largest single size win; APK is small only because it is tiny in absolute terms)
- **Where:** `android/app/src/gujarati/res/drawable/ic_launcher_artwork.png` (255,010 B), `android/app/src/gujarati/res/drawable-nodpi/brand_logo.png` (283,919 B); same files under `src/malayalam` (252,783 B + 279,765 B); `android/app/build.gradle.kts:73-94` (no WebP/ABI/resource-density config); `SettingsScreen.kt:172-179`
- **What is wrong:** Both PNGs are RGBA8888 (`ctype=6`), 432×432 (adaptive-icon foreground) and 384×384 (brand mark shown at **116 dp** in Settings). They are the two largest entries after `classes.dex`; in the APK they are stored with compression method 0 (no deflate), so each byte costs a byte in the download. Re-deflating PNGs would gain nothing (PNG is already zlib-compressed: a level-9 recompress changed nothing), but converting to WebP is dramatic. The `brand_logo` at 384 px for a 116 dp slot is also slightly oversized at xxxhdpi (4×116 = 464 px is the exact fit; 384 is ~3.3×, fine for xxhdpi 348 px but not a 4× fit).
- **Evidence (measured from the exact shipped files):**
  - Gujarati: `res/6_.png` 283,919 B + `res/xz.png` 255,010 B = **538,929 B** = **23.5 %** of the 2,295,442 B APK; both compressed as stored (method 0). Malayalam: 279,765 + 252,783 = **532,548 B** = **23.5 %** of 2,262,674 B.
  - WebP re-encode (Pillow `method=6`, same pixels/dimensions): Gujarati q85 → 39,140 + 44,542 = **83,682 B** (−455,247 B, −84.5 %); q75 → 29,890 + 33,990 = 63,880 B; lossless → 189,360 + 213,278 = 402,638 B (−136,291 B, −25.3 %). Malayalam q85 → 40,900 + 46,910 = **87,810 B** (−444,738 B); lossless → 405,648 B (−126,900 B).
  - Net APK effect at q85: Gujarati 2,295,442 − 455,247 ≈ **1,840,195 B (−19.8 %)**; Malayalam 2,262,674 − 444,738 ≈ **1,817,936 B (−19.7 %)** — subject to zip/alignment overhead of a few hundred bytes.
  - `SettingsScreen.kt:172-179`: `Image(painterResource(R.drawable.brand_logo), modifier = Modifier.size(116.dp), contentScale = ContentScale.Fit)` → decode cost only 384×384×4 = 0.56 MB, so this is a size issue, not a memory issue.
  - `android/app/build.gradle.kts` has no `androidResources { … }` and no `resConfigs`-related image config; AGP leaves these PNGs stored because it does not recompress PNGs by default.
- **Suggested fix:** convert both to WebP (lossy q~85–90 with alpha, or lossless if pixel-exact brand fidelity is required), replace the `.png` references, and eyeball the launcher mask + About mark on the emulator. For `brand_logo`, 384 px is acceptable; consider a 464 px asset only if a 4× launcher/About target is required. Add a CI size budget/step that fails if `res/*.png` > 100 KB or APK > 2.1 MB. Note: the adaptive-icon foreground should stay 432×432 px (108 dp × 4) — only the encoding should change.

### PERF-09 — Month grid is eager and each row uses `height(IntrinsicSize.Min)`, forcing an extra intrinsic measure pass over every cell's text
- **Severity:** High (affects every layout of the main screen, independent of PERF-05)
- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/components/MonthGrid.kt:74-76,159-200` (rows at `:160-164`, cells `:178-186`); `CalendarScreen.kt:96-101`
- **What is wrong:** The month table is a plain `Column` inside `verticalScroll`, with a `Row(Modifier.height(IntrinsicSize.Min))` per week. `IntrinsicSize.Min` makes Compose run an intrinsic-measure query across all seven children before the real measure; every child is a `Column` of up to four `Text`s, so each row's intrinsic pass lays out text twice per layout cycle (once for intrinsics, once for measure). With 5–6 rows that is an extra pass over essentially all 30–42 cells and ~100–150 `Text` nodes. The grid is bounded (≤42 cells), so laziness is not the main issue; the extra measurement and the border/rules implementation are.
- **Evidence:**
  - `MonthGrid.kt:159-164`: `for (row in 0 until rowCount) { Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) { … } }`.
  - `DayCell.kt:173-197` is a `Column` with 3–4 `Text` children and `heightIn(min = 86.dp)`; `MonthGrid.kt:167-172` uses `Box(Modifier.width(0.6.dp).fillMaxHeight())` vertical rules, which is the only reason `IntrinsicSize.Min` is needed.
  - `CalendarScreen.kt:96-101`: `Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()))` — the whole month, TodayStrip, header, legend and colophon are composed eagerly; fine for 42 cells but it means first composition cost is the entire page.
  - No `key(epochDay)` around `DayCell` (`MonthGrid.kt:175-186`); cells are positional. The `remember` keys inside `DayCell` include the text/style/width, so state is not stale, but `TextMeasurer`/style allocations are re-associated positionally each month.
- **Suggested fix:** drop `height(IntrinsicSize.Min)`; draw the vertical rules and the outer border inside the `Row` with `Modifier.drawBehind { … }` (or a thin `Canvas` background) computed from the row's measured height, then use plain `Row(Modifier.fillMaxWidth())` — no intrinsic query. Hoist `rowCount`, `leadingBlanks`, `daysByEpoch`, `traditionalMonthStarts` into `remember(month, days)` and wrap each cell in `key(epochDay)`. Add a Macrobenchmark `FrameTimingMetric` for month navigation + scroll and compare p50/p90 frame durations before/after.

### PERF-10 — Release is signed only with a shared demo key; no production signing path, no certificate fingerprint in the release manifest
- **Severity:** High (store-release blocker; acknowledged as demo, so not a surprise, but the release record should make it verifiable)
- **Where:** `dist/*-v1.1.3-release.apk!/META-INF/DEMO.RSA` / `DEMO.SF`; `releases/v1.1.3/release.json:7`; `release/README.md:27`; `docs/verification.md:91-92`
- **What is wrong:** Both apps are signed by the same certificate `CN=India Calendar Demo, OU=Demo, O=India Calendar, L=Kochi, ST=Kerala, C=IN` (RSA-2048, SHA-256 `d90b0eb8…f727805e`, SHA-1 `49cf935f…`). That is fine for sideloading and is honestly labelled "local demo key (not Play production)", but there is no production/upload-key configuration, no documented key custody or rotation, the certificate fingerprint is not recorded in `release.json`/`SHA256SUMS.txt` (so a user cannot verify they installed the same signer the release claims), and the `release/README.md:27` "sign with the production key" item is unchecked. Same-cert-for-both-flavours also means either app could be updated with a build of the other's applicationId by whoever holds the key; the demo key is not in the repo (good), so its location/custody is unknown to reviewers.
- **Evidence:**
  - `apksigner verify --print-certs`: v2 + v3 true (v1 false, v3.1 false, v4 false) for both; `Signer #1 certificate DN: CN=India Calendar Demo, OU=Demo, O=India Calendar, L=Kochi, ST=Kerala, C=IN`; SHA-256 `d90b0eb8c21e47553ac12af901149765826f03432e6cd7131aed2045f727805e`; identical for Malayalam.
  - `zipalign -c -P 16 -v 4`: "Verification successful" for both v1.1.3 APKs.
  - `releases/v1.1.3/release.json` has `"signing": "local demo key (not Play production)"` at line 7 but no `signerSha256`; `dist/README.md:16-18` mentions only that a demo key is used.
  - `git ls-files` shows no `.jks`/`.keystore`/`.p12` tracked; `.release/app.env` has no secrets (see Verified-OK).
- **Suggested fix:** if these builds stay sideload-only, state that explicitly and add `signerSha256` + signature scheme to `release.json`/`SHA256SUMS.txt` and a verification command to the README. For any store release, create a Play upload key in a protected CI environment/secret store, enable Play App Signing, sign inside CI from the tag, record the upload cert fingerprint and build provenance in the release manifest, and stop shipping demo-signed artifacts from the same release directory.

### PERF-11 — There is no performance measurement or regression gate anywhere (startup, jank, APK budget, import time)
- **Severity:** High
- **Where:** repo-wide: no macrobenchmark module (`settings.gradle.kts:23-25`), no `androidx.benchmark` in `gradle/libs.versions.toml`, no startup/jank test in `android/app/src/test` or `androidTest`; `release/README.md:25`; `README.md:174,221-223`; `docs/verification.md:84-92,125-139`
- **What is wrong:** Every performance statement in the docs is qualitative or structural ("startup offline and instant", "≈2.3 MB", "cold launch … OK, no crash"). The only numbers captured are APK bytes and Robolectric test durations. No cold-start time, no frame timing, no first-launch import duration, no method-count/APK-size budget, no comparison between the v1.1.2 and v1.1.3 binaries on a device. The "cold-start measured" checklist item is open, and the emulator report only confirms no crash. Without a baseline, the risks in PERF-04/05/06/07/09 cannot be prioritised or proven fixed, and future releases can regress silently.
- **Evidence:**
  - `android/app/build.gradle.kts` has only `testOptions { unitTests.isIncludeAndroidResources = true }` (`:96-98`); dependencies (`:111-148`) contain no `androidx.benchmark`, no `androidx.baselineprofile`, no `androidx.macrobenchmark`.
  - `docs/verification.md:136-139` lists "No physical-phone run … low-end cold start, real touch latency and Android 8–12 remain unverified"; `docs/device-testing.md:37` records only "Cold launch … OK, no crash"; `release/README.md:25` is unchecked.
  - `README.md:174`: "keeping startup offline and instant (≈1,200 rows)" — no source for "instant".
  - Existing test XMLs contain only Robolectric durations (see Measurements); Robolectric timings say nothing about ART startup or Compose frame times on device.
  - No APK size budget or `apkanalyzer`/`dexdump` check in `ci/github-actions/ci.yml` or `app-release.yml`.
- **Suggested fix:** add a `:baselineprofile`/macrobenchmark module and a small set of benchmarks: cold start (`StartupTimingMetric`, `CompilationMode.None` + `Partial` with profile), calendar month navigation and scroll (`FrameTimingMetric`), day-page open, festival search typing, settings open. Record p50/p90 and startup ms in `docs/verification.md` per release with the device/emulator model, API level, and build type. Add static budgets in CI: release APK bytes, `classes.dex` bytes, method-ref count, largest zip entries, `res/*.png` sizes, and assert they do not regress beyond a threshold. Make a low-end device (or at least an API-26/28 emulator with constrained CPU) part of the release gate.

---

## Medium

### PERF-12 — R8 keep rules exempt the entire data layer from shrinking/obfuscation and keep all annotations
- **Severity:** Medium
- **Where:** `android/app/proguard-rules.pro:2-4`
- **What is wrong:** `-keep class com.bharatcalendar.data.local.** { *; }`, `-keep class com.bharatcalendar.data.seed.** { *; }`, `-keepattributes *Annotation*`. These keep 41 classes in `data.local` (entities, DAO, DB, generated `_Impl`) and the serialization DTO/serializers out of R8's optimizer/obfuscator, and retain every annotation attribute in the dex. Room and kotlinx.serialization ship their own consumer rules; the last-minute "keep everything" rule prevents shrinking/optimising the very classes on the startup + every-query path and inflates `mapping.txt`/dex. The rule says "Keep Room schema history in version control", but schema history is the `android/app/schemas/*.json` files, not the runtime classes.
- **Evidence:**
  - `proguard-rules.pro:1-4` (only 4 lines; all broad).
  - `build/outputs/mapping/gujaratiRelease/seeds.txt`: **1,524** kept items, including **418** `com.bharatcalendar.data.local.*` and **212** `com.bharatcalendar.data.seed.*` = **630 (41.3 %)** of all seeds. Mapping has 154 `com.bharatcalendar` entries; `dexdump` shows `com/bharatcalendar/data` as the only non-obfuscated app package with 41 classes. (UI/model classes are obfuscated, so R8 is otherwise working.)
  - `-keepattributes *Annotation*` retains all annotation attributes in the dex (R8 full mode would strip many); no reflection on annotations is used by the app's own code.
- **Suggested fix:** delete the two `-keep class … { *; }` rules and try `-keepattributes *Annotation*` removal; rely on Room's and kotlinx.serialization's bundled consumer rules (serializers are generated and referenced statically). If a specific class needs keeping (e.g. `CalendarDatabase_Impl` for Room), keep only that name/`<init>`. Add a CI check that `seeds.txt`/`mapping.txt` do not regress to broad app keeps, and run the full Robolectric + a device smoke test after the change. Expect modest dex savings (tens of KB) and slightly better startup/query codegen — measure rather than assume.

### PERF-13 — Build is not using configuration cache/parallelism effectively; CI pays three cold Gradle JVMs and caches nothing
- **Severity:** Medium
- **Where:** `gradle.properties:1-6`; `ci/github-actions/ci.yml:38-78`; `ci/github-actions/app-release.yml:22-50`; `gradle/wrapper/gradle-wrapper.properties:1-7`
- **What is wrong:** `org.gradle.parallel=true` is set but the build includes a single project (`settings.gradle.kts:23-25`), so inter-project parallelism has nothing to do. `org.gradle.configuration-cache` is not enabled anywhere. CI invokes Gradle **three separate times with `--no-daemon`** (tests, lint, assemble) — three cold JVM startups + three full configurations with no build-services reuse. There is no `gradle/actions/setup-gradle` (or `actions/cache`) step, so the Gradle distribution, dependency cache, and Robolectric's downloaded android-all jars/native runtimes are re-fetched on every run; `sdkmanager` also installs platform/build-tools on every run. The release workflow builds only one flavour (good) but only uploads `*.apk` — no mapping, no SHA-256, no verification step. The wrapper has no `distributionSha256Sum`.
- **Evidence:**
  - `gradle.properties` = `-Xmx3072m`, `parallel=true`, `caching=true`, `useAndroidX`, `nonTransitiveRClass`, `kotlin.code.style` — no configuration-cache keys, no `org.gradle.configuration-cache.parallel`, no `org.gradle.workers.max`, no `org.gradle.daemon.idletimeout`.
  - `ci.yml:53-56` `./gradlew --no-daemon :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest`; `:58-61` `./gradlew --no-daemon :app:lintMalayalamDebug :app:lintGujaratiDebug`; `:63-68` `./gradlew --no-daemon :app:assembleMalayalamDebug :app:assembleGujaratiDebug :app:assembleMalayalamRelease :app:assembleGujaratiRelease` — 4 APKs including debug builds that are not released.
  - Workflow steps only use `actions/checkout@v4`, `actions/setup-java@v4`, `actions/setup-python@v5`, `android-actions/setup-android@v3`, `actions/upload-artifact@v4` — all floating major tags, no Gradle cache action, no wrapper validation.
  - `gradle/wrapper/gradle-wrapper.properties:3`: `distributionUrl=https\://services.gradle.org/distributions/gradle-8.13-bin.zip`, no `distributionSha256Sum`; `validateDistributionUrl=true` only validates the host.
  - `app-release.yml:46-49` uploads only `*.apk`; `ci.yml:69-78` uploads APKs, screenshots, lint txt — no mapping/size report.
- **Suggested fix:** add `org.gradle.configuration-cache=true` (and fix any problems it reports), run one `./gradlew` invocation per CI job with all needed tasks, keep `--no-daemon` only if memory-bound, add `gradle/actions/setup-gradle@v4` with `cache-read-only` for PRs, cache `~/.gradle` and `android/app/build/robolectric-home`, and stop building debug APKs in the release workflow. Add `distributionSha256Sum` for the Gradle 8.13-bin zip and pin third-party actions to commit SHAs. Consider `org.gradle.javaToolchains`/daemon JVM criteria (currently JDK 21 runs the build, Java 17 target). Add a `verifyRelease` CI job: `apksigner verify --print-certs`, `zipalign -c`, SHA-256, APK-size/dex-size budget, and compare `version-control-info` revision with the tag.

### PERF-14 — "Screenshot tests" are render smoke tests, not visual regression tests; they overwrite tracked baselines and run on API 35
- **Severity:** Medium
- **Where:** `android/app/src/test/java/com/bharatcalendar/ScreenshotTest.kt:55-58,252-268`; `android/app/build.gradle.kts:178-181`; `screenshots/` (12 tracked PNGs, 3.39 MB, not git-ignored)
- **What is wrong:** `capture()` only asserts `view.width > 300 && view.height > 600` and `file.length() > 10_000`, then **overwrites** `screenshots/<flavour>-*.png` on every run. There is no golden-image comparison, no pixel/perceptual diff, no hash check, no baseline directory separate from the output directory. Any visual regression that still produces a >10 KB PNG passes. Because the output path is the tracked `screenshots/` folder, every test run mutates tracked files (potentially dirtying the working tree on a different renderer/JDK), and there is no tolerance policy. Tests are pinned to `@Config(sdk = [35])` although `targetSdk = 36`/`compileSdk = 36`, so API-36 behaviour is never rendered in CI. Locale/timezone are not pinned; the PNG bytes depend on the host Robolectric native runtime and fonts. No test renders the full `IndiaCalendarApp` (NavHost, ViewModel, DataStore, bottom bar interactions, day sheet); only individual screens with pre-built state.
- **Evidence:**
  - `ScreenshotTest.kt:252-268`: `Bitmap.createBitmap(view.width, view.height, ARGB_8888)`, `bitmap.compress(PNG, 100, …)`, `check(file.length() > 10_000)`, writes to `File(System.getProperty("screenshot.dir") ?: "screenshots", name)`.
  - `ScreenshotTest.kt:55-57`: `@RunWith(RobolectricTestRunner::class) @GraphicsMode(NATIVE) @Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")`.
  - `android/app/build.gradle.kts:178-181`: `screenshot.dir` points at the repo `screenshots/` dir; `.gitignore` does not ignore it; 12 PNGs (3.39 MB) are tracked. `git status` was clean only because the last committed screenshots match the last run.
  - Existing run: 6 tests per flavour pass in 9.9–10.0 s; `settingsScreen` alone is 7.46–7.50 s (first test warm-up), the others 0.29–0.72 s. No golden comparison time exists because there is no comparison.
  - `CalendarDataRobolectricTest.kt:25-27` also `@Config(sdk = [35])`; no `@Config(qualifiers = …)` locale; no test exercises `IndiaCalendarApp`, `NavHost`, `MainActivity`, `SettingsRepository`/DataStore, or the `CalendarViewModel` month-switch bug in PERF-07.
  - `android/app/src/androidTest/.../CalendarDataContractTest.kt` exists (instrumented, real device) but no CI step runs `connectedAndroidTest`; it duplicates the Robolectric data test.
- **Suggested fix:** either (a) treat these as smoke tests and rename/document them honestly (not "screenshot tests" implying regression) and move outputs to `build/` so the tree is never dirtied, or (b) add a real golden pipeline: store hashed baselines under `src/test/snapshots` or use Roborazzi/Paparazzi, compare with a small per-pixel tolerance, write diffs to `build/`, pin locale/timezone/qualifiers, and run on sdk 36 (and optionally 26/30 matrix). Add at least one full-composition test (`IndiaCalendarApp` with a real `CalendarViewModel` on a `TestDispatcher`/in-memory Room + temp DataStore) covering month switch, tab switch, search typing, day open, favourite toggle. Decide whether `androidTest` stays; if yes, run it on an emulator in CI (or remove the dead gate).

### PERF-15 — Robolectric leaves ~730 MB of caches inside `android/app/build`, and the whole build dir is 1.1 GB
- **Severity:** Medium (build-host disk, CI cache size, slower clean-ups; not shipped)
- **Where:** `android/app/build.gradle.kts:173-186`; `android/app/build/robolectric-tmp`, `android/app/build/robolectric-home`
- **What is wrong:** The build redirects `user.home` and `java.io.tmpdir` into `android/app/build/robolectric-home` / `robolectric-tmp` (a sandbox workaround). Robolectric then unpacks its native runtime and android-all artifacts into temp dirs keyed by hash; old copies are never removed. Current workspace: **539.2 MB / 670 files** in `robolectric-tmp`, including **three** `robolectric-nativeruntime*` copies (200.2 MB + 200.0 MB + 39.7 MB — the 200 MB ones each hold a 27.9 MB `icudt75l.dat`, a 13.7 MB `libandroid_runtime.dll`, and large font sets), plus 17 per-test data dirs (~1.4 MB each); `robolectric-home` holds **191.3 MB**; `android/app/build` is **1,095.8 MB / 4,992 files**. None of it is needed after the tests finish, and any CI cache of the build dir would carry all of it.
- **Evidence:** measured with `Get-ChildItem -Recurse | Measure-Object Length -Sum` (2026-12-25): `robolectric-tmp` 539.2 MB, `robolectric-home` 191.3 MB, `build` 1,095.8 MB; 3 native-runtime dirs listed with the timestamps/hashes above. `build.gradle.kts:173-186` sets `user.home`/`java.io.tmpdir` and only `mkdirs()` in `doFirst`; nothing cleans old runtime dirs.
- **Suggested fix:** in `doFirst`/`doLast` of the test tasks remove `robolectric-tmp/robolectric-nativeruntime*` dirs older than the current run (or use a stable version-keyed dir), and/or add a `cleanRobolectric` task wired into `clean`. For CI, cache only `robolectric-home` (the downloaded android-all jars) keyed by Robolectric version, not `robolectric-tmp`. Prefer setting `robolectric.offline=true` + a persistent dependency dir once the jars are cached. Also consider whether both flavours need separate JVMs (they double the native-runtime unpack).

### PERF-16 — `material-icons-extended` is pulled in for 13 icons; it dominates mapping/R8 input
- **Severity:** Medium (build time, mapping size, some dex)
- **Where:** `gradle/libs.versions.toml:34`; `android/app/build.gradle.kts:124`; 13 distinct `Icons.*` references across `ui/**`
- **What is wrong:** The app uses **13 distinct Material icons** (`ArrowBack, CalendarMonth, Check, Close, ErrorOutline, KeyboardArrowLeft, KeyboardArrowRight, Search, Settings, Share, Star, StarBorder, Today`), most of which are `Icons.Outlined.*`/`Icons.AutoMirrored.*` — the reason `material-icons-extended` is on the classpath. R8 shrinks unused icons from the APK, but the artifact still goes through R8's input, generating a **257,079-line / 33.2 MB `mapping.txt`** and a 4.29 MB `usage.txt` per flavour, and lengthening every release build. The bottom bar already uses three custom vector drawables (`ic_nav_*.xml`), so there is precedent for replacing icons with vectors.
- **Evidence:**
  - `libs.versions.toml:34` `androidx-compose-material-icons-extended`; `build.gradle.kts:124` `implementation(libs.androidx.compose.material.icons.extended)`; `META-INF/androidx.compose.material_material-icons-extended.version` is in the APK.
  - Distinct icon names extracted from all `Icons.(AutoMirrored.)?(Outlined|Filled|…).Name` references: 13.
  - `android/app/build/outputs/mapping/gujaratiRelease/mapping.txt` 33,205,424 B / 257,079 lines; `usage.txt` 4,291,615 B; `seeds.txt` 1,524 lines. `mapping.txt` is generated per release build; R8 has to process the extended icon classes before pruning them.
- **Suggested fix:** replace the 13 icons with 13 small vector drawables (or keep `material-icons-core` only, which contains the filled subset), remove `material-icons-extended`, and re-measure release build time, `mapping.txt` size, and `classes.dex` bytes. Expect no functional change and a large reduction in R8 input/mapping; dex saving to be measured (probably tens of KB).

### PERF-17 — Repo is 61.8 MB tracked for a 2.3 MB app; 46.2 MB (75 %) is unused concept art
- **Severity:** Medium (clone/checkout time on every CI run, contributor disk, repo hygiene)
- **Where:** `branding/regional-logo-concepts/*.png` (22 files, 46.20 MB tracked); `branding/generated-icons` (12 files, 2.85 MB); `screenshots/` (12 files, 3.39 MB); `docs/device-screenshots` (8 files, 2.07 MB); `content/*/{calendar-2027.sqlite,days.csv,festivals.csv}` (derived duplicates of the JSON); `IndiaCalendar-2027-milestone1.zip` (5.66 MB, untracked, root)
- **What is wrong:** 227 tracked files total **61.78 MB**. The single largest directory, `branding/regional-logo-concepts` (22 PNGs, **46.20 MB**), is not referenced by the app build or by any script; `rg 'regional-logo-concepts'` across docs/scripts/config finds it only in `docs/branding-notes.md:6` (as a reference). It is pure design exploration for other regions (Marathi, Tibetan Ladakhi, Manipuri, Maithili, Sindhi, Santali, Tulu, Kashmiri, Odia, …) committed into the app repo and therefore into every clone and CI checkout. `content/*` also tracks `.sqlite` (622,592 / 610,304 B) and `days.csv` (528,766 / 523,881 B) plus `festivals.csv` that are generated from / redundant with the 1.32 MB JSON (`content/validation-report.json` 777 B). A 5.66 MB root `IndiaCalendar-2027-milestone1.zip` is sitting in the tree (ignored by `*.zip`, so untracked but easy to commit accidentally).
- **Evidence:** `git ls-files` size aggregation: `branding/regional-logo-concepts` 22 files / 46.20 MB; `screenshots` 12 / 3.39 MB; `branding/generated-icons` 12 / 2.85 MB; `content/gujarati` 5 / 2.38 MB; `content/malayalam` 5 / 2.35 MB; `docs/device-screenshots` 8 / 2.07 MB; total **227 files / 61.78 MB**. `git count-objects -vH`: 623 loose objects, 59.34 MiB, 0 packs (local checkout; no LFS). `git log --oneline | wc -l` = 23 commits. Root zip: 5,657,682 B.
- **Suggested fix:** move regional concept art to a design repo / object storage (or Git LFS) and remove it from app history with `git filter-repo` if the repo must stay small; at minimum drop it from the release branches' working tree. Stop tracking derived CSV/SQLite artifacts under `content/*` (regenerate in CI; keep only the canonical JSON + manifests + validation report), or move them to a separate QA artifact bundle. Keep tracked screenshots only if the golden-test approach (PERF-14) is adopted; otherwise upload as CI artifacts. Add root `*.zip` cleanup and a repo-size check (`git count-objects` or tracked-byte budget) to CI. This directly cuts clone/checkout time and CI minutes for every future release.

### PERF-18 — Release metadata contradicts itself and the release record is git-ignored
- **Severity:** Medium
- **Where:** `releases/v1.1.3/release.json:6`; `.gitignore:45` (`releases/`); `dist/README.md:3`; `README.md:55-59,154`; `docs/branching.md:62-72`; `.release/app.env`; `release/README.md:21-28`
- **What is wrong:** Several pieces of release documentation disagree with the artifacts, and the machine-readable release record is excluded from version control:
  1. `release.json:6` says `"gitTag": "v1.1.3"`; no such tag exists (tags are `gujarati-v1.1.3`, `malayalam-v1.1.3`, plus older ones). One shared `release.json` cannot name both anyway.
  2. `releases/` is in `.gitignore:45`, so `releases/README.md`, `releases/v1.1.3/release.json`, both `RELEASE_NOTES-*.md`, the v1.1.3 `SHA256SUMS.txt` and all device screenshots are **untracked** (`git ls-files releases` → empty; `git check-ignore -v releases/v1.1.3/release.json` → `.gitignore:45`). The only checksum record in git is `dist/SHA256SUMS.txt` (2 lines) + `dist/README.md`. If the local `releases/` folder is lost, the release manifest and notes are gone with it.
  3. `dist/README.md:3` says APKs are not committed here and are published as GitHub Release assets; `README.md:55-59` instead says "Signed demo builds are in `dist/`" and tells users to `adb install -r dist\…apk` — true only on this machine. `README.md:154` describes `dist/` as "checksums + release notes", but `dist/` contains no release notes.
  4. `docs/branching.md:62-72` is stale: it tags `malayalam-v1.0.0`, runs `gh release create "malayalam-v1.0.0" "dist/MalayalamCalendar-2027-release.apk"` (no version in the filename; actual is `releases/v1.1.3/MalayalamCalendar-2027-v1.1.3-release.apk`) and passes `--notes-file release/README.md` (the branch README, not the release notes).
  5. `.release/app.env` is tracked and has `DATASET_ID=gujarati-2027.1` while `build.gradle.kts:59`, the JSON, `release.json` and docs all say `gujarati-2027.2`; `APK_ASSET=GujaratiCalendar-2027-release.apk` while the actual asset is `GujaratiCalendar-2027-v1.1.3-release.apk`. The release workflow reads only `FLAVOR`, so both stale values are silently ignored today and will mislead the next automation that reads them.
  6. `release/README.md:21-28`: all eight checklist boxes are unchecked, including "cold-start measured" (:25), "activate app-release.yml" (:26) and "sign with the production key" (:27), for a release that is already tagged and published locally.
  7. `dist/` also still holds the v1.1.2 APKs next to v1.1.3 (harmless, but the SHA256SUMS.txt names only v1.1.3).
- **Evidence:** `git tag -l` output (`gujarati-v1.0.0 … gujarati-v1.1.3`, `malayalam-v1.0.0 … malayalam-v1.1.3`, no `v1.1.3`); `git ls-files releases` empty; `git check-ignore -v releases/v1.1.3/release.json` → `.gitignore:45:releases/`; `Get-Content .release/app.env` (FLAVOR=gujarati, APPLICATION_ID=com.bharatcalendar.gujarati, DATASET_ID=gujarati-2027.1, APK_ASSET=GujaratiCalendar-2027-release.apk); `releases/v1.1.3/` contains 2 APKs + 2 notes + release.json + SHA256SUMS + 10 screenshots; `dist/` contains 4 APKs + README + SHA256SUMS only.
- **Suggested fix:** make the release record immutable and reviewable: either commit the small text artifacts (`release.json`, notes, `SHA256SUMS.txt`) — including per-app `gitTag` fields that match reality — or publish them as GitHub Release assets and reference them from `dist/README.md`; stop calling `releases/` git-ignored if `releases/README.md` is meant to be part of the repo (or move its content to `docs/releases.md`). Fix `.release/app.env` to `.2` and the versioned asset name (or derive them from `versionName`). Update README/dist/branching to one story ("APKs live only in GitHub Releases; local `dist/` is a staging area"), fix `dist/` description, and tick/attach evidence for each checklist item when a release is cut. Consider a `scripts/release.ps1`/`release.py` that builds, verifies, signs, checksums, writes `release.json` with the real tag/signer fingerprint, and updates `dist/SHA256SUMS.txt` and GitHub Release in one reproducible step.

### PERF-19 — Verification record overstates lint and test coverage
- **Severity:** Medium (documentation accuracy; misleads release decisions)
- **Where:** `docs/verification.md:84-85,87-92`; `README.md:216-223`; `releases/v1.1.3/release.json:47-53`
- **What is wrong:** `docs/verification.md:84-85` says "Lint: **0 errors** in both flavours. Remaining warnings are dependency-version advisories and unused-API attributes." In fact each flavour's lint XML has **29 warnings**: 20 are version advisories (`GradleDependency` 11, `NewerVersionAvailable` 7, `AndroidGradlePluginVersion` 2) and **9 are code/resource issues** (`ConfigurationScreenWidthHeight` 2, `UnusedResources` 2, `MonochromeLauncherIcon` 2, `ModifierParameter` 1, `ObsoleteSdkInt` 1, `IconLocation` 1) — e.g. the `screenWidthDp` text-fit warning is directly relevant to this audit (PERF-21). `README.md:222` says "Lint | 0 errors after resource/API fixes", implying the warnings were addressed; they were not. `README.md:219` calls the screenshot harness "Screenshot harness | 6 per flavour, 12 PNGs with full app chrome" without noting there is no golden comparison (PERF-14). The 150/150 pytest count and 11/11 Robolectric tests per flavour are accurate (I verified the counts).
- **Evidence:** lint XML parsed: 29 issues for Gujarati (same breakdown for Malayalam), 0 errors; messages include "A newer version of androidx.room:room-runtime than 2.8.3 is available: 2.8.5", "Using Configuration.screenWidthDp instead of LocalWindowInfo.current.containerSize" (`DayCell.kt:113`), "The resource `R.color.ink` appears to be unused", "The application adaptive icon is missing a monochrome tag", etc. `python -m pytest tests/pipeline --collect-only -q` → "150 tests collected in 0.29s". Test XMLs: 5 + 6 tests per flavour, 0 failures/0 errors/0 skipped.
- **Suggested fix:** correct the wording in `docs/verification.md` and README to the real breakdown (`0 errors, 29 warnings: 20 version advisories + 9 code/resource warnings`), list the 9 actionable ones and their disposition, and regenerate the table from the lint XML and test XML in a small script so it cannot drift. Add a "Known warnings" section with owners. Once PERF-21/other warnings are fixed, the counts can be updated honestly.

### PERF-20 — Per-recomposition allocations in `DayCell`/`MonthGrid`/`MonthEraAndStats`: uncached styles, semantics strings and derived collections
- **Severity:** Medium (allocation/GC pressure on the most-recomposed screen; secondary to PERF-05/09)
- **Where:** `DayCell.kt:121-132,171,201-210,220-226,236-238`; `AppStrings.kt:251-278`; `MonthGrid.kt:61-72,175-186`; `CalendarScreen.kt:219-263`
- **What is wrong:** Every `DayCell` composition allocates four `TextStyle`s via `.copy()` (red tertiary, nakshatra, numeral, sublabel, tertiary), a full accessibility `description` string (`dayCellDescription` → `gregorianDateCopy`, `weekdayCopy`, `Copy` objects, `text()` mapping, `joinToString`), and several `Copy` wrappers — all recomputed even when nothing the cell displays changed. `MonthGrid` recomputes `days.associateBy`, `filterIndexed` (month starts), and `month.atDay(...).toEpochDay()` for 30–42 cells on every recomposition. `MonthEraAndStats` runs four `days.map{…}.distinct()` passes, `values.sumOf`, `days.count`, `toSortedMap().values.flatten()`, `joinToString`, `LocalDate.ofEpochDay` for highlights on every recomposition of `CalendarScreen` (including selection changes). Under strong skipping many cells are skipped, but any change to `monthState`, `today`, `selectedDate`, font scale or theme recomposes the whole `MonthGrid`/`MonthEraAndStats` scope and re-runs these allocations.
- **Evidence:** lines above; `DayCell.kt:171` `val description = strings.dayCellDescription(date, day, festivals, isToday)` is not inside `remember`; `DayCell.kt:121-132` style copies; `MonthGrid.kt:61` `days.associateBy`; `MonthGrid.kt:69-72` `days.filterIndexed`; `CalendarScreen.kt:228-231` four `map { }.distinct()`; `:254-263` counts and highlights. `MonthGrid.kt:176-177` calls `month.atDay(dayNumber)` and `date.toEpochDay()` per cell per recomposition.
- **Suggested fix:** hoist the four style constants to file-level `val`s (or `remember` in `MonthGrid` keyed on typography/density/fontScale); `remember(date, day, festivals, isToday, strings)` for `description`; `remember(month, days) { days.associateBy { it.epochDay } to traditionalMonthStarts }`; compute `MonthEraAndStats` inputs once in `remember(monthState, strings)` (or move to a small pure function and `remember` its result). Replace per-cell `LocalDate` creation with an epoch-day range/iteration if measurable. These are cheap, low-risk wins; verify with composition counts (`remember` counters in debug) or a Macrobenchmark before/after.

---

## Low

### PERF-21 — Text-fit width is derived from `Configuration.screenWidthDp`, not the measured cell width
- **Severity:** Low (correctness/robustness; flagged by lint `ConfigurationScreenWidthHeight`)
- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/components/DayCell.kt:110-117,133-139`
- **What is wrong:** Each cell computes `cellInnerWidthPx` from `configuration.screenWidthDp` and hard-coded padding (`16 + 1.6 + 3.6 + 4` dp) instead of the actual width constraint it receives. In split-screen/freeform/desktop windowing, or if `MonthGrid` padding/border/rules ever change, the fit decision can be wrong (a name shown that overflows, or one hidden that fits). Reading `LocalConfiguration.current` in every one of 35–42 cells also subscribes every cell to all configuration changes. Lint already reports it (`ConfigurationScreenWidthHeight`, `DayCell.kt:113`).
- **Evidence:** `DayCell.kt:110` `val configuration = LocalConfiguration.current`; `:113-117` `remember(configuration.screenWidthDp, density) { (((configuration.screenWidthDp - 16f - 1.6f - 3.6f) / 7f) - 4f).dp.toPx() }`; `MonthGrid.kt:74-78` `Modifier.padding(horizontal = 8.dp)` + `.border(0.8.dp)`; lint message quoted above.
- **Suggested fix:** compute the cell width once in `MonthGrid` from the actual `BoxWithConstraints`/`onSizeChanged` width (or pass a `Dp` derived from `maxWidth`) and pass it down; don't read `LocalConfiguration` in each cell. This also removes 35–42 configuration observers. Align with `LocalWindowInfo.current.containerSize` as lint suggests if using window metrics.

### PERF-22 — Release APK carries debug/build residue and 61 KB of duplicated nested licence files in `META-INF`
- **Severity:** Low (about 31.6 KB compressed = 1.4 % of APK; mostly hygiene and provenance clarity)
- **Where:** `dist/...apk!/DebugProbesKt.bin` (1,733 B), `kotlin-tooling-metadata.json` (625 B), `META-INF/androidx/*/LICENSE.txt` (6 × 10,175 B = 61,050 B), 60+ `META-INF/*.version` files, `META-INF/version-control-info.textproto` (120 B), `META-INF/com/android/build/gradle/app-metadata.properties` (57 B), `kotlin/*.kotlin_builtins` (~51 KB uncompressed, ~12 KB compressed); `android/app/build.gradle.kts:88-94`
- **What is wrong:** The R8 release still ships the Kotlin coroutines debug-probe resource `DebugProbesKt.bin`, Kotlin tooling metadata, AGP's VCS metadata, 60+ AndroidX `.version` marker files and six full copies of the 10,175-byte Apache LICENSE (one per nested `META-INF/androidx/...` directory) because the packaging excludes only cover the root `/META-INF/LICENSE*` pattern. `META-INF` totals **88,307 B uncompressed / 31,622 B compressed**. `DebugProbesKt.bin` is benign (coroutines checks for it) but is a debug artifact with no place in release; `kotlin-tooling-metadata.json` leaks build-plugin versions. This is not a secret leak — `mapping.txt`, sources and `.kotlin_module` are correctly absent — but 15–20 KB of compressible residue is trivially removable.
- **Evidence:** zip entry listing for Gujarati v1.1.3: `DebugProbesKt.bin` 1,733 B; `kotlin-tooling-metadata.json` 625 B; `kotlin/*.kotlin_builtins` 8 entries (29,399 + 8,308 + 4,827 + 2,674 + 4,184 + 1,006 + 590 + 137 = 51,125 B); `META-INF/androidx/.../LICENSE.txt` 6 entries × 10,175 B; META-INF 73 entries, 88,307 B / 31,622 B; `.version` files each 5–67 B.
- **Suggested fix:** add packaging excludes: `/DebugProbesKt.bin`, `kotlin-tooling-metadata.json`, `/META-INF/androidx/**/LICENSE.txt` (consolidate into one `assets/licenses/THIRD_PARTY_NOTICES.txt` first — keep Apache/OFL attribution legally intact), `/META-INF/*.version` (optional), `META-INF/com/android/build/gradle/app-metadata.properties` (optional; keep VCS info only if it is made accurate). Do not blanket-exclude all `META-INF/*` — signing files and service descriptors are needed.

### PERF-23 — Cloud backup includes the derived 676 KB Room database
- **Severity:** Low (backup size/time; restore seeds a stale DB)
- **Where:** `android/app/src/main/res/xml/backup_rules.xml:3-4`; `android/app/src/main/res/xml/data_extraction_rules.xml:4-12`; `AndroidManifest.xml:7-9`
- **What is wrong:** Only the DataStore preferences and favourites are user-owned (`SettingsRepository.kt:24`); `calendar.db` is derived, re-imported from the APK whenever the dataset ID changes. Yet both legacy full-backup and cloud/device-transfer rules include `database/calendar.db` and `file/datastore/`. That uploads a **675,840 B** DB (plus its -wal/-shm state) per user and restores derived content that may be stale or incompatible with a future DB version (`fallbackToDestructiveMigration` would wipe it anyway). It also means a backup/restore can skip the seed import (dayCount>0 + datasetId matches) even though the DB came from another app version.
- **Evidence:** `backup_rules.xml` lines 3-4 (`<include domain="database" path="calendar.db" />`, `<include domain="file" path="datastore/" />`); `data_extraction_rules.xml` repeats the same under `<cloud-backup>` and `<device-transfer>`; `CalendarDatabase.kt:27` `fallbackToDestructiveMigration(dropAllTables = true)`; seeded DB size measured 675,840 B in Robolectric data dir.
- **Suggested fix:** exclude `database/calendar.db` from both backup rules and keep only `file/datastore/` (favourites + settings). On restore the app re-imports from the APK JSON automatically. Add a backup-rules test/fixture if desired.

### PERF-24 — Seeder micro-inefficiencies: O(festivals × days) validation and five cold-start callers
- **Severity:** Low
- **Where:** `CalendarSeeder.kt:102-104`; `BharatCalendarApplication.kt:24-27`; `CalendarViewModel.kt:129-151,153-162,221-230`; `CalendarRepository.kt:41-71`
- **What is wrong:** Besides PERF-04's main cost: `validate` checks festival day membership with `seed.festivals.all { f -> seed.days.any { it.epochDay == f.epochDay } }` — a linear scan per festival (93 × 1,096 worst case ≈ 102k comparisons, all on IO). And cold start launches `seedIfNeeded()` from five places (Application warm-up, eager `datasetInfo`, `monthState`, `todayState`, `festivalsState`), four of which only block on the mutex and then read the cache. Correct but wasteful; on a slow device those four coroutines hold Main-dispatcher continuations until the seed finishes. `datasetInfo`'s `SharingStarted.Eagerly` is the only reason it starts before the UI needs it — the Application warm-up already covers that.
- **Evidence:** `CalendarSeeder.kt:102-104`; caller lines listed; `CalendarViewModel.kt:226-230` `started = SharingStarted.Eagerly`; `BharatCalendarApplication.kt:24-27`.
- **Suggested fix:** replace the nested scan with `val epochDays = seed.days.mapTo(HashSet()) { it.epochDay }; check(seed.festivals.all { it.epochDay in epochDays })` and add a contiguous-range assertion. Drop the Application warm-up **or** make `datasetInfo` lazy/`WhileSubscribed` (keep one warm-up path only), and let `monthState`'s first subscription be the single seeder trigger; the other screens will wait on the same mutex or observe the already-seeded DB. (If you keep the Application warm-up for splash overlap, remove it from `datasetInfo`'s eager start and rely on `cached`.)

### PERF-25 — Dead code in the hot path/repository adds noise and dex surface
- **Severity:** Low
- **Where:** `MonthGrid.kt:228-238` (`takeGraphemes` + `BreakIterator`); `CalendarDao.kt:46-60,62-63,71-72`; `CalendarRepository.kt:68-71`; `CalendarViewModel.kt:153-184`
- **What is wrong:** `MonthGrid.takeGraphemes` (private, uses `BreakIterator.getCharacterInstance(Locale.ROOT)`) is never called — leftover from the pre-v1.1.3 truncation approach. `CalendarDao.searchFestivals(query)` and `CalendarRepository.searchFestivals(query)` implement a SQL `LIKE` search that the ViewModel never calls; festival search is done in memory over 2027 rows (`CalendarViewModel.kt:169-184`). `getFestival(id)` and `festivalCount()` in the DAO are never called either. None is a runtime cost today (unused code is dead after R8 for UI; DAO methods may survive because `CalendarDao_Impl` is kept), but they add maintenance confusion and dex bytes, and the unused `BreakIterator` helper keeps an ICU-ish API reference in the source for no reason.
- **Evidence:** `Select-String 'takeGraphemes\('` finds only the definition (`MonthGrid.kt:228`); `searchFestivals` appears only in `CalendarDao.kt:60`, `CalendarRepository.kt:68-71` (not called); `getFestival(`/`festivalCount()` only at their declarations (`CalendarDao.kt:63,72`); `CalendarViewModel.kt:169-184` does `festivals.asSequence().filter { normalized.isEmpty() || nameNative.contains(...) || nameEnglish.contains(...) }`.
- **Suggested fix:** delete `takeGraphemes` (it is dead since `a2b29ec`), and either use the SQL search (only if the table grows; it would need an index/FTS for native scripts) or delete the unused DAO/repository search + `getFestival`/`festivalCount`. Re-run `lint` so `UnusedResources`-style checks stay clean.

### PERF-26 — Dependency versions are 20 minor/major releases behind (lint advisories)
- **Severity:** Low (no security advisory is asserted; upgrade planning item)
- **Where:** `gradle/libs.versions.toml:2-19`; lint `GradleDependency`/`NewerVersionAvailable`/`AndroidGradlePluginVersion`
- **What is wrong:** Lint's version checks (run at v1.1.3 time) report newer versions for essentially every line of the catalog. These are *available*, not required, and some are major upgrades that need compatibility work; pinning is a deliberate choice, but there is no documented upgrade policy or review date, so the project will drift and accumulate a large risky upgrade later.
- **Evidence (current → newer, from `lint-results-gujaratiDebug.xml`):** AGP 8.13.2 → 9.5.3; Gradle 8.13 → 8.14.9; Kotlin (android/compose/serialization) 2.2.21 → 2.5.0 (KSP 2.2.21-2.0.5 would need a matching release); core-ktx 1.17.0 → 1.20.0; activity-compose 1.11.0 → 1.13.1; lifecycle 2.9.4 → 2.11.1 (3 modules); navigation-compose 2.9.5 → 2.10.2; Compose BOM 2025.10.01 → 2026.12.00; Room 2.8.3 → 2.8.5 (3 modules); datastore 1.1.7 → 1.3.0; kotlinx-serialization-json 1.9.0 → 1.13.0; kotlinx-coroutines (android/test) 1.10.2 → 1.11.0; Robolectric 4.17 → 4.18.1.
- **Suggested fix:** record an upgrade cadence in `CONTRIBUTING.md` (e.g. monthly patch/minor, major only in a dedicated window). Do the low-risk patch/minor set first (Room 2.8.5, Compose BOM, lifecycle, activity, navigation, datastore, serialization/coroutines, Robolectric) in one PR with tests + lint; treat AGP 9/Gradle 9/Kotlin 2.5 as a separate migration with a compatibility matrix. Re-check `libs.versions.toml` after the upgrade and drop lint suppressions.

### PERF-27 — Supply-chain pinning gaps: wrapper without SHA-256, no dependency verification, ephemeris not hash-verified, actions on mutable tags
- **Severity:** Low (CI/build supply chain; no evidence of compromise)
- **Where:** `gradle/wrapper/gradle-wrapper.properties:3`; `ci/github-actions/ci.yml:13-20,42-49,70`; `calendar-pipeline/tools/fetch_ephemeris.py:44-49`; no `gradle/verification-metadata.xml`
- **What is wrong:** (a) The Gradle wrapper downloads `gradle-8.13-bin.zip` without a `distributionSha256Sum`; `validateDistributionUrl=true` only restricts the URL host. (b) There is no dependency verification metadata (`gradle/verification-metadata.xml`) or dependency lockfile for the Android build or Python requirements (`requirements.txt` pins versions but not hashes). (c) `fetch_ephemeris.py` downloads the 16.8 MB DE421 file from JPL or a PyPI wheel and verifies only `EXPECTED_SIZE = 16_788_480` and that jplephem can open it; no SHA-256. CI re-downloads it on every run (ci.yml:19-20) with no cache. (d) All GitHub Actions are pinned to mutable major tags (`actions/checkout@v4`, `actions/setup-java@v4`, `actions/setup-python@v5`, `android-actions/setup-android@v3`, `actions/upload-artifact@v4`), not commit SHAs.
- **Evidence:** wrapper properties (no `distributionSha256Sum` key); `ci.yml:13-20,42-49,70`; `fetch_ephemeris.py` docstring/`EXPECTED_SIZE`/`_download` (no hashing); `calendar-pipeline/requirements.txt` pinned versions only; `gradle/` contains only `libs.versions.toml` + `wrapper/`.
- **Suggested fix:** add the official `distributionSha256Sum` for Gradle 8.13-bin; add `gradle/verification-metadata.xml` (or Gradle dependency locking) and `pip install --require-hashes` with a hashed requirements lock; compute and verify a SHA-256 for `de421.bsp` (record it in `docs/sources.md`), cache `.toolchain/skyfield/de421.bsp` in CI keyed by that hash; pin third-party actions to full commit SHAs (Dependabot/Renovate can keep them current) and enable `gradle/actions/wrapper-validation`.

### PERF-28 — Local/hygiene leftovers: 5.7 MB milestone zip, 10.8 GB of untracked toolchains, stale ignore exception
- **Severity:** Low
- **Where:** repo root `IndiaCalendar-2027-milestone1.zip` (5,657,682 B); untracked local dirs `.android-sdk` 3,588 MB, `.android-home` 2,894 MB, `.android-avd` 2,657 MB, `.gradle-home` 2,512 MB, `.toolchain` 1,375 MB, `.gradle-tmp` 88 MB, `.pylibs` 53 MB, `.tmp` 12 MB, `.gradle` 12 MB; `.gitignore:22-23,45`
- **What is wrong:** The root milestone zip is an untracked 5.66 MB build input/artifact sitting beside source (ignored by `*.zip`, so a `git add -f` or an archive of the working tree would include it). The local SDK/AVD/Gradle/toolchain directories total ~10.8 GB, all git-ignored (correct) but not isolated from the workspace, so "size of D:\Calendar" and backups/zips are dominated by them; `scripts/gradle.ps1` intentionally points at them. `.gitignore` has `!debug.keystore` although no debug keystore is tracked (dead exception), and `.release/` is not ignored (fine today because `app.env` has no secrets, but a future `.env` with signing passwords would be one `git add .` away from being committed).
- **Evidence:** root listing (5,657,682 B zip, untracked); directory sizes from recursive `Measure-Object`; `git ls-files | Select-String 'keystore|jks|\.env'` → only `.release/app.env`; `.gitignore:22-23` `*.keystore` / `!debug.keystore`.
- **Suggested fix:** move the milestone zip out of the repo (or delete after verifying it is reproducible), add a `*.zip` note in README for the release process; consider keeping the toolchain outside the project (e.g. `%LOCALAPPDATA%`) or document that it is excluded from archives; remove the dead `!debug.keystore` exception; add `.release/*` ignore + `!.release/app.env` + `*.env` so only the tracked non-secret manifest is allowed.

### PERF-29 — No crash/ANR observability and no R8 mapping archived with the release
- **Severity:** Low (operational readiness; no evidence of crashes)
- **Where:** `android/app/build/outputs/mapping/{gujaratiRelease,malayalamRelease}/mapping.txt` (33.2 MB each, build dir only); `releases/` has no mapping; no `com.google.firebase.crashlytics`/Sentry/Play Vitals integration; `release.json` has no mapping hash
- **What is wrong:** R8 obfuscates all UI classes (only `data.*` is kept; PERF-12). `mapping.txt` exists only under `android/app/build/outputs/mapping/…` — a git-ignored build directory that `gradlew clean` or `git clean -fdx` deletes. The release manifest references no mapping checksum or artifact. If a v1.1.3 user reports a crash/ANR, the mangled stack trace cannot be deobfuscated once this build directory is gone; there is also no in-app crash reporting or Play Vitals/ANR telemetry to learn that a low-end device is slow or crashing. This is an operational gap rather than an app defect; the emulator crash log was empty (`logcat -s AndroidRuntime:E`), which is good but not a substitute.
- **Evidence:** mapping files exist only in `build/outputs/mapping` (33,205,424 / 33,205,557 B); `releases/v1.1.3/` contains no mapping/seeds; `releases/v1.1.3/release.json` has no mapping field; `AndroidManifest.xml` has no telemetry SDK/permissions (offline by design).
- **Suggested fix:** archive `mapping.txt`, `seeds.txt`, `usage.txt`, `configuration.txt` (or a zipped bundle) with every release in a restricted location, record their SHA-256 in `release.json`, and keep them for the life of the release. Add opt-in crash/ANR reporting or at least document the Play Console Vitals workflow (if distributed via Play) with a deobfuscation upload; if the app stays fully offline, document how user-reported traces will be symbolicated from the archived mapping.

---

## Measurements

All numbers below are from this workspace on 2026-12-25 unless noted.

### 1. APK composition (release, signed)

| Entry group | Gujarati v1.1.3 uncompressed | compressed | % of 2,295,442 B file | Malayalam v1.1.3 compressed | % of 2,262,674 B |
|---|---:|---:|---:|---:|---:|
| `classes.dex` (1 file) | 2,647,560 | 1,278,757 | 55.7 % | 1,279,244 | 56.5 % |
| `res/` (14 files) | 839,053 | 676,754 | 29.5 % | 644,934 | 28.5 % |
| — of which the 2 PNGs | 538,929 | 538,929 (stored) | 23.5 % | 532,548 | 23.5 % |
| — of which 2 TTF fonts | 292,184 | 134,421 | 5.9 % | 108,982 | 4.8 % |
| `assets/` (5 files) | 1,334,471 | 123,587 | 5.4 % | 123,153 | 5.4 % |
| — `calendar-2027.json` | 1,320,643 | 114,647 | 5.0 % | 114,214 | 5.0 % |
| `META-INF/` (73 files) | 88,307 | 31,622 | 1.4 % | 31,619 | 1.4 % |
| `lib/` (8 .so, 4 ABIs) | 60,292 | 60,292 (stored) | 2.6 % | 60,292 | 2.7 % |
| `other` (kotlin builtins, DebugProbes, metadata) | 53,483 | 13,116 | 0.6 % | 13,116 | 0.6 % |
| Manifest + `resources.arsc` | 21,144 | 17,016 | 0.7 % | 17,005 | 0.8 % |
| **Zip entries total** | **5,044,310** | **2,201,144** | | **2,169,363** | |
| **APK file (incl. signing block + alignment + EOCD)** | | **2,295,442** | | **2,262,674** | |

- 113 zip entries. Signing/zip overhead = 94,298 B (4.1 %) / 93,311 B (4.1 %).
- Largest entries (Gujarati): `classes.dex` 2,647,560 (1,278,757 c); `assets/calendar-2027.json` 1,320,643 (114,647 c); `res/6_.png` 283,919 (stored); `res/xz.png` 255,010 (stored); `res/g0.ttf` 147,448 (68,567 c); `res/Wi.ttf` 144,736 (65,854 c); `kotlin/kotlin.kotlin_builtins` 29,399 (5,342 c); `resources.arsc` 15,276 (stored); `META-INF/DEMO.SF` 12,682 (5,088 c); `META-INF/MANIFEST.MF` 12,555 (3,317 c); then 8 small `.so` (4.4–10.8 KB each: `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` per ABI).
- `lib/` per ABI: arm64-v8a 17,208 B, armeabi-v7a 11,668 B, x86 14,432 B, x86_64 16,984 B → only two tiny AndroidX/DataStore native libs; all four ABIs ship.
- Debug APKs (not released): `app-gujarati-debug.apk` 19.41 MB, `app-malayalam-debug.apk` 19.38 MB.
- v1.1.2 → v1.1.3: file size **identical** (2,295,442 / 2,262,674 B); dex +3,088 / +3,092 B; `baseline.prof` 3,671 → 4,487 / 4,486 B; compressed entry total +2,766 / +2,618 B (absorbed by alignment padding).
- Zip entry timestamps are all **1981-01-01 01:01:02** (AGP fixed timestamps; good for reproducibility, but no rebuild comparison exists).

### 2. Dex, baseline profile, signing

| Metric | Gujarati v1.1.3 | Malayalam v1.1.3 |
|---|---:|---:|
| dex version / files | dex 038, 1 file | dex 038, 1 file |
| `method_ids_size` (method refs) | 17,231 | — |
| `class_defs_size` (classes defined) | 3,186 | — |
| `string_ids_size` / `type_ids_size` / `field_ids_size` | 12,504 / 3,975 / 10,383 | — |
| `assets/dexopt/baseline.prof` / `.profm` | 4,487 B / 572 B | 4,486 B / 572 B |
| merged profile lines / app-package lines | 3,313 / **0** | (same inputs) |
| combined (post-R8) profile lines / app lines | 8,980 / 4 (library-derived) | — |
| signature schemes | v2 ✔, v3 ✔, v1 ✘, v3.1 ✘, v4 ✘ | v2 ✔, v3 ✔ |
| signer cert | `CN=India Calendar Demo, OU=Demo, O=India Calendar, L=Kochi, ST=Kerala, C=IN`, RSA-2048; SHA-256 `d90b0eb8…f727805e` | same cert |
| zipalign `-c -P 16 -v 4` | Verification successful | successful |
| INTERNET permission | none (only auto `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) | none |
| `META-INF/DEMO.RSA` / `DEMO.SF` | present | present |

- App classes in dex by package (dexdump, top): only `com/bharatcalendar/data` (41 classes, kept by PERF-12) is unobfuscated in app code; UI/model classes are obfuscated. `androidx/datastore/preferences` has 72 classes, `androidx/compose/foundation` 47, etc.
- No `mapping.txt`, `*.kotlin_module`, source files, or `.class` files inside the APK; `mapping.txt` is 33.2 MB in `build/outputs/mapping` only.

### 3. Dataset / Room (from `content/*/calendar-2027.json`)

| Metric | Gujarati | Malayalam |
|---|---:|---:|
| JSON file | 1,320,643 B | 1,311,457 B |
| compressed in APK | 114,647 B (8.7 % of raw) | 114,214 B (8.7 %) |
| days / festivals / sources | 1,096 / 93 / 43 | 1,096 / 76 / 43 |
| fields per day / festival / source | 36 / 12 / 6 | 36 / 12 / 6 |
| day leaf fields (× count) | 39,456 | 39,456 |
| festivals per year (2026/2027/2028) | 31 / 31 / 31 | 25 / 26 / 25 |
| days with `festivalCount>0` | 91 | 71 |
| derivable day fields (`isHoliday,isFestival,festivalCount,primaryFestival*`) | 10.2 % of day JSON bytes | 10.2 % |
| day strings: `traditionalDateNative` distinct / present | 1,064 / 1,096 | 1,096 / 1,096 |
| rows inserted on seed | 1,096 + 93 + 43 + 17 = 1,249 | 1,096 + 76 + 43 + 17 = 1,232 |
| SQL statements inside `replaceCalendar` txn | 4 DELETE + 4 list-INSERTs (1,249 row steps) | same shape |
| bind parameters | 39,456 + 1,116 + 258 + 34 = 40,864 | 39,456 + 912 + 258 + 34 = 40,660 |
| seeded DB observed (Robolectric data dir) | 675,840 B + 741,632 B WAL | — |
| JSON formatting | minified (0 newlines) | minified |

### 4. Lint (`android/app/build/reports/lint-results-{gujarati,malayalam}Debug.xml`)

- Both flavours: **0 errors, 29 warnings**.
- Gujarati breakdown: `GradleDependency` 11, `NewerVersionAvailable` 7, `AndroidGradlePluginVersion` 2, `ConfigurationScreenWidthHeight` 2, `UnusedResources` 2, `MonochromeLauncherIcon` 2, `ModifierParameter` 1, `ObsoleteSdkInt` 1, `IconLocation` 1.
- 20/29 are version advisories; 9/29 are actionable code/resource warnings (see PERF-19/21). Lint ran on debug variants only; `checkReleaseBuilds = false`; no `lint.xml`/baseline.

### 5. Tests (`android/app/build/test-results/**/TEST-*.xml`, Robolectric)

| Suite | Tests | Failures / errors / skipped | Time | Notes |
|---|---:|---|---|---:|---|
| Gujarati `CalendarDataRobolectricTest` | 5 | 0 / 0 / 0 | 6.125 s | `everyDayHasCleanNativeDisplayFields` 5.782 s; others 0.058–0.124 s |
| Gujarati `ScreenshotTest` | 6 | 0 / 0 / 0 | 9.927 s | `settingsScreen` 7.463 s (first-test warm-up); others 0.292–0.646 s |
| Malayalam `CalendarDataRobolectricTest` | 5 | 0 / 0 / 0 | 7.252 s | `everyDayHasCleanNativeDisplayFields` 6.895 s; others 0.057–0.138 s |
| Malayalam `ScreenshotTest` | 6 | 0 / 0 / 0 | 9.996 s | `settingsScreen` 7.503 s; others 0.303–0.718 s |
| **Total** | **22** | **0** | **~33.3 s test time** | timestamp 2026-12-24T22:27–22:28 UTC = 2026-12-25 03:57–03:58 IST |

- 22 tests, 12 screenshots (6 per flavour) written into `screenshots/`; test classes run on `@Config(sdk = [35])` while targetSdk is 36.
- `python -m pytest tests/pipeline --collect-only -q` → **150 tests collected in 0.29 s** (matches docs); docs report 150 passed in ~33 s.
- Generated Robolectric artifacts: `robolectric-tmp` 539.2 MB / 670 files / 17 dirs (native runtime copies 200.2 + 200.0 + 39.7 MB); `robolectric-home` 191.3 MB / 4 files; `android/app/build` 1,095.8 MB / 4,992 files.

### 6. Repo / provenance snapshot

- 227 tracked files, **61.78 MB** tracked; 623 loose git objects, 59.34 MiB, 0 packs (local copy); 23 commits; branches `main`, `app/gujarati`, `app/malayalam`; tags `gujarati-v1.0.0…v1.1.3`, `malayalam-v1.0.0…v1.1.3`.
- Top tracked dirs by bytes: `branding/regional-logo-concepts` 22 files / 46.20 MB; `screenshots` 12 / 3.39 MB; `branding/generated-icons` 12 / 2.85 MB; `content/gujarati` 5 / 2.38 MB; `content/malayalam` 5 / 2.35 MB; `docs/device-screenshots` 8 / 2.07 MB.
- `.github/` = 0 files; `.release/app.env` tracked (130 B, no secrets); no `*.jks`/`*.keystore`/`*.p12` tracked; `local.properties` ignored.
- Local untracked toolchain/AVD dirs: `.android-sdk` 3,588 MB, `.android-home` 2,894 MB, `.android-avd` 2,657 MB, `.gradle-home` 2,512 MB, `.toolchain` 1,375 MB, `.gradle-tmp` 88 MB, `.pylibs` 53 MB, `.tmp` 12 MB, `.gradle` 12 MB; root `IndiaCalendar-2027-milestone1.zip` 5.66 MB.

### 7. Provenance timeline (IST, 2026-12-25)

| Time | Event |
|---|---|
| 03:45:05 | `5c6a802` "chore: ignore local releases export folder" committed (HEAD at build time) |
| 04:00:05–04:00:43 | `mapping.txt` written 04:00:05 (Malayalam) / 04:00:33 (Gujarati); unsigned release APKs 04:00:08 (Malayalam) / 04:00:35 (Gujarati); signed APKs placed in `dist/` 04:00:41–04:00:43 |
| 04:04:26 | `a2b29ec` "fix(ui): device-testing fixes — dark masthead, measured grid fitting, month-start banner" committed (on `main`), touching 8 Android files incl. `DayCell.kt` (+137/−? changed lines) and `CalendarTheme.kt` |
| 04:04:51 / 04:04:56 / 04:05:05 | Malayalam release commit `7bb09d4` / Gujarati merge `3943cb8` / Gujarati release commit `4fe4e00` (`gujarati-v1.1.3` tag); source mtimes 04:04:56 |
| — | Embedded APK revision for both v1.1.3 APKs remains `5c6a802`; v1.1.2 embeds `fa24d92` while its tag is `e4f028c` |

### 8. What was not measured (limits of this audit)

No Gradle build/`clean`, no device/emulator, no ART/Compose tracing. Therefore: real cold-start ms, first-frame time, seed-import duration, per-frame jank, `TextMeasurer.measure` cost, JSON parse ms, R8 build duration, incremental build timing, install/on-device APK size, battery/memory on device, and whether v1.1.3 is byte-for-byte reproducible from the tag are **not measured**. Estimates are labelled as such. A follow-up with `./gradlew :app:assembleGujaratiRelease` from a clean tree + Macrobenchmark on the existing API-36 emulator and one low-end physical device would close most gaps.

---

## Verified-OK

Things I checked and found sound (so they do not need re-investigation):

1. **APK is compact and properly stripped for its content.** 2.26–2.30 MB, 113 entries, one dex (2.65 MB), 14 resource entries, no source/`.class`/`mapping.txt`/`.kotlin_module` in the zip. Resource shrinking/obfuscation is visibly active (`res/6_.png`, `res/xz.png`, `res/0K.xml` … instead of readable names); `isMinifyEnabled = true` + `isShrinkResources = true` (`build.gradle.kts:74-81`) and `proguard-android-optimize.txt` default rules are configured.
2. **JSON dataset is an efficient archive member** (114.6 KB compressed from 1.32 MB; 8.7 %). Shipping JSON instead of a prebuilt DB is not a size problem; only the parse/insert path (PERF-04) is.
3. **First-launch work is correctly off the main thread and atomic.** `Application.onCreate` → `Dispatchers.IO` (`BharatCalendarApplication.kt:24-27`); `CalendarSeeder` wraps parsing/DB work in `withContext(Dispatchers.IO)` (`:42`); `CalendarRepository` flows use `.flowOn(Dispatchers.IO)` (`:51,61,66`); `replaceCalendar` runs in a single Room transaction with `performInTransactionSuspending`; the 5 callers are serialised by `Mutex` + `@Volatile cached` (`CalendarSeeder.kt:30-51`), so there is no duplicate import and no main-thread disk I/O or JSON parse.
4. **Room schema/queries are indexed and bounded.** `day.epochDay` is the PK; `festival.epochDay` and `sourceId` have indexes; `day.date` is a unique index (`CalendarEntities.kt:18,62`); month queries are `BETWEEN` over 28–31 rows ordered by `epochDay`; day queries are `LIMIT 1`; `observeAllFestivals` returns only 93/76 rows. `schemas/1.json` (11,736 B) and `schemas/2.json` (12,732 B) are exported and tracked; version 2 with `fallbackToDestructiveMigration(dropAllTables = true)` is defensible because the DB is derived and user data lives in DataStore.
5. **Festivals list uses lazy layout correctly.** `LazyColumn` with `key = "month-$month"` and `key = festival.id` (`FestivalsScreen.kt:139-158`), `remember(state.visibleFestivals)` for grouping (`:73-77`), fixed-size row layout; search is in-memory over ≤93 rows (`CalendarViewModel.kt:164-191`) — no perf concern at this dataset size.
6. **Images/fonts are not a runtime problem.** Only one bitmap is decoded: `brand_logo` 384×384 → 0.56 MB RGBA, shown at 116 dp in Settings (`SettingsScreen.kt:172-176`); the 432×432 launcher foreground is system-rendered; no image-loading library, no large `BitmapFactory` decoding. Two regional TTFs per flavour (Gujarati 147,448 + 144,736 B; Malayalam 112,256 + 111,052 B), loaded as resources with the right weights.
7. **Skeleton states are static** — `LoadingSkeletons.kt` has no infinite animation (comment at `:28-31`), so the seed wait does not burn frames on shimmer. Good for low-end devices.
8. **Signing/checksums are internally consistent.** Both v1.1.3 APKs and both `SHA256SUMS.txt` (dist + releases) and `release.json` `bytes`/`sha256` match: Gujarati `5461d086…1e9eaf57` / 2,295,442 B; Malayalam `430c3f6c…5974632e` / 2,262,674 B; v1.1.2 hashes match its own sums. `apksigner verify` → v2+v3; `zipalign -c -P 16 -v 4` passes.
9. **No secrets in git.** `git ls-files` has no `.jks`/`.keystore`/`.p12` and only `.release/app.env` among env/key-like files; its content is `FLAVOR`, `APPLICATION_ID`, `DATASET_ID`, `APK_ASSET` (no password/token/key material). `local.properties` is ignored; `*.keystore` ignored; `dist/*.jks` ignored. Demo keystore itself is not in the repo. (Custody/provenance still needs work — PERF-10.)
10. **Version identity is consistent for v1.1.3.** `versionCode = 5`, `versionName = "1.1.3"` in `build.gradle.kts:19-20`; `aapt2 dump badging` for Gujarati: `versionCode='5' versionName='1.1.3' package='com.bharatcalendar.gujarati'`, minSdk 26, targetSdk 36, compileSdk 36, locales `gu`/`ml`; both flavours' outputs, `release.json`, docs and tags say 1.1.3 (only the tag *names* in release.json are wrong — PERF-18).
11. **Build toolchain choices are coherent.** AGP 8.13.2 + Gradle 8.13 + Kotlin 2.2.21 + KSP 2.2.21-2.0.5 + Compose BOM 2025.10.01 + Room 2.8.3; Java 17 bytecode target with JDK 21; `compileSdk`/`targetSdk` 36; `resourceConfigurations` en/ml/gu (`build.gradle.kts:22`); `android.nonTransitiveRClass=true`; `org.gradle.caching=true`; no dynamic versions (`+`/`latest.release`) in the catalog.
12. **Tests pass and the pipeline count is real.** 150 pipeline tests collected (`pytest --collect-only`), 22 Robolectric tests executed this run (5 data + 6 screenshot per flavour), 0 failures/errors/skips; the data tests read the real APK assets into Room and scan all 1,096 days (`everyDayHasCleanNativeDisplayFields`), cover all 1,096 day rows, dataset-version replacement, and region anchors; pipeline has a byte-identical rebuild check in CI template (`ci.yml:35-36`).
13. **Release metadata is honest about maturity.** `release.json:7,52-53`: demo key, `physicalDeviceTested: false`, `nativeReview: false`; release notes line 66 says demo key, not Play production; the docs explicitly list what was not verified (no physical phone, no low-end cold start, no native review, unresolved dates). The gap is that unchecked items were not carried into the release gate, not that they were hidden.
14. **The v1.1.3 binaries do contain the intended device-testing fixes.** Dex comparison v1.1.2 → v1.1.3: `ml-IN` literal 1 → 0 (old DayCell `BreakIterator` truncation gone); dex grew by ~3 KB; the measured-fitting code is referenced (`LocalWindowInfo` string present in dex). So the binary is functionally the "device-tested edition" it claims; only its recorded source revision is wrong (PERF-01).
15. **Lint was actually run and saved** for both flavours (`lint-results-gujaratiDebug.{xml,html,txt}`, Malayalam equivalents); 0 errors, 29 warnings each — the report exists, it is the summary wording that is inaccurate (PERF-19).

---

## Recommendations (prioritised)

**P0 — before these artifacts are treated as a final release (hours–1 day)**

1. **Rebuild v1.1.3 (or cut v1.1.4) from a clean tag in CI**; reject dirty trees; stamp commit + dirty flag into `BuildConfig` and into `release.json`; republish checksums; delete/mark-superseded the current assets. (PERF-01)
2. **Activate the workflows** under `.github/workflows/`: run on `main`, `app/**`, and `*-v*` tags; `abortOnError = true`, `checkReleaseBuilds = true`; add a `verifyRelease` job that checks `apksigner`, `zipalign`, SHA-256, embedded revision == tag, APK/dex size budget, and uploads mapping + checksums + provenance. (PERF-02)
3. **Freeze the release record**: commit or GitHub-attach `release.json`, notes, `SHA256SUMS.txt`, signer fingerprint, and R8 mapping; fix `gitTag`, `.release/app.env`, README/dist/branching contradictions; tick the checklist with evidence. (PERF-10, PERF-18, PERF-29)

**P1 — performance (this week; measure before/after with Macrobenchmark)**

4. **Baseline + startup profile** (`:baselineprofile` module, generate for cold start/month scroll/day open/search; ship `baseline-prof.txt`; regenerate and verify compiled `baseline.prof` contains app rules). (PERF-03)
5. **Measure cold start and seed import on a release build**; collapse the 5 warm-up callers to one; add `HashSet` validation; if > budget, move to a prebuilt DB asset or compact binary seed; trim derivable fields. (PERF-04, PERF-24)
6. **Hoist `TextMeasurer`** to `MonthGrid` (single instance, larger cache, pass fit results down) and remove synchronous measuring from `DayCell` composition; hoist styles. (PERF-05, PERF-20)
7. **Fix stale `MonthUiState`/`TodayUiState`** so a month switch composes the grid once; add a ViewModel test for it. (PERF-07)
8. **Collect state per destination** so `WhileSubscribed` works and the festival query is not alive on cold start; stabilise nav lambdas. (PERF-06)
9. **Remove `IntrinsicSize.Min` rows** and draw rules in the Row; optionally `key(epochDay)` the cells. (PERF-09)
10. **Convert the two PNGs to WebP q85** (expected −455 KB / −445 KB → ~1.84 MB / ~1.82 MB APK) and add a size budget; keep 432 px foreground. (PERF-08)

**P2 — build, tests, supply chain (next 1–2 weeks)**

11. Configuration cache on; one Gradle invocation per CI job; `gradle/actions/setup-gradle`; cache `robolectric-home`; drop debug APKs from release; wrapper SHA-256; pin actions by SHA; dependency verification. (PERF-13, PERF-27)
12. Replace `material-icons-extended` with 13 vectors; measure R8 time/mapping/dex. (PERF-16)
13. Narrow R8 keep rules; remove `-keepattributes *Annotation*`; re-test and measure seeds/dex. (PERF-12)
14. Real golden screenshot tests (or explicitly document smoke-only), move outputs to `build/`, pin locale/tz, run on API 36, add full-`IndiaCalendarApp` test with in-memory Room + temp DataStore, decide `androidTest` fate. (PERF-14)
15. Clean up Robolectric temp dirs after runs; add a `cleanRobolectric` task; document the sandbox home/tmp override. (PERF-15)
16. Archive mapping/seeds per release in a restricted place; add crash/ANR observability or document Play Vitals deobfuscation. (PERF-29)

**P3 — hygiene and docs (ongoing)**

17. Move `branding/regional-logo-concepts` (46.2 MB) out of the app repo / history; drop derived CSV/SQLite from tracking; remove the root 5.66 MB zip; add a repo-size check. (PERF-17, PERF-28)
18. Correct lint/verification wording and generate evidence tables from reports; document known warnings with owners. (PERF-19)
19. Exclude `calendar.db` from cloud backup; trim `META-INF`/DebugProbes residue (retain required notices); fix `screenWidthDp` fit width; delete dead `takeGraphemes`/unused DAO search. (PERF-21, PERF-22, PERF-23, PERF-25)
20. Plan dependency upgrades: patch/minor set first (Room 2.8.5, BOM 2026.12.00, lifecycle 2.11.1, activity 1.13.1, navigation 2.10.2, datastore 1.3.0, serialization 1.13.0, coroutines 1.11.0, Robolectric 4.18.1), then AGP 9/Gradle 9/Kotlin 2.5 as a dedicated migration. (PERF-26)

### Expected impact snapshot

| Change | Effort | Expected effect |
|---|---|---|
| WebP q85 for 2 PNGs (PERF-08) | low | −455 KB Gujarati (−19.8 %), −445 KB Malayalam (−19.7 %) APK, no code change |
| Hoist TextMeasurer + drop IntrinsicSize rows (PERF-05/09) | medium | removes 30–42 measurer instances + ~60–84 in-composition text layouts per month; eliminates 5–6 intrinsic row passes per layout |
| Fix stale month state (PERF-07) | low | one grid composition per month switch instead of two; removes visible mistmatch frame |
| Per-destination collection (PERF-06) | low–medium | removes full-table festival query + filter from cold start and non-festival tabs; reduces root recompositions |
| Baseline/startup profile + seed single-flight (PERF-03/04/24) | medium–high | only lever with direct cold-start impact on low-end devices; requires Macrobenchmark numbers |
| material-icons-extended → 13 vectors (PERF-16) | low–medium | large R8 input/mapping reduction (~257k mapping lines today); build time down; dex delta to measure |
| Narrow R8 keeps (PERF-12) | low | tens of KB dex; cleaner mapping; full optimisation of Room/data classes |
| Config cache + CI cache + single invocation (PERF-13) | low | faster CI and local builds; fewer cold JVMs (3 → 1) |
| Repo cleanup (PERF-17) | medium (history rewrite) | tracked bytes 61.8 MB → ~15 MB, faster clones/CI checkouts |

---

*Audit artefacts used: `dist/*.apk` (all 4), `releases/v1.1.3/*`, `releases/v1.1.2/*`, `android/app/build/outputs/**`, `android/app/build/reports/**`, `android/app/build/intermediates/{merged_art_profile,combined_art_profile}/**`, `android/app/build/generated/ksp/**`, `content/*/calendar-2027.json`, `git` history/tags/objects, `apksigner` 36.0.0, `zipalign` 36.0.0, `aapt2` 36.0.0, `dexdump` 36.0.0, Python 3.12.10 (zipfile/sqlite3/json/Pillow), and the existing Gradle report outputs. No files were modified apart from creating this report.*
