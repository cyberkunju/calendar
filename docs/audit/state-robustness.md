# State, interaction and robustness audit — India Calendar v1.1.3

**Audit date:** 2026-12-25  
**Scope:** `android/app/src/main/java/com/bharatcalendar/**`, manifest, app/build config, existing tests, `docs/technical-contract.md`, `docs/verification.md`, bundled seed data, Room schemas and version tags.  
**Method:** read-only static review plus read-only Python checks of both seed files and `git show`/`git diff` against release tags. No Gradle, emulator, or source-file changes were made. The working tree is on `app/gujarati`; `git diff app/gujarati..app/malayalam -- android/app/src/main/java android/app/build.gradle.kts` is empty, so the shared Kotlin audited here is identical in both flavours.  
**Finding count:** 1 Critical, 3 High, 7 Medium, 4 Low.

## Summary

The device-tested **happy path** (fresh install → seed → browse → favourite → share/search/settings) is coherent, and the v1.1.2 → v1.1.3 upgrade is safe. The weak area is everything off that path: failures are converted into successful-looking empty states, there is no working recovery path, date boundaries are enforced only in the UI and only after asynchronous metadata arrives, and several pieces of screen state are lost on process death. A user whose Room database is corrupt or whose seed write fails gets a misleading, effectively unrecoverable app rather than an error with a working Retry. Once the real clock leaves 2026–2028, the default landing month and all "Go to today" actions become empty or incomplete.

Key conclusions:

- **v1.1.2 → v1.1.3 does not involve a Room v1→v2 migration.** Both tags declare Room `version = 2`, `versionCode` 4→5, the same dataset IDs (`malayalam-2027.2`, `gujarati-2027.2`), and byte-identical seed blobs. Favourites/settings live in a separate DataStore and are untouched; there is nothing to migrate or re-seed. The only Room v1→v2 jump is the older v1.0.0 → v1.1.0 upgrade, which uses destructive fallback and re-seeds from assets (see Verified-OK).
- **Error/retry state is broken** (STATE-01): `MonthUiState.error`, `TodayUiState.error` and `FestivalsUiState.error` are effectively unreachable, and `retry()` cannot restart a flow that already failed.
- **Out-of-coverage dates are not handled** (STATE-02): on 2029-01-01 the app opens an empty January 2029, the empty-state CTA loops, and the Today tab renders an incomplete almanac with no explanation.
- **Month/day changes can display the previous month's data under the new header** (STATE-03) because `combine(_month, monthData)` does not carry the requested key with the payload.
- **Corrupt or partially populated Room databases are never repaired** (STATE-04), even though the canonical content is bundled in assets.

| ID | Severity | Area | Finding |
|---|---|---|---|
| STATE-01 | Critical | Error state / retry | Failures become false empty/content states; Retry is unreachable or a no-op |
| STATE-02 | High | Date boundary | Today outside 2026–2028 has no valid landing month and no out-of-range state |
| STATE-03 | High | Month/Today state | New month/date is combined with the previous payload for at least one frame |
| STATE-04 | High | DB corruption | Corrupt, partial or metadata-less Room DB is trusted or throws; never re-seeded |
| STATE-05 | Medium | Month navigation | Bounds are UI-only and async; VM `nextMonth()` can overshoot; rapid taps at boundary |
| STATE-06 | Medium | Process death | Month, search, filter and open day are lost; no `SavedStateHandle` |
| STATE-07 | Medium | Midnight/clock | "Today" does not update while the app stays in the foreground |
| STATE-08 | Medium | Date change | `refreshToday()` auto-month logic fails on multi-day gaps and hijacks previous-month browsing on the 1st |
| STATE-09 | Medium | Missing day | Empty grid cells are clickable; day detail shows an incomplete page with no "no data" state |
| STATE-10 | Medium | Filter logic | "Cultural" filter means "not a public holiday"; misclassifies religious observances |
| STATE-11 | Medium | Persistence failure | DataStore writes are uncaught (low storage/corruption → crash); no corruption handler |
| STATE-12 | Low | Cold start | Saved theme/language/text size/favourite star flash defaults before DataStore loads |
| STATE-13 | Low | Search | Trim-only normalization; ZWNJ and repeated-space queries miss valid festivals |
| STATE-14 | Low | Localization | Gujarati Settings "Contents" row hardcodes Malayalam native text |
| STATE-15 | Low | Back stack | Rapid double-tap on the Settings back arrow can pop more than one destination |

---

## Critical

### STATE-01 — Seed/database failures become false empty states, and `retry()` cannot recover them

**Severity:** Critical  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:105-127`, `:129-151`, `:153-199`, `:221-230`, `:287-295`; `android/app/src/main/java/com/bharatcalendar/ui/components/ErrorStates.kt:40-89`; `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:93-94`, `:152-166`; `android/app/src/main/java/com/bharatcalendar/ui/screens/TodayScreen.kt:71-93`; `android/app/src/main/java/com/bharatcalendar/ui/screens/FestivalsScreen.kt:116-138`; `android/app/src/main/java/com/bharatcalendar/ui/screens/SettingsScreen.kt:133-148`.

**What is wrong:**

1. The inner catches replace failures with "successful" payloads instead of error states:
   - `monthData` catches and emits `MonthData(emptyList(), emptyList())` (`CalendarViewModel.kt:105-111`). `monthState` then emits `MonthUiState(days = [], loading = false, error = null)`; its own `.catch` at `:120-122` is only reachable if the `combine` lambda itself throws, which it does not. `MonthUiState.error` is therefore effectively never set.
   - `todayDetails` catches and emits `DayDetails(null, emptyList())` (`:129-135`). `todayState` emits `day = null, festivals = [], loading = false, error = null`; the catch at `:144-146` is likewise dead for repository failures.
   - `allFestivals` catches and emits `emptyList()` (`:153-162`). `festivalsState` emits `loading = false, error = null`; the catch at `:192-194` is dead for repository failures.
2. The catches sit **outside** the `flatMapLatest` that is driven by `_reloadTick`. Once an upstream read throws, that `flatMapLatest` chain is completed by the catch. For `monthState`/`todayState`/`festivalsState`, the enclosing `combine` stays alive because `_month` / `_today` / query flows never complete, so `WhileSubscribed(5_000)` never stops/restarts it either. `datasetInfo` uses `SharingStarted.Eagerly` and has already completed. Consequently `retry()` increments `_reloadTick`, but `monthData`, `todayDetails`, `allFestivals` and `datasetInfo` are no longer collecting `_reloadTick`; the retry is a no-op in the same foreground session.
3. The UI therefore lies in every failure mode:
   - **Calendar:** `showEmpty = !loading && error == null && days.isEmpty()` is true, so it shows "This month is outside the bundled data range" plus a "Go to today" button — even though the month is inside coverage and the real problem is missing/corrupt data.
   - **Today:** shows the normal hero, "Unavailable" instead of a traditional date, hidden Panchang/sunrise rows, and "No festival today" — indistinguishable from a day with sparse data.
   - **Festivals:** shows "No festivals in this filter" with no action when the dataset failed to load.
   - **Settings:** `datasetInfo == null` is rendered as "Loading dataset information…" with skeleton lines forever; it never transitions to an error.
4. `ErrorCard` (which has the wired Retry button) is unreachable for these failures. `GlobalErrorBanner` is the only visible error affordance and has only Dismiss (`ErrorStates.kt:40-89`), no Retry. The banner also exposes raw exception text, including the developer instruction to run the Python pipeline.
5. The first failure also leaves `_globalError` sticky: if a later subscription happens to succeed (for example after backgrounding for more than 5 seconds and returning, which restarts some `stateIn` chains), the banner is not cleared automatically, while `datasetInfo` remains `null` until the process restarts.

**Reproduction scenario:**

1. Launch a build in which the first seed fails — for example free storage during first launch so the Room transaction throws, install a build with the asset omitted/renamed, or corrupt `calendar.db` (see STATE-04). A deterministic unit-level equivalent is a fake repository whose `observeMonth`/`observeDay`/`observeAllFestivals` throw `IOException` on the first call.
2. Observe the error banner; dismiss it.
3. Calendar says the current month is outside the bundled range and offers "Go to today" (which stays on the same month); Today shows a date hero with "Unavailable", "No festival today" and no panchang; Festivals says "No festivals in this filter"; Settings remains on the dataset-loading skeleton indefinitely.
4. Even if a temporary failure clears immediately, pressing an ErrorCard's Retry (if one were shown) or calling `retry()` does nothing: `_reloadTick` is incremented but the failed flows have already completed. Only killing the process (or, for some flows, backgrounding for over five seconds to restart `WhileSubscribed`) causes another attempt, and `datasetInfo` still does not recover.

**Suggested fix:**

- Model each data area as an explicit `Loading / Content / Empty / Error` state, and carry the requested key (`YearMonth`, `LocalDate`) with the result.
- Put the catch **inside** the per-request `flatMapLatest`, so a failed request emits an error result without completing the `_reloadTick`-driven outer flow. Example shape:
  ```kotlin
  combine(_month, _reloadTick) { month, _ -> month }
      .flatMapLatest { month ->
          repository.observeMonth(month)
              .map { MonthPayload(month, it.days, it.festivals, error = null) }
              .catch { e -> emit(MonthPayload(month, emptyList(), emptyList(), error = e.userMessage())) }
      }
  ```
  Do the same for `todayDetails`, `allFestivals`, and `datasetInfo`. `retry()` should then restart the query on the next tick without needing a new collector.
- Treat `days.isEmpty()` as "outside coverage / no data" only when the requested month is known to be outside the dataset range and the load succeeded. If the load failed, show the error card.
- Make `GlobalErrorBanner` take an optional Retry action, or suppress it when an inline ErrorCard is visible; clear the global error on a successful retry.
- Do not show raw exception/developer text to users; map to a localized user message and keep the technical detail only in debug logs.

---

## High

### STATE-02 — "Today" outside 2026-01-01…2028-12-31 has no valid landing month and no out-of-range state

**Severity:** High  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:87-91`, `:242-252`; `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:76-94`, `:126-166`; `android/app/src/main/java/com/bharatcalendar/ui/screens/TodayScreen.kt:58-93`, `:160-170`; `android/app/src/main/java/com/bharatcalendar/ui/components/TodayStrip.kt:96-115`; `android/app/src/main/java/com/bharatcalendar/ui/components/MonthYearPickerDialog.kt:63-66`.

**What is wrong:**

- `_today = MutableStateFlow(LocalDate.now())` and `_month = MutableStateFlow(YearMonth.from(_today.value))` are unconstrained by dataset coverage. If the device date is before 2026-01-01 or after 2028-12-31, the app opens on a month with no rows.
- `goToToday()` sets both `_today` and `_month` back to that same out-of-range date, so the empty-state CTA "Go to today" is a loop. On 2029-01-01, Next is disabled (`month < maxMonth` is false) and Previous is enabled; the user can only walk backwards one month at a time, or discover the month picker (which happens to coerce its year into 2026–2028). On 2025-12-31 the reverse happens.
- The Today tab has no out-of-range branch. `TodayHero` renders the out-of-range date with "Unavailable" traditional date and no festival; the Panchang, sunrise/sunset and day-segment rows are individually hidden because their values are null (`PrintValueRow` returns on null), leaving an empty-looking but "successful" page. "View month" calls `showMonth(YearMonth.from(todayState.date))` and lands on the same empty month.
- `TodayStrip` on Calendar likewise shows the out-of-range Gregorian date with no traditional date and no explanation.
- This is not hypothetical for the product: the coverage ends 2028-12-31, and nothing in the app prevents launch on 2029-01-01. It is also reachable earlier by manually moving the device clock or timezone.

**Reproduction scenario:**

1. Set the device date to 2029-01-01 (or inject a clock at that date; current audit clock is 2026-12-25, inside coverage).
2. Cold-launch. Calendar opens January 2029, empty; the card reads "This month is outside the bundled data range"; tapping "Go to today" leaves it unchanged.
3. Open Today: it shows "1 January 2029" in the hero with "Unavailable" for the traditional date, no panchang values, no sunrise/sunset, and "No festival today"; "View month" opens the same empty January 2029.
4. Repeat with 2025-12-31: Previous is disabled and the app opens December 2025 empty; the CTA loops the same way.

**Suggested fix:**

- Inject an `androidx.lifecycle`-independent clock (`java.time.Clock`/`ZoneId`) and resolve an **effective browsing date**: clamp real today into `[coverageStart, coverageEnd]` for default navigation, while retaining the real today separately so the UI can say "Today (2029-01-01) is outside this edition's coverage".
- On launch, if real today is outside coverage, open the nearest coverage month (January 2026 or December 2028) rather than an empty month.
- Keep "Go to today" but have it open the nearest valid month and show a distinct out-of-range notice. On the Today tab render an explicit out-of-range `EmptyStateCard` with the coverage dates and a CTA to the nearest month, instead of a partial almanac.
- Make the empty-month state's CTA context-aware ("Open January 2026" / "Open December 2028") whenever the current month is beyond a bound.
- Add clock-injected tests for 2025-12-31, 2026-01-01, 2028-12-31 and 2029-01-01.

---

### STATE-03 — Month and Today state pair the new requested date with the previous payload

**Severity:** High  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:105-127`, `:129-151`; `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:119-124`, `:152-201`; `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:218-262`.

**What is wrong:**

- `monthData = combine(_month, _reloadTick) { month, _ -> month }.flatMapLatest { repository.observeMonth(it) }`. `monthState = combine(_month, monthData) { month, data -> MonthUiState(month = month, days = data.days, ... loading = false) }`.
- When `_month` changes, `combine` emits immediately with the **new** `_month` and the **old** `monthData` still held downstream. `loading` is set to `false` (it is only the initial value of the `stateIn`; it is never true again). Only later does the new Room flow emit.
- During that window `MonthGrid(month = newMonth, days = oldMonthDays, ...)` builds cells for the new month, finds no matching `epochDay` in `daysByEpoch`, and renders every cell without its traditional date/festival/nakshatra. Simultaneously `MonthEraAndStats` reads the **old** `days` and `festivalsByDay`, so under the new month header it prints the old month's era, festival/holiday counts and "Key dates" (and those old festival days are invisible in the grid because their epoch days do not belong to the new month). If the Room emission is delayed by slow storage, a cold query or a large reseed, the wrong content stays on screen much longer than a frame.
- `todayState` has the same shape: `combine(_today, todayDetails)`. After `refreshToday()` changes `_today`, it emits the new date paired with the previous day's traditional date, festival list and times until `observeDay(newDate)` emits.
- There is no "navigating/loading" indication during month changes because `loading` remains `false`; users see cells briefly blank or old metadata.

**Reproduction scenario:**

1. Open Calendar on December 2026 (data loaded).
2. Tap Next to January 2027, or use a fake repository that delays `observeMonth(Jan 2027)` by 500 ms.
3. Before the delayed emission arrives, the header reads January 2027 while the era/counts/key-dates region still shows December 2026 data, and the grid cells have no traditional-date lines or festivals. On a normal device this appears as a visible flicker; under delayed I/O it persists.
4. A Turbine test with delayed `observeMonth` can assert the bug directly: an emitted `MonthUiState.month == 2027-01` whose `days` are all from 2026-12.

**Suggested fix:**

- Attach the request key to the payload inside the per-month flow, and build UI state only from the payload's own key:
  ```kotlin
  combine(_month, _reloadTick) { month, _ -> month }
      .flatMapLatest { month ->
          repository.observeMonth(month)
              .map { MonthPayload(month, it.days, it.festivals, error = null) }
              .catch { ... MonthPayload(month, ..., error = ...) }
      }
      .map { payload -> MonthUiState(month = payload.month, days = payload.days, ..., loading = false) }
  ```
- Alternatively keep the last successful content only when `monthState.month == requestedMonth`; otherwise render a loading state or keep the old month under the old header until the new one is ready.
- Do the same key pairing for `todayState` (date + details) and `dayDetail`; do not use `_detailDate.value` from inside a `combine` lambda as a stand-in for the payload key.

---

### STATE-04 — Corrupt, partial or metadata-less Room database is trusted or throws, and is never rebuilt from assets

**Severity:** High  
**Files:** `android/app/src/main/java/com/bharatcalendar/data/seed/CalendarSeeder.kt:40-51`, `:84-105`, `:127-131`; `android/app/src/main/java/com/bharatcalendar/data/local/CalendarDatabase.kt:25-28`.

**What is wrong:**

- The seeder treats `dao.dayCount() > 0` as proof that the database is healthy. It then calls `readDatasetInfoFromDatabase()`, which throws `"Calendar database is populated but metadata is missing"` if the `metadata` table is empty/incomplete. There is no fallback to the bundled asset when the DB is populated but unusable.
- If metadata exists and `existing.datasetId == expectedDatasetId`, the seeder returns it without checking that the `day` table is complete, contiguous, or matches `day_count`; it also never checks `festival_count` or festival→source integrity. A truncated DB (for example from an interrupted restore, external corruption, or a bad previous write) is accepted, and missing days appear as blank cells (STATE-09).
- `CalendarDatabase.build()` installs only `fallbackToDestructiveMigration(dropAllTables = true)`. That handles **schema version/migration** gaps, not SQLite corruption, a missing metadata row, or a partial data set. There is no `SQLiteDatabaseCorruptException`/`SQLiteException` handler that closes, deletes and recreates the derived DB.
- `seedIfNeeded()`'s cache is only set after a successful seed; it does not help re-seed a previously accepted-but-incomplete DB. Validation (`validate(seed)`) runs only on a fresh asset read; it checks count/first/last epoch day but not unique/contiguous epochs, `date`↔`epochDay` consistency, weekday, `festivalCount`, duplicate festival IDs, or source foreign keys.
- Combined with STATE-01, the user cannot clear the bad DB from inside the app; the only recovery is system "Clear storage" or reinstall.

**Reproduction scenario:**

- **Missing metadata:** with the app's `calendar.db` (debuggable build, `run-as`/backup restore, or a test fixture), `DELETE FROM metadata;` while leaving `day` rows. Relaunch → every data flow throws "Calendar database is populated but metadata is missing"; `datasetInfo` stays null; UI shows the STATE-01 false-empty behaviour.
- **Partial data:** delete `day` rows for a range (e.g. March 2027) while leaving `metadata` intact with `dataset_id = gujarati-2027.2` and `day_count = 1096`. Relaunch → seeder returns the cached metadata and never re-seeds; March cells are blank/clickable, and `festival` rows for the removed days still exist (fetched into day detail when a missing day is opened, because festivals are queried independently).
- **Corrupt file:** truncate/overwrite bytes of `calendar.db`. Opening or first query throws a SQLite corruption exception; there is no recovery path.

**Suggested fix:**

- Add an explicit startup integrity check before returning cached info: metadata complete; `dataset_id == expectedDatasetId`; `dayCount == expected coverage count`; first/last epoch days match coverage; unique/contiguous days; each `day.date` matches `LocalDate.ofEpochDay(epochDay)`; festival count matches metadata and all festival epoch days/source IDs resolve. If any check fails, re-seed from the asset inside a transaction.
- Catch SQLite corruption/IO exceptions while opening/querying: close the DB, delete `calendar.db` and its `-wal`/`-shm` sidecars, rebuild and seed from assets. Surface a localized error only if the asset itself cannot be read.
- Strengthen `validate(seed)` with the same invariants so a semantically malformed seed cannot pass on count alone.
- Keep destructive schema fallback only for this derived content DB (see Verified-OK); if user data ever moves into Room, add real migrations first.

---

## Medium

### STATE-05 — Month bounds are enforced only by UI `enabled` state; ViewModel navigation is unbounded

**Severity:** Medium  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:234-240`; `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:76-91`, `:109-116`, `:205-215`; `android/app/src/main/java/com/bharatcalendar/ui/components/TodayStrip.kt:290-331`.

**What is wrong:**

- `previousMonth()`, `nextMonth()` and `showMonth()` apply no coverage bounds. The only guard is `MonthHeader`'s `enabled = canGoPrevious/canGoNext`, computed from `datasetInfo?.coverageStart/End`.
- `datasetInfo` is loaded asynchronously and is initially `null`. While it is null, `minMonth`/`maxMonth` are null, so `canGoPrevious` and `canGoNext` are both `true`. If metadata loading fails (or is slow), the arrows remain enabled indefinitely.
- A boundary tap is only safe after recomposition flips `enabled` to false. A rapid second tap before that recomposition can invoke the same unbounded `onNext`/`onPrevious` again. On a slow frame this is easy to hit at December 2028 or January 2026; the result is January/February 2029 or December 2025. Once outside, `Go to today` may return to the current month (if today is inside coverage) but nothing prevents the same overshoot.
- The picker fallback `yearRange = (month.year - 2)..(month.year + 2)` when coverage is null allows selecting many out-of-range years, including months before `coverageStart`/after `coverageEnd` when coverage is a partial year. `showMonth` does not validate the target.

**Reproduction scenario:**

1. Navigate to December 2028 (the last covered month) with data loaded.
2. Double-tap Next quickly (or trigger two clicks before `enabled=false` is composed). The header moves to January 2029, then February 2029; both show the empty month state. Even easier with a slow debug build or by causing `datasetInfo` to stay null.
3. Unit-level: call `viewModel.nextMonth()` twice from December 2028 and observe `_month == 2029-02`. Cold start near end-2028 and immediate tapping reproduces the async-metadata variant.
4. Open the picker while `datasetInfo == null` → years around the current month are offered regardless of coverage.

**Suggested fix:**

- Move the clamp into the ViewModel: derive `minMonth`/`maxMonth` from `BuildConfig` coverage constants (or from the seeded metadata before exposing navigation) and implement `previousMonth()`/`nextMonth()` with atomic clamped updates, e.g. `_month.update { it.minusMonths(1).coerceAtLeast(minMonth) }`, `plusMonths(1).coerceAtMost(maxMonth)`.
- Make `showMonth` ignore/coerce targets outside coverage, and have the picker iterate only months that intersect coverage.
- Expose `canGoPrevious`/`canGoNext` in UI state from the ViewModel rather than computing from nullable `datasetInfo`.
- Add unit tests for both bounds, two rapid calls at each bound, and in-range month transitions.

---

### STATE-06 — Process death loses month, festival search/filter, and open day; no `SavedStateHandle`

**Severity:** Medium  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:87-103`, `:238-260`, `:297-306`; `android/app/src/main/java/com/bharatcalendar/MainActivity.kt:22-24`; `android/app/src/main/java/com/bharatcalendar/ui/IndiaCalendarApp.kt:50-58`, `:73-75`; `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:75`.

**What is wrong:**

- All browsing state lives in plain `MutableStateFlow`s inside the ViewModel: `_month`, `_today`, `_festivalQuery`, `_festivalFilter`, `_detailDate`. The factory (`CalendarViewModel.Factory`) creates the VM with only the repositories; there is no `SavedStateHandle` and no `onSaveInstanceState` path for these values.
- They survive configuration changes (rotation, dark-mode, font-scale changes) because the ViewModel is retained, but not process death / "Don't keep activities". On recreation `_month` resets to the current month, `_festivalQuery` to `""`, `_festivalFilter` to `ALL`, `_detailDate` to `null`, and `_today` to `LocalDate.now()`.
- Only `showMonthPicker` uses `rememberSaveable` (`CalendarScreen.kt:75`) and the NavController restores the back-stack route. That creates a partial restore: for example, the app can restore on the Festivals destination with the search box empty, or restore `showMonthPicker = true` while the underlying `_month` has reset and the picker's saved year/month is unrelated to the current month.
- `dayDetail` is a Compose `Dialog` driven by VM state, not a nav destination, so an open day page simply vanishes after process death even though the navigation back stack may be restored.
- Favourites/settings are safe (DataStore) — the favourite star state itself survives, but the open day that was showing it closes.

**Reproduction scenario:**

1. Malayalam flavour: Calendar → navigate to March 2027 → open 15 March, scroll down.
2. Background the app and kill the process (`adb shell am kill com.bharatcalendar.malayalam`, or Developer options → "Don't keep activities" and press Home). Relaunch.
3. Calendar returns to December 2026 (the current month) with the day dialog closed; March and the day page are lost. (The favourite itself is still stored if it was toggled.)
4. Festivals → search "Onam", filter "Holidays"; kill/restore → search and filter are reset to empty/All while the route remains Festivals.

**Suggested fix:**

- Create the ViewModel with `SavedStateHandle` (via `CreationExtras.createSavedStateHandle()` in the factory) and store `selectedMonth` as ISO `String` (`YearMonth.toString()`), open day as ISO date/epochDay (`Long`), query as `String`, filter as enum name. Restore them in `init` and keep `SavedStateHandle` updated in the setters (or use `savedStateHandle.getStateFlow`).
- If "following today" is introduced for STATE-08, persist that flag as well; recompute today from the clock on restore.
- Restore an open day only after seed/data is available; if it is missing, close it gracefully.
- Test with `StateRestorationTester`/`SavedStateHandle` and an emulator "Don't keep activities" run.

---

### STATE-07 — "Today" never updates while the app stays in the foreground across midnight or a clock/timezone change

**Severity:** Medium  
**Files:** `android/app/src/main/java/com/bharatcalendar/MainActivity.kt:24-34`; `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:87`, `:242-252`.

**What is wrong:**

- `_today` is initialised once from `LocalDate.now()` and refreshed only by an `ON_RESUME` lifecycle observer in `MainActivity`. There is no ticker scheduled for the next local midnight, no `Intent.ACTION_DATE_CHANGED` / `ACTION_TIME_CHANGED` / `ACTION_TIMEZONE_CHANGED` receiver, and no `ON_START` refresh.
- If the app remains resumed on the Today tab (or Calendar) across midnight, the header, traditional date, festival list, today ring, "Today" strip and "Go to today"/month auto-advance logic all continue to treat yesterday as today indefinitely.
- Changing the device date or timezone while the app is in the foreground has the same effect until it is paused and resumed. `LocalDate.now()` follows the device default timezone rather than the dataset's `Asia/Kolkata`; the dataset timezone is copied into `metadata` but never exposed through `DatasetInfo` or used for "today". At a minimum this should be a documented/tested choice, especially because sunrise times are labelled IST.

**Reproduction scenario:**

1. Set the device clock to 23:59 on 2026-12-31, open the Today tab, and leave the app in the foreground past midnight (or use `adb shell date`/emulator extended controls).
2. At 00:01 on 2027-01-01 the Today hero still shows 31 December 2026, its festivals and panchang; Calendar's today ring remains on 31 December. Only pressing Home and reopening (which triggers `ON_RESUME`) changes the date.
3. Change the emulator timezone/date while the app is foregrounded; the displayed today does not change. When the device timezone is not IST, `LocalDate.now()` can disagree with the IST-based dataset while all times remain labelled IST.

**Suggested fix:**

- Move date observation into a lifecycle-aware flow (`callbackFlow`/`repeatOnLifecycle(STARTED)`) that emits immediately and schedules a delay to the next local midnight, then re-emits; reschedule on each emission and on timezone/date-change broadcasts while started.
- Register a `BroadcastReceiver` for `ACTION_DATE_CHANGED`, `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED` for the started lifetime, or inject a `Clock`/`ZoneId` provider that the ViewModel can refresh from both the ticker and resume.
- Decide explicitly whether "today" means the device's civil date or `Asia/Kolkata` (the contract's timezone); if device-local, document that sunrise/panchang are still IST and make the label unambiguous. Add clock/timezone tests.

---

### STATE-08 — `refreshToday()` auto-month logic fails on multi-day gaps and hijacks previous-month browsing on the 1st

**Severity:** Medium  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:247-252`; `android/app/src/main/java/com/bharatcalendar/MainActivity.kt:26-34`; `android/app/src/main/java/com/bharatcalendar/ui/IndiaCalendarApp.kt:137-151`.

**What is wrong:**

```kotlin
fun refreshToday() {
    _today.value = LocalDate.now()
    if (_month.value == _today.value.minusDays(1).let(YearMonth::from)) {
        _month.value = YearMonth.from(_today.value)
    }
}
```

The condition compares the currently displayed month with the month of **yesterday relative to the new today**, not with the month the user was viewing before. That produces two opposite bugs:

- **Multi-day gap fails to follow:** if the user was on the current month before backgrounding and the date jumps across a month boundary by two or more days, the old month is not "yesterday's month", so the displayed month does not advance. The Today strip/hero move to the new date, but the grid remains on the old month, so today's ring is not visible even though the user was following today before the pause.
- **First-of-month hijack:** on the 1st of any month, "yesterday's month" is the previous month. If the user deliberately navigates to the previous month to inspect it and then resumes the activity for any reason (return from the share sheet, Home then reopen, permission dialog, etc.), `refreshToday()` sees `_month == previousMonth` and forces `_month` to the current month, throwing away their chosen view.
- Any backward clock/timezone jump or multi-day jump has similar undefined behaviour.

**Reproduction scenario:**

- **A (multi-day gap):** on 30 December 2026 view Calendar (current month). Press Home; advance the device date to 2 January 2027; reopen. `today = 2027-01-02`, `today.minusDays(1) = 2027-01-01` → month `2027-01`; `_month` is still `2026-12`, so it stays on December 2026. The Today strip shows 2 January but no today ring is visible in the grid.
- **B (first-of-month hijack):** on 1 January 2027, use Previous to view December 2026. Open a day → Share → press Back to return to the app (triggers `ON_RESUME` and `refreshToday()`). `_month == 2026-12 == YearMonth(2026-12-31)`, so the month jumps to January 2027 and the user loses the December view. The same happens if they just press Home and reopen on the 1st.

**Suggested fix:**

- Do not auto-advance the month on every resume. If auto-advance is desired, track a `followingToday` boolean: set true by initial load and `goToToday()`, false on manual month navigation/month picker/opening from Festivals. On resume, advance only if `followingToday` and the displayed month equals the old today's month (keep the previous today value before overwriting it).
- Even simpler: update only `_today` on resume and leave `_month` untouched; the existing "Go to today" button remains the explicit way to jump. Update the today ring wherever it falls.
- Add unit tests for: overnight month boundary, two-day gap across month boundary, returning from share on the 1st while viewing the previous month, and timezone rollback.

---

### STATE-09 — Missing days render as empty grid cells that open an incomplete day page; sharing/favouriting are still enabled

**Severity:** Medium  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/components/MonthGrid.kt:174-186`; `android/app/src/main/java/com/bharatcalendar/ui/components/DayCell.kt:93-106`, `:171-193`; `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:201-219`, `:254-256`; `android/app/src/main/java/com/bharatcalendar/ui/screens/DayDetailSheet.kt:78-88`, `:133-163`, `:187-214`, `:242-271`.

**What is wrong:**

- `MonthGrid` iterates every calendar date in the month and always creates a clickable `DayCell`, regardless of whether `daysByEpoch[epochDay]` exists. A missing `DayEntity` produces an empty sublabel, no festival, and the generic `dayCellDescription` (which omits any "data unavailable" phrase).
- `CalendarViewModel.openDay(date)` accepts any `LocalDate`. `dayDetail`'s `flatMapLatest` observes the day and emits `DayDetails(day = null, festivals = ...)`; the combine treats any non-null `DayDetails` as valid, so `DayDetailUiState(day = null, ...)` is emitted. (`dayDetail` initial null is only for no date selected.)
- `DayDetailSheet` then renders a page for a date it knows nothing about: Gregorian date/weekday header, no "Traditional date" block, no Panchang/time rows (they are silently omitted because `PrintValueRow` returns on null), "No festivals on this day" if there are none, "Data status: Unknown", and still-active **Share**, **Add to favourite**, and **View month** buttons. Share produces a date + app title string with no data.
- A month with *some* missing rows still draws a full grid; `MonthEraAndStats` is shown whenever `days.isNotEmpty()`, and "Key dates" / counts only reflect loaded rows. Only a month with **zero** rows reaches the empty state, so a fully uncovered month (STATE-02/05) is caught by the empty card; the clickable-empty-cell bug appears when at least one row exists but others are missing (partial DB, a partially covered future dataset, or a festival whose day row is absent).
- `dayDetail` queries festivals independently of the day row, so a partially deleted DB can show a page with festivals for a day whose `DayEntity` is missing — or with nothing at all. Festivals rows are not deleted when a `day` row is removed.

**Reproduction scenario:**

1. Create a missing day using STATE-04 (delete one `day` row while keeping metadata and festival rows): for a day with no festivals, tap its blank-looking grid cell; for a day with festivals, either tap the cell or open the festival from the Festivals tab (`onOpenFestival` derives the date from `festival.epochDay` and calls `openDay`).
2. A blank-looking cell still responds to tap and opens "Day details" for that date. The page has a heading/weekday but no traditional date, no panchang, no timings, "Data status: Unknown"; Share is enabled and shares only the date plus app name.
3. A completely uncovered month does show the empty-state card (not cells); the bug is specifically that a partially populated month is presented as a normal full month. `showEmpty` only tests `days.isEmpty()`, not expected count.

**Suggested fix:**

- Compute `hasData = daysByEpoch.containsKey(epochDay)` and pass it to `DayCell`; disable click/ripple for missing days and give them a "Data unavailable for this date" content description plus a visible muted marker. Alternatively, if a month is not fully populated, show a data-integrity error rather than a clickable partial grid.
- Make `openDay` reject dates known to be outside coverage or without a row, or have `DayDetailSheet` render an explicit "No calendar data for this date" empty state and hide/disable Share and favourite until `day != null`. Favouriting a non-existent day is not meaningful.
- Derive `showEmpty` from expected month length vs loaded rows, not just `days.isEmpty()`; do the same consistency check for the month's `festivalsByDay`.
- Add a repository test returning `DayDetails(null, emptyList())` and a Compose test asserting the explicit empty state and disabled actions.

---

### STATE-10 — "Cultural" filter is implemented as "not a public holiday" and misclassifies festivals

**Severity:** Medium  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:36-40`, `:168-184` (specifically `:177-182`); `android/app/src/main/java/com/bharatcalendar/ui/screens/FestivalsScreen.kt:226-274`; seed `content/*/calendar-2027.json`.

**What is wrong:**

- `FestivalFilter` has `ALL`, `HOLIDAYS`, `CULTURAL`. The predicate for `CULTURAL` is `!festival.isPublicHoliday`. The dataset also carries an explicit `category` (`religious`, `national`, `cultural`, `harvest`, `observance` per contract), but the filter never reads it.
- Consequently every non-holiday observance — overwhelmingly religious — appears under "Cultural", while cultural festivals that are public holidays are excluded from Cultural and appear only under Holidays/All. This contradicts the visible label and the contract's category vocabulary.
- Applying a query before the filter (`:171-183`) does not change the semantics; it only intersects names with the wrong category set. The empty-state "Clear search" action also leaves the filter active, so when both are set the user has to clear two controls to get back to the full list (lower impact; with the bundled data clearing the query alone yields the filter's non-empty set).

**Reproduction scenario:**

- Malayalam → Festivals → Cultural. The result set is 8 items: Makaravilakku (category `religious`), Karkidaka Vavu (`religious`), Chingam 1 (`cultural`), Ashtami Rohini (`religious`), Krishna Janmashtami (`religious`), Kerala Vinayaka Chaturthi (`religious`), Guruvayur Ekadasi (`religious`), Mandala Pooja (`religious`). First Onam and Thiruvonam are category `cultural` and public holidays, so they are **missing** from Cultural.
- Gujarati → Cultural includes Vasant Panchami, Holika Dahan, Chaitra Navratri begins, Ganesh Chaturthi, Shardiya Navratri begins, Durga Ashtami, Vagh Baras, Dhanteras, Kali Chaudas, Labh Pancham and Dev Diwali (religious), plus Vasi Uttarayan (cultural, non-holiday), while Uttarayan, Holi/Dhuleti and Bestu Varas (cultural, public holidays) are excluded.
- (Verified with read-only Python over both bundled seed files.)

**Suggested fix:**

- Either filter by category explicitly (`festival.category == "cultural"`, optionally also `harvest` if that is the intended grouping), or, if the intended tab is "all non-holiday observances", rename the enum/label/copy from "Cultural" to "Other observances"/"Non-holiday" and make the semantics explicit in tests. Do not leave a label/data mismatch.
- Ensure empty-state actions can clear whichever constraints are active (clear query, then filter, or a single "Clear filters" action when both are set).
- Add parameterized tests for each filter on both flavour datasets with expected festival IDs.

---

### STATE-11 — Settings/favourites writes are uncaught; low storage or DataStore corruption can crash the app

**Severity:** Medium  
**Files:** `android/app/src/main/java/com/bharatcalendar/data/SettingsRepository.kt:20-22`, `:34-48`, `:50-68`; `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:270-285`.

**What is wrong:**

- `preferencesDataStore(name = "calendar_settings")` is created without a `corruptionHandler`. The read flow catches `IOException` and emits `emptyPreferences()` (`SettingsRepository.kt:34-37`), so a corrupt preferences file is silently shown as defaults. However the next `edit` (`setLanguageMode`, `setThemeMode`, `setTextSize`, `toggleFavorite`) runs through the same DataStore and can throw `CorruptionException` (an `IOException`) or `IOException` on low storage.
- Every write is launched as `viewModelScope.launch { settingsRepository.X(...) }` with no `try`/`catch`, and `SettingsRepository` returns `Unit` with no error channel. An exception in `viewModelScope` (SupervisorJob + Main.immediate, no handler) reaches the uncaught exception handler and kills the process. Tapping a setting or star during a full-disk condition, or after a corrupted preferences file, crashes the app.
- There is no failure feedback or retry for a setting/favourite that fails to persist; the UI may appear to change only when the DataStore flow updates, so a failed write leaves the old value with no explanation.

**Reproduction scenario:**

- Fill the device/data partition (or simulate an `IOException` in a DataStore `edit` via a fault-injecting test/fake), open Settings, choose Dark, or open a day and tap the star. The coroutine throws; the app crashes rather than keeping the old setting and showing a message.
- Truncate `files/datastore/calendar_settings.preferences_pb` (debuggable build/test). Launch with saved defaults; tap any choice or star → `edit` fails; crash.

**Suggested fix:**

- Supply `corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }` to `preferencesDataStore` so a corrupt store can be replaced and subsequent edits work.
- Make write methods return a `Result` or emit a one-shot error event; wrap each `viewModelScope.launch` body in `runCatching` and surface a localized non-blocking error/snackbar. Never let a persistence failure escape the ViewModel scope.
- Consider writing `Preference` updates atomically as now, and add tests for `IOException` and corruption recovery.

---

## Low

### STATE-12 — Saved appearance/language/text size/favourite state flashes defaults before DataStore loads

**Severity:** Low  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:80-85`, `:201-214`; `android/app/src/main/java/com/bharatcalendar/ui/IndiaCalendarApp.kt:50-71`; `android/app/src/main/java/com/bharatcalendar/model/AppSettings.kt:41-47`.

**What is wrong:**

- `settings = settingsRepository.settings.stateIn(viewModelScope, WhileSubscribed(5_000), initialValue = AppSettings())`. `AppSettings()` defaults to `NATIVE`, `SYSTEM`, `NORMAL`, empty favourites. Compose renders the first frame with these defaults and only later applies the persisted values.
- With system light + saved Dark, the app briefly renders light (and the XML window background is light for a system-light device regardless of the app's saved Dark, so the splash/window also flashes light before Compose applies dark). Saved English/Gujarati/etc. flashes native copy; Extra large flashes normal size; a day's star flashes unfilled.
- If the user taps the star before settings have loaded, `dayDetail.isFavorite` is false while `toggleFavorite` computes from the actual persisted set, so a tap intended to "add" can remove an already-stored favourite in that narrow cold-start window.
- DataStore read is fast in normal conditions, so this is usually a one-frame flash; it is more visible on slow storage or cold start.

**Reproduction scenario:**

1. Set Theme = Dark, Language = English, Text size = Extra large, favourite a day. Force-stop the app; set system theme to Light.
2. Cold-launch. Observe native/light/normal first frame, then switch to English/Dark/Extra large after DataStore emits; the window/splash background is light until Compose draws dark.

**Suggested fix:**

- Expose `settings: StateFlow<AppSettings?>` (or a `loading` flag) with initial `null`, and withhold the main UI/splash until the first DataStore emission. Alternatively perform a first read before `setContent`, or use a launch/splash theme that matches the saved theme (app-selected Dark cannot be known by resources, so gating is simpler).
- Gate the favourite toggle and star enabled state on loaded settings; compute `isFavorite` only after the first real settings emission.

---

### STATE-13 — Search normalization is trim-only; ZWNJ variants and repeated spaces miss valid festivals

**Severity:** Low  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/CalendarViewModel.kt:168-176`; `android/app/src/main/java/com/bharatcalendar/ui/screens/FestivalsScreen.kt:78-79`, `:164-224`; seed `content/malayalam/calendar-2027.json`.

**What is wrong:**

- The query is only `trim()`ed before `contains(..., ignoreCase = true)` against `nameNative` and `nameEnglish`. There is no Unicode normalization, zero-width-joiner handling, or internal-whitespace collapsing.
- The Malayalam Bakrid festival's native name is `ബക്‌റീദ്` and contains a ZWNJ (`U+200C`) between `ക്` and `റ`. Typing the visually equivalent `ബക്റീദ്` without the invisible joiner returns zero results. Typing "First  Onam" with two spaces also returns zero, even though "First Onam" matches.
- A whitespace-only query is `isNotBlank() == false` (so all festivals show and no "query" is considered active) while the clear (`×`) icon is shown because `query.isNotEmpty()` is true. This is inconsistent but harmless.
- Basics do work: empty query lists all 2027 festivals; leading/trailing spaces are trimmed; English search works while the UI is in native mode; native-script search works in any language mode; ASCII case is ignored; query + filter are both applied; the clear button empties the query. (See Verified-OK.)

**Reproduction scenario:**

- Malayalam → Festivals → type `ബക്റീദ്` (without ZWNJ, as it appears on screen) → "No festivals match this search"; typing `Bakrid` finds it. Typing `First  Onam` (two spaces) → 0 results; `First Onam` → 1 result. Typing only spaces shows the clear icon but lists every festival.

**Suggested fix:**

- Add a `normalizeForSearch` helper: `Normalizer.normalize(s, Form.NFC)`, strip `U+200C`/`U+200D` (for comparison only), collapse all whitespace runs to a single space, `trim()`, and lowercase with `Locale.ROOT`/`casefold`. Apply to both query and candidate names; treat a blank normalized query as empty. Use the same normalized check for `hasQuery`.
- Add unit tests for joiners, combining marks, case, leading/trailing/repeated whitespace, and empty/whitespace queries.

---

### STATE-14 — Gujarati Settings "Contents" row hardcodes Malayalam native copy

**Severity:** Low  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/screens/SettingsScreen.kt:292-298` (used at `:150-160`); `android/app/src/main/java/com/bharatcalendar/ui/copy/Copy.kt:311-454`.

**What is wrong:**

- `contentsCopy(info, strings)` builds `Copy(native = "${info.festivalCount} ഉത്സവങ്ങൾ · $dayCount ദിവസങ്ങൾ", english = ...)` with Malayalam words hardcoded. This function is shared by both flavours. In the Gujarati app's default NATIVE mode (and as the primary line in BILINGUAL mode), the dataset "Contents" row reads Malayalam "ഉത്സവങ്ങൾ · ദിവസങ്ങൾ" instead of Gujarati "તહેવારો · દિવસો".
- Other Settings rows are fine because they use `AppCopy`; this one bypasses it. `MILESTONE 1 · OFFLINE EDITION` at `:210` is also always English (may be an intentional brand tagline, but worth deciding).
- This is a locale/script correctness issue, not just a visual one: a Gujarati-only reader sees Malayalam text in the settings colophon.

**Reproduction scenario:**

- Open the Gujarati flavour with default native language → Settings → Dataset → "Contents". The row shows `93 ഉത്സവങ്ങൾ · 1096 ദിവസങ്ങൾ` (Malayalam words) alongside Gujarati labels. Switch to English → `93 festivals · 1096 days` (fine); Bilingual shows the Malayalam line as primary and English as secondary.

**Suggested fix:**

- Add weekend/contents copy per region to `AppCopy`, or compose it with `strings.formatIn(strings.copy.festivalsCount, false, info.festivalCount)` plus a regional `daysCount`/connector; e.g. build the native string from `copy.festivalsCount.native` and `copy.daysCount.native`. Do not hardcode script in a shared composable.
- Decide whether the "MILESTONE 1 · OFFLINE EDITION" tagline should be localized or intentionally English; add a Gujarati screenshot assertion for the Contents row.

---

### STATE-15 — Rapid double-tap on the Settings back arrow can pop more than one destination

**Severity:** Low  
**Files:** `android/app/src/main/java/com/bharatcalendar/ui/components/CalendarTopBar.kt:70-80`, `:121-135`; `android/app/src/main/java/com/bharatcalendar/ui/IndiaCalendarApp.kt:78-99`.

**What is wrong:**

- The top-bar back arrow calls `navController.popBackStack()` directly, with no guard that the Settings entry is still current and no debounce. The button is replaced by the normal masthead once `currentRoute` changes, but recomposition is asynchronous; two taps delivered before the next frame (or during main-thread jank) invoke `popBackStack()` twice. The first pops Settings; the second pops the underlying tab (for example Festivals), landing on Calendar or finishing the activity if Calendar was underneath.
- Bottom-tab navigation is better protected: `launchSingleTop = true`, a `route != currentRoute` guard, and `popUpTo(start)` with saved state prevent duplicate tab entries. The Settings icon is also `launchSingleTop = true`.
- System back and predictive back are handled by Navigation/Compose Dialog (manifest declares `android:enableOnBackInvokedCallback="true"`); this finding is only the custom top-bar arrow. Day-detail dismissal uses the same direct `onDismiss` callback from both the arrow and `Dialog.onDismissRequest`; rapid taps there set `_detailDate = null` idempotently, so they are safe.

**Reproduction scenario:**

1. Calendar → Festivals → Settings.
2. Double-tap the top-left back arrow quickly on a slow frame. Expected: one level back to Festivals. Actual possibility: the first pop leaves Settings and the second pops Festivals, leaving Calendar (or the launcher), skipping a level.

**Suggested fix:**

- Pop the Settings entry idempotently, e.g. `if (!navController.popBackStack(CalendarRoutes.SETTINGS, inclusive = true)) navController.popBackStack()`, or ignore taps when `currentRoute != SETTINGS` inside the handler (`if (isSettingsRoute) navController.popBackStack()`), and optionally add `Modifier.dropUnlessResumed`/an in-flight flag.
- Add a Compose UI test that performs two back-arrow clicks without waiting for idle and asserts the destination is Festivals.

---

## Verified-OK

These areas were checked and are sound, or are limitations of this static audit rather than defects.

- **v1.1.2 → v1.1.3 upgrade / Room v1→v2 question.** Checked git tags `gujarati-v1.1.2`, `gujarati-v1.1.3`, `malayalam-v1.1.2`, `malayalam-v1.1.3`: both pairs use `versionName 1.1.2`/`1.1.3`, `versionCode 4`/`5`, `CalendarDatabase version = 2` in both, the same `DATASET_ID` (`*-2027.2`) and identical seed blobs (`d09c880…` Gujarati, `75d440f…` Malayalam); `SettingsRepository` and the data layer are unchanged between the tags. **There is no v1→v2 migration on this upgrade and none is needed.** Favourites/settings live in `files/datastore/calendar_settings.preferences_pb` (not Room), keys unchanged since v1.0.0, so they survive both this update and the older destructive DB rebuild. The actual Room v1→v2 jump is v1.0.0 → v1.1.0; schema 1→2 adds the six day-segment columns (`rahukalamStart/End`, `gulikakalamStart/End`, `yamagandamStart/End`); no explicit migration exists, `fallbackToDestructiveMigration(dropAllTables = true)` drops the content DB, and `seedIfNeeded()` re-imports from the asset. That is safe **only because Room contains purely published content**; keep user data out of Room or add migrations if that changes.
- **Seeding concurrency and atomicity.** `CalendarSeeder.seedIfNeeded` serializes with a `Mutex`, caches after success, and writes `replaceCalendar` inside `database.withTransaction` (DAO method is also `@Transaction`). The `Application` warm-up and all ViewModel flows use the same repository/seeder, so concurrent first access does not double-seed; a failed transaction rolls back. Existing `datasetVersionChangeReimportsPublishedContentAtomically` covers the happy-path dataset-id replacement.
- **Lifecycle-aware collection / scopes.** All UI state is collected with `collectAsStateWithLifecycle` at the root; `stateIn` uses `viewModelScope` with `WhileSubscribed(5_000)`; settings writes use `viewModelScope`; the application warm-up uses `SupervisorJob() + Dispatchers.Default` and never touches UI. There are no `GlobalScope` leaks or uncaught-launch paths except the DataStore write failures in STATE-11.
- **Dataset coverage and calendar arithmetic.** Both seeds contain 1,096 contiguous days for 2026-01-01…2028-12-31, unique epoch days, 76/93 festivals with non-blank names, and 2028-02-29 (`16 Kumbham 1203` for Malayalam). `MonthGrid` uses `month.lengthOfMonth()` and Sunday-first leading blanks (`dayOfWeek.value % 7`), so leap February and year transitions render correctly when the data exists. `MonthYearPickerDialog` clamps its year to coverage years and safely coerces the initial year. (Failure paths at the bounds are STATE-02/05.)
- **Favourites/settings parsing and atomicity.** Unknown enum strings fall back to defaults (`AppLanguageMode.NATIVE`, `ThemeMode.SYSTEM`, `TextSizeOption.NORMAL`); malformed/old favourite entries are dropped by `mapNotNull { it.toLongOrNull() }`; `toggleFavorite` uses a single atomic `preferencesDataStore.edit` with a set toggle. Read errors are caught as `IOException` and defaulted. (Write failures/corruption recovery are STATE-11.)
- **Search basics.** Empty query lists all 2027 festivals (26 Malayalam / 31 Gujarati); leading/trailing whitespace is trimmed; English query works in native mode and native-script query works in any mode because both `nameNative` and `nameEnglish` are matched; ASCII case is ignored; query and filter are both applied; the clear (`×`) button is present with a localized content description and resets the query. Onam (`onam`/`ONAM`/`Onam`/`  onam  `) returns the two Malayalam Onam entries; Gujarati `દિવાળી` returns Diwali + Dev Diwali. Edge-case gaps are STATE-13; filter semantics are STATE-10.
- **Share text generation and launching.** `shareText` always yields non-blank text for a date (Gregorian date, optional traditional date, optional festival names, optional "Public holiday", always `— <appTitle>`), handles `day == null`, empty festivals and English vs native consistently, and includes all festivals. `sharePlainText` sends `ACTION_SEND`/`text/plain` without network/links, adds `NEW_TASK` only when the context is not an Activity, and swallows `ActivityNotFoundException` so the UI does not crash. (No user feedback on a failed launch is a deliberate trade-off; the text itself has no null/empty crash path.)
- **Security/privacy manifest.** The merged release manifest contains no `INTERNET` or other dangerous permissions; the only `<uses-permission>` is the AndroidX-generated signature `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. The only app component is `MainActivity`, exported solely for the `MAIN`/`LAUNCHER` filter and it reads no intent extras. AndroidX's `InitializationProvider` and `MultiInstanceInvalidationService` are not exported; `ProfileInstallReceiver` is exported with the signature/privileged `android.permission.DUMP` guard. There is no network code. `allowBackup=true` with `fullBackupContent`/`dataExtractionRules` includes only `calendar.db` and `datastore/`; favourites/settings are non-sensitive but are OS-cloud-backed. Note: because `calendar.db` is derived and re-creatable, excluding the DB from backup and restoring only DataStore would avoid any stale/incomplete DB restore (related to STATE-04).
- **Configuration changes on the happy path.** `MainActivity` has no `screenOrientation` lock, so rotation and multi-window are allowed; the ViewModel survives configuration changes, `rememberNavController` restores the tab/back stack, `showMonthPicker` is `rememberSaveable`, and the ViewModel-held `_detailDate` keeps the day page open across rotation. `ThemeMode.SYSTEM` uses `isSystemInDarkTheme()`, so a system dark-mode change recomposes/recreates with the right scheme; `CalendarTheme` multiplies the current `LocalDensity.fontScale` by the app text-size scale and recomputes cell measurement on density change. Process-death loss is STATE-06.
- **Navigation pattern on the happy path.** Three bottom destinations + Settings route; tab navigation uses `popUpTo(start) { saveState = true }`, `launchSingleTop`, `restoreState = true`; the Settings icon is idempotent; system back closes the Dialog/picker or pops Settings; predictive back is declared (`enableOnBackInvokedCallback="true"`, Navigation 2.9.5). The only back-stack edge found is the rapid top-bar back tap (STATE-15).
- **Loading/empty components on the happy path.** Initial `monthState`/`todayState`/`festivalsState` all start with `loading = true` and appropriate initial value; `CalendarSkeleton`/`TodaySkeleton`/`ListSkeleton` are static, accessible (live-region descriptions) and render before the first emission; `datasetInfo == null` shows a skeleton in Settings. Genuine empty months and genuine no-result queries have sensible cards and actions. The error path through these same components is what is broken in STATE-01.

## Suggested tests

The existing suite is **only** seed/contract tests (5 per flavour) and static screenshot renders (6 per flavour). `ScreenshotTest` passes hard-coded `2026-11-01` state directly to screens and never instantiates the ViewModel or NavHost, so none of the state-machine, back-stack, error, or date-edge issues above are covered. Add the following tests, prioritized by severity.

### P0 — would fail today and directly cover the Critical/High findings

1. **ViewModel happy + failure state machine (fake repository + `kotlinx-coroutines-test` + Turbine):**
   - Emit Loading→Content for month/today/festivals; assert `loading=false` and non-empty content.
   - Make `observeMonth`/`observeDay`/`observeAllFestivals` throw once, then succeed. Assert explicit error state (not empty, not `loading` forever); call `retry()` and assert content loads without recreating the ViewModel/collector. This catches STATE-01 and verifies the fix.
   - Make `datasetInfo()` throw once; assert Settings error state and that `retry()` reloads it (currently `Eagerly` never restarts).
   - Assert `ErrorCard` Retry is visible and GlobalErrorBanner has a working action (Compose test).
2. **Month-switch race:** fake repository delays `observeMonth(Jan 2027)`; request January from December; assert no `MonthUiState` with `month=2027-01` and December days; same for `todayState` when `_today` changes. Turbine with virtual time. Covers STATE-03.
3. **Bounds:** inject clock/coverage; from December 2028 call `nextMonth()` twice; assert clamped to 2028-12. From January 2026 call `previousMonth()` twice; assert 2026-01. While `datasetInfo` is delayed/null, assert `canGoNext/canGoPrevious` cannot be used to leave coverage. `showMonth(2029-01)` rejected/coerced. Covers STATE-05.
4. **Out-of-coverage today:** clock at 2025-12-31, 2026-01-01, 2028-12-31, 2029-01-01; assert initial month/effective anchor, Calendar empty-state CTA target, Today out-of-range state, and that `goToToday()` does not loop. Covers STATE-02.
5. **Database recovery:** Robolectric tests that (a) delete `metadata` rows while days remain, (b) delete a slice of `day` rows with metadata intact, (c) write garbage bytes to `calendar.db`; reopen and call `ensureSeeded()`; assert the DB is repaired/re-seeded and full coverage returns. Also validate a duplicate/gap seed is rejected. Covers STATE-04/09.
6. **Missing day UI:** repository returns `DayDetails(null, emptyList())`; Compose test opens that day; assert explicit "no data" state and disabled Share/favourite; tap a grid cell whose day is absent and assert it is disabled/marked. Covers STATE-09.

### P1 — state persistence, time and filters

7. **Process death / SavedStateHandle:** save March 2027, open 15 March, search "Onam", filter Holidays; recreate ViewModel from saved state (or use `StateRestorationTester` + "Don't keep activities" instrumentation); assert month, open day, query and filter restored; restoring an invalid/missing open day closes gracefully. Covers STATE-06.
8. **Date/time rollover:** fake clock/ticker at 23:59:59 → 00:00:01 while STARTED; assert `_today` updates without pause/resume. Multi-day gap (Dec 30 → Jan 2) and first-of-month previous-month browsing + ON_RESUME must not hijack the month; user-following-today should advance correctly. Covers STATE-07/08. Also test device timezone != IST and document expected behaviour.
9. **Filter semantics:** parameterized per flavour: assert `CULTURAL` returns only category `cultural` (or renamed semantics) and excludes non-holiday religious entries; holidays includes all `isPublicHoliday`; query+filter intersection; empty-state actions clear correct constraints. Covers STATE-10.
10. **Search normalization:** empty, whitespace-only, leading/trailing, repeated internal spaces, ASCII case, native-script case, English-in-native, native-in-English, ZWNJ variants (`ബക്റീദ്`), combining marks, and clear button. Assert counts and empty-state title/action. Covers STATE-13.
11. **Settings/favourites persistence and failures:** instrumented or Robolectric DataStore tests using a temp file: set each enum + favourite, recreate repository, assert values/favourite set; write unknown enum name and non-numeric favourite → defaults/drop; corrupt preferences file → app recovers to defaults and subsequent edit succeeds without crash; fault-injected `IOException` on edit → ViewModel emits error, old value remains, no uncaught exception. Covers STATE-11/12 (and cold-start defaults flash in a Compose test).
12. **Share text unit tests:** native vs English vs bilingual (document whether bilingual intentionally shares native only); day present/null; festivals empty/multiple; public holiday true by `day.isHoliday` vs only by festival; assert exact lines/separators and non-blank. `sharePlainText` with an Activity and non-Activity Context via Espresso Intents/ActivityScenario; assert `ACTION_SEND`, `text/plain`, `EXTRA_TEXT`, and no crash when no handler. Covers share and STATE-09's share guard.

### P2 — upgrade, lifecycle, navigation and UI

13. **Upgrade/migration instrumentation matrix:** install `v1.1.2` release → favourite a date, set Dark/English/Extra large → `adb install -r` `v1.1.3` → assert favourite + all settings intact and no DB wipe/re-seed needed (same dataset id/version). Also install `v1.0.0` → v1.1.3 → assert Room v1→v2 destructive fallback re-seeds and DataStore survives. Optionally a Room migration test using `schemas/.../1.json` and `2.json` to prove the missing-migration drop path. Dataset-id bump test (existing) + same-id content-changing test to document the re-seed contract. Covers the upgrade question and STATE-04 context.
14. **Navigation/back-stack Compose tests:** from Calendar → Today → Festivals → Settings; back returns to Festivals; double-tap Settings icon only one entry; double-tap top-bar back only pops Settings (do two `performClick()` without idle or use a janky fake); tab state restored (Today scroll, Festival query survives tab switches); `onOpenMonth` from Festivals lands Calendar with the chosen month; `onViewMonth` from day detail from both Calendar and Festivals; system back/ predictive back closes dialog, picker, Settings in order. Covers STATE-15 and verifies the happy navigation pattern.
15. **Rotation/config/multi-window/font-scale tests:** rotate while Calendar at March 2027, while month picker open, and while day dialog open; assert month/picker/dialog preserved. Toggle system dark mode with app `SYSTEM` and with app `LIGHT`/`DARK` overrides; change system font scale to 2.0 with app Extra large; run in split-screen/smallest width; capture screenshots and assert no clipped/overlapping critical labels. State survives via ViewModel; process death is separate test 7.
16. **Manifest/security/backup regression check (CI):** parse merged release manifest for absence of `INTERNET` and other dangerous permissions, expected exported components, `allowBackup` policy; assert backup rules contain only intended DataStore path (and decide whether to exclude derived `calendar.db`). No device needed.
17. **Seed integrity negative tests:** mutated in-memory DTOs with duplicate epochDay + gap, mismatched `date` vs `epochDay`, missing festival day, duplicate festival id, bad sourceId, wrong `festivalCount`, wrong region/datasetId/schemaVersion; assert each is rejected before writing. Covers STATE-04 validation gap.

### Manual/emulator checks not replaceable by the current suite

- Put the device in Airplane mode and change timezone to UTC / America/Los_Angeles while the app is foregrounded on Today; confirm date and IST-labelled times behave per the chosen contract.
- Background the app on 30 December, advance the emulator date past 1 January (multi-day), resume and check Calendar/Today.
- On the first of a month, browse the previous month, share a day and return; confirm the month does not jump.
- With the app open at 23:59:30 on Today, wait for midnight without touching the device.
- Fill storage to near-zero or use a debug DB fault injection; confirm failure is non-crashing and recoverable with Retry.
- On API 26–35 (the release was only exercised on API 36): predictive back, DataStore/backup paths, font scaling, and multi-window.
