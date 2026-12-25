# Accessibility & Internationalisation Audit — Bharat Calendar 2027 (v1.1.3)

- **Project:** `D:\Calendar` at commit `4fe4e00` (`release: Gujarati Calendar v1.1.3 device-tested edition`)
- **Audited:** 2026-12-25
- **Scope:** `android/app/src/main/java/com/bharatcalendar/ui/**`, `ui/copy/Copy.kt`, `ui/copy/AppStrings.kt`, `ui/copy/CopyText.kt`, `ui/theme/**`, `MainActivity.kt`, `MainViewModel.kt` (read only for error strings), `AndroidManifest.xml`, `res/**`, `src/malayalam/res/**`, `src/gujarati/res/**`, `android/app/build.gradle.kts`, `docs/ui-redesign-research.md`, `docs/ui-review/ui-design-notes.md`, `README.md`, `screenshots/*.png`, `docs/device-screenshots/*.png`, `content/*/calendar-2027.json`, and the three test sources.
- **Method:** full read of every file above; a WCAG 2.x contrast script (`D:\Calendar\.tmp\a11y-m3\contrast.py`, scratch only, not part of the app); pixel measurements on the shipped 1.0× screenshots; static inspection of Compose 1.9.4 / Material3 1.4.0 bytecode for touch-target and merge semantics; dataset counts via Python.
- **Read-only:** no source file was modified and no Gradle task was run. The only project file written is this report.
- **Limits of this audit:** there was no live TalkBack / Switch Access / keyboard session and no emulator capture at font scale > 1.0. Screen-reader findings are derived from Compose semantics as written; font-scale findings are calculated from the `sp` values, the `Density` override and measured baseline glyph widths. The shipped `*-large-text.png` screenshots are **not** a 2.0× capture and are stale against the current `DayCell` (see A11Y-32).

---

## Summary

The palette, the print-editorial typography and the core "merged day cell" design are a solid foundation. All ordinary text roles pass WCAG AA in both themes (measured below), Material icon buttons, pickers and settings rows are 48 dp+, the day grid merges each cell into one labelled button, loading and global-error surfaces have live regions, and the manifest is clean for an offline app.

The implementation does **not** currently meet its own accessibility contract (`docs/ui-redesign-research.md` §6.4/§7.2, `docs/ui-review/ui-design-notes.md` §6). The three most serious gaps are:

1. **Large text loses content.** At the app's own **Extra large** setting the month grid stops drawing every festival name, special-tithi label and nakshatra (`showTertiary = fontScale < 1.3f`); the shipped large-text screenshot shows 21 Nov 2026 (Guruvayoor Ekadashi, non-holiday) as a completely ordinary cell. At system **200 %** the two-digit day numerals and Gujarati sub-labels are wider than the cell and are clipped/ellipsized; month title, top-bar eyebrow, hero month and several headers truncate. Nothing was tested above app 1.3× at system 1.0×.
2. **The Festivals filters and search are not operable by screen reader / Switch Access with state or names.** The three filter tabs use `clickable(role = Tab)` with **no `selected` semantics** and no group; they are only **32 dp** tall; the `BasicTextField` has **no accessible name** (the decorative search icon is `null`, the only text is a placeholder that disappears on input).
3. **Internationalisation is incomplete in every non-native mode.** Gujarati Settings renders a hard-coded **Malayalam** "Contents" row; English-mode "Key dates" mixes native festival names; bilingual mode silently drops the English secondary on the whole Today/day page, month grid, section bands and every content description; English plurals produce "1 holidays / 1 festivals"; 48 Gujarati and 12 Malayalam 2026/2028 festival descriptions have no native text and are shown in English inside native mode.

### Finding count

| Severity | Count | IDs |
|---|---|---|
| Critical | 2 | A11Y-01 … A11Y-02 |
| High | 6 | A11Y-03 … A11Y-08 |
| Medium | 12 | A11Y-09 … A11Y-20 |
| Low | 13 | A11Y-21 … A11Y-33 |
| **Total** | **33** | |

*Severity: **Critical** = blocks or removes core content for a whole user group / hard WCAG A-AA failure; **High** = significant barrier or clearly wrong output in a primary flow, fix before release; **Medium** = notable violation or incomplete behaviour with a workaround; **Low** = polish, exemptions, latent inconsistency or evidence/QA gap.*

### Fix order (highest value first)

| Order | IDs | Why first |
|---|---|---|
| P0 | A11Y-01, A11Y-02 | Core calendar content is clipped or removed for the low-vision users the text-size option exists for. Both are visible in the month view. |
| P1 | A11Y-03, A11Y-04, A11Y-05 | Makes the Festivals screen usable by TalkBack / Switch Access / motor-impaired users. All three are small, local changes in `FestivalsScreen.kt`. |
| P1 | A11Y-06, A11Y-07, A11Y-08 | Fixes mixed-script output and makes bilingual mode actually bilingual; closes the 200 % truncation set. |
| P2 | A11Y-09, A11Y-10, A11Y-14, A11Y-15, A11Y-16, A11Y-17 | Headings, panchang row merging, holiday non-colour cue, live results, native-description fallback, error announcement/localisation. |
| P3 | A11Y-11 … A11Y-13, A11Y-18 … A11Y-33 | Plurals, locale formatting, discoverability, polish, docs/tests. |

### What is solid (details in "Verified-OK")

- Body/secondary/primary/selected/masthead/error text contrast passes 4.5:1 in both themes for both flavours; `readableOn` adapts gold/saffron and ochre into compliant text colours; dark mode's deep-maroon masthead with cream ink (12.37:1) is correct.
- Every decorative `Icon` is `contentDescription = null`; every icon-only control has a localised description; day cells merge into one node carrying date, traditional date, today, holiday and all festival names plus `selected`; bottom tabs and settings radios expose `selected` with correct roles.
- No permissions, one exported launcher activity, backup rules match the real `calendar.db` and `datastore/` preference file; static skeletons; no custom/infinite animation; respects system dark mode.

> **Note on "Verified-OK" vs docs:** the existing design notes claim headings on month title/section bands/day sheet, a text badge for every holiday, ≥48 dp for every control, 1.30× app text "does not clip", and a contrast table that predates the current palette. None of those claims survive inspection; see A11Y-09, A11Y-14, A11Y-32 and the contrast table.

---

## Critical

### A11Y-01 · Critical — Two-digit day numerals and Gujarati sub-labels do not fit at large font scale

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/components/DayCell.kt:198–230` (numeral `30.sp`, `lineHeight 32.sp`, `maxLines = 1`, `overflow = TextOverflow.Clip`; sub-label `15.sp`, `maxLines = 1`, `Ellipsis`), `DayCell.kt:113–117` (cell width formula), `MonthGrid.kt:159–200` (seven equal columns, 0.6 dp rules), `ui/theme/CalendarTheme.kt:105–108` + `model/AppSettings.kt:30–33` (effective `fontScale = system × 1.30 max`).
- **What is wrong:** The Gregorian numeral is single-line, centre-aligned and hard-clipped inside a cell whose inner width is only **38.7 dp / 44.4 dp / 51.7 dp** at 320 / 360 / 411 dp screen widths. Two-digit numerals render at ≈**1.04 × font size**; at system font scale 2.0× a 30 sp numeral needs ≈**62 dp**, at 2.0× plus app Extra large (effective 2.60×) ≈**81 dp**. It therefore clips on both sides on every common phone width. The 360 dp case already fails at ≈1.5×; 320 dp fails at ≈1.25× (so even the app's own 1.30× option clips there). Vertical growth does not help because the constraint is horizontal.
  The 15 sp sub-label has the same defect with `Ellipsis`: Gujarati paksha+day strings such as "વદ 14" / "સુદ 15" measure ≈35 dp at 1.0×, i.e. ≈70 dp at 2.0×, against 51.7 dp inner width at 411 dp — every such sub-label is truncated at 200 %. Malayalam two-digit solar days (≈30 dp at 2.0×) survive only on ≥360 dp.
- **Evidence (quantified):**
  - From `screenshots/malayalam-calendar-light.png` (current 1.0× render, 411 dp @ xxhdpi): two-digit "30" spans 93–94 px = **31.1–31.3 dp** at 30 sp (≈1.04 em); "16" and "23" are the same width.
  - Cell inner width = `((screenWidthDp − 21.2) / 7) − 4`: 320 dp → 38.7 dp; 360 dp → 44.4 dp; 411 dp → 51.7 dp. Fit threshold for a 2-digit numeral: **1.24× @ 320 dp, 1.42× @ 360 dp, 1.66× @ 411 dp**.
  - From `screenshots/gujarati-calendar-light.png`: "વદ 14" (15 sp) occupies ≈105 px = 35 dp at 1.0×; at 2.0× ≈70 dp > 51.7 dp.
  - No test exercises system `fontScale > 1.0`: `ScreenshotTest.kt:184–211` renders only `TextSizeOption.EXTRA_LARGE` at default system scale (`@Config(qualifiers = "w411dp-h891dp-xxhdpi")`, line 62); there is no day-page or 2.0× capture.
  - **Not device-captured at 2.0×** — this is a layout arithmetic result, not a TalkBack observation.
- **Suggested fix:**
  - Fit the numeral to the measured cell: use Compose text auto-size (or `BoxWithConstraints` + `rememberTextMeasurer`, as already done for the tertiary line) to scale 30 sp down to a readable floor (≈22–24 sp) so two digits always fit; never clip.
  - Better, when effective font scale ≥ ~1.5×, switch the month view to the "month index"/agenda fallback the research already specifies (`docs/ui-redesign-research.md:210, 479–480`), or allow the numeral to sit above a stacked sub-label, and allow sub-labels to wrap to 2 lines instead of ellipsizing.
  - Add a screenshot/semantics matrix at effective 1.0 / 1.15 / 1.3 / 1.6 / 2.0 / 2.6 × widths 320 / 360 / 411 dp for both flavours and both themes (the completed output of `docs/ui-redesign-research.md:479`), asserting no clipped glyphs.

### A11Y-02 · Critical — App "Extra large" removes all festival, special-tithi and nakshatra text from the month grid

- **Where:** `ui/components/DayCell.kt:69` (`val showTertiary = density.fontScale < 1.3f`), gating the third line at `DayCell.kt:232–248` and the fourth line at `249–259`; `DayCell.kt:141–169` computes the content that is then not drawn; `MonthGrid.kt:60`.
- **What is wrong:** `showTertiary` is evaluated on **effective** font scale (`system × TextSizeOption.scale`). It is `false` at:
  - app **Extra large** 1.30 × system 1.0 (the shipped large-text setting),
  - app Normal × system ≥1.30,
  - app Large 1.15 × system ≥1.13.
  At that point the cell draws only the numeral and traditional sub-label. For a non-holiday festival day nothing at all marks the cell (no dot, square, underline or label); for a public holiday only the 1.11:1 / 1.17:1 wash remains. The information still exists in the TalkBack description and on the day page, but a sighted low-vision user browsing the month can no longer see that a festival exists. This is content removal, not reflow — the opposite of the intended "hide only when it cannot fit, keep a marker + spoken description + legend" contract (`docs/ui-redesign-research.md:210`).
- **Evidence:**
  - `screenshots/malayalam-calendar-light.png` (default) vs `screenshots/malayalam-calendar-large-text.png`: default shows **8 Nov ദീപാവലി** (wrapped over two lines), **21 Nov ഗുരുവായൂർ ഏകാദശി** (red, two lines + nakshatra "ചോതി" on 8 Nov), and nakshatra names in every ordinary cell. The large-text screenshot shows none of these; **21 Nov (a non-holiday festival) is visually identical to 22 Nov**.
  - `screenshots/gujarati-calendar-light.png` vs `screenshots/gujarati-calendar-large-text.png`: default shows **8 Nov વાઘ બારસ**, **9 Nov દિવાળી**, **10 Nov બેસતું વર્ષ**, **11 Nov ભાઈ બીજ**, **14 Nov લાભ પંચમી**, **23 Nov દેવ દિવાળી**, etc.; the large-text screenshot hides every name. Cells 9–11 keep only the very faint pink wash.
  - `showTertiary` at `DayCell.kt:69` is still the current gate; the screenshots are stale in other respects (A11Y-32) but the current branch still skips both `Text` blocks for `fontScale ≥ 1.3f`.
  - At the shipped Extra-large setting on a 411 dp screen there is room for at least a marker/nakshatra; the app chooses none.
- **Suggested fix:**
  - Never drop the only non-colour festival cue. At ≥1.3× render a compact marker (e.g. the 6×6 dp red square already used by the legend, or a red bullet before the sub-label) plus, at ≥1.6×, an agenda/"key dates" section directly under the grid listing date + festival; update the legend so the marker is explained.
  - Alternatively let the third line wrap and let the row grow (rows already auto-height via `IntrinsicSize.Min`), only hiding nakshatra (the least important line) when needed.
  - Keep the spoken description as is (it already carries festivals) and add a test asserting every festival/holiday has either visible text or a marked cue at each font scale.

---

## High

### A11Y-03 · High — Festival filter tabs never expose which filter is selected

- **Where:** `ui/screens/FestivalsScreen.kt:235–267` (selected state used only for colour/weight/underline at `240–264`); `clickable(role = Role.Tab, onClick = …)` at `244–247`; container `Row` at `235–238` has no `selectableGroup()`. Compare the correct pattern in `ui/components/CalendarBottomBar.kt:99–105`.
- **What is wrong:** `Modifier.clickable` sets `onClick` and `role`, but not `selected`. The active filter is communicated only visually (red vs ink, SemiBold vs Normal, 2 dp vs 0.6 dp underline). TalkBack and Switch Access hear "All, tab", "Holidays, tab", "Cultural, tab" with no selected/checked state on any of them; there is also no group so no "tab 1 of 3". A blind user cannot tell whether they are filtering to Holidays or Cultural, nor confirm that tapping changed the filter.
- **Evidence:** `FestivalsScreen.kt` contains no `selected =` / `stateDescription` / `selectable` call; only `isSelected` styling and the label painter. `CalendarBottomBar` by contrast uses `selectable(selected = …, role = Role.Tab)` and is announced correctly. The research contract requires selected/checked states (`docs/ui-redesign-research.md:461`) and a ruled three-cell segmented control (`docs/ui-redesign-research.md:297`); the implementation is three bare `clickable` columns with no state semantics.
- **Suggested fix:**
  - Wrap the row in `Modifier.selectableGroup()` (or use `Modifier.selectableGroup()` on the parent `Column`), replace `.clickable(role = Role.Tab, …)` with `.selectable(selected = isSelected, role = Role.Tab, onClick = { onFilterChange(filter) }, interactionSource = …, indication = LocalIndication.current)`.
  - Optionally add `stateDescription = if (isSelected) selectedLabel else null` only if TalkBack double-speaks; `selectable` alone should produce "Holidays, tab, selected".
  - Add a Compose UI test: click "Holidays" → `assertIsSelected()` on that tab and `assertIsNotSelected()` on the others.

### A11Y-04 · High — Filter tabs are 32 dp tall, touching each other, inside the system back-gesture zone

- **Where:** `ui/screens/FestivalsScreen.kt:241–265` (Column: `clickable`, `padding(top = 8.dp)`, `Text` labelMedium lineHeight 17 sp, `Spacer(5.dp)`, `HorizontalDivider(2.dp)`), `FestivalsScreen.kt:235–237` (`spacedBy(0.dp)`), `FestivalsScreen.kt:87–91` (`padding(horizontal = 10.dp)`).
- **What is wrong:** The whole clickable area is `8 + 17 + 5 + 2 = 32 dp` tall at 1.0× (≈37 dp at app Extra large 1.3×) — well below Android's 48 dp minimum. There is no bottom padding and no minimum height; because this is a plain `clickable` (not an M3 component) no `minimumInteractiveComponentSize()` is applied. The three tabs abut with 0 dp gap (only their underline differs), so a tap aimed at "Cultural" can land on "Holidays" (filter changes the list immediately, no undo). They also start 10 dp from the screen edge, inside the gesture-navigation Back inset (~18–24 dp).
- **Evidence:** Code arithmetic above; screenshots `malayalam-festivals-light.png` / `gujarati-festivals-light.png` show the tab strip visibly much shorter than the 58 dp bottom nav. `docs/ui-review/ui-design-notes.md:215` claims 48 dp for every control but the filter tabs are not an M3 component and have no `heightIn`.
- **Suggested fix:**
  - `.heightIn(min = 48.dp)` on each tab's `selectable` (ideally 48–56 dp with `vertical = 12.dp` padding), keep the underline inside it as a bottom indicator; add `Arrangement.spacedBy(8.dp)` or switch to three M3 `SegmentedButton`s / `FilterChip`s which enforce 48 dp.
  - Keep ≥16–24 dp horizontal page inset for the tab row so the first/last tab do not start inside the edge back-gesture area; or use `WindowInsets.systemGestures` horizontal padding on gesture-nav devices.
  - Verify with Accessibility Scanner / Layout Inspector (`minimum touch target`).

### A11Y-05 · High — Festival search field has no accessible name

- **Where:** `ui/screens/FestivalsScreen.kt:174–224`: decorative `Search` icon has `contentDescription = null` (`178–183`), `BasicTextField` (`185–203`) has no `semantics`/`contentDescription`/`label`; the only text is a placeholder `Text(strings.copy.searchFestivals)` inside `decorationBox` shown **only while `query.isEmpty()`** (`194–200`); clear `IconButton` (`204–216`) is present only when non-empty.
- **What is wrong:** A `BasicTextField` with only a `decorationBox` placeholder has no persistent accessible name or hint. Before typing, the icon is silent and the placeholder is a sibling text node, not the field's label; after the first character the placeholder is removed entirely. TalkBack/Switch Access users hear an unlabeled "Edit box, [query]" with no "Search festivals", and a user arriving on the screen has no way to know what the edit box searches. The `ImeAction.Search` (`192`) is also not handled (no `keyboardActions`), so the IME Search key does not perform a specific action.
- **Evidence:** No `Modifier.semantics`, `contentDescription`, `onClickLabel`, or `TextField` label in the block `174–224`; `Icons.Outlined.Search` is `null`. Placeholder text is conditional on `query.isEmpty()` (line 194). Material guidance for `BasicTextField` requires a separate label/semantics.
- **Suggested fix:**
  - Add `Modifier.semantics { contentDescription = strings.text(strings.copy.searchFestivals); }` to the `BasicTextField`, or use `TextField`/`OutlinedTextField` with `label = { Text(…) }`/`placeholder` (M3 keeps label semantics when the field is filled). Keep `Search` icon decorative.
  - Add `keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })`.
  - Add a test asserting `onNodeWithContentDescription("Search festivals")` exists and is editable.

### A11Y-06 · High — Gujarati Settings shows a hard-coded Malayalam "Contents" row

- **Where:** `ui/screens/SettingsScreen.kt:292–298` (`contentsCopy`), called at `152` and rendered at `160` (`PrintValueRow(strings.copy.datasetContents, strings.text(contents))`).
- **What is wrong:**
  ```kotlin
  native = "${info.festivalCount} ഉത്സവങ്ങൾ · $dayCount ദിവസങ്ങൾ"
  english = "${info.festivalCount} festivals · $dayCount days"
  ```
  `native` is Malayalam for **both** flavours. In the Gujarati flavour, native mode and bilingual mode display "76 ഉത്സവങ്ങൾ · 1096 ദിവസങ്ങൾ" (Malayalam script and words) inside an otherwise Gujarati Settings screen. English mode happens to pass because it selects `english`. The Gujarati copy catalogue already has the correct words at `Copy.kt:385` (`"%1$d તહેવારો"`) and `Copy.kt:415` (`"%1$d દિવસો"`), which are not used.
- **Evidence:** Code above; `SettingsScreen.kt` is flavour-agnostic (`contentsCopy(info, strings)` never reads `strings.copy.regionId`); `Copy.kt` has no `contents` entry in `AppCopy`; `DatasetInfo.festivalCount` = 76 (ML) / 93 (GU). The Settings screenshot ends above this row, so it was not exercised visually.
- **Suggested fix:**
  - Build the row from `Copy`/`AppStrings` instead of a hardcoded literal: e.g. add `contentsFormat` to both `AppCopy` instances (`"%1$d ഉത്സവങ്ങൾ · %2$d ദിവസങ്ങൾ"` / `"%1$d તહેવારો · %2$d દિવસો"`), or use `strings.formatIn` with `festivalsCount`/`daysCount` pairs; never hard-code regional script in a shared screen.
  - Add a screenshot/unit assertion for the Gujarati native and bilingual Settings "Contents" row.

### A11Y-07 · High — Bilingual mode drops the English secondary on most of the app and on every screen-reader string

- **Where:** `ui/copy/AppStrings.kt:34–45` (`text()` returns `native`, `secondary()` only returns English in bilingual); `ui/copy/CopyText.kt:41–63` is the **only** general renderer that calls `secondary()`, and `CalendarBottomBar.kt:137` is the only other call site. Every other place renders a `Copy` through `strings.text(...)` or raw `Text(...)`:
  - day page / Today almanac: `PrintAlmanac.kt:37` (section band), `72` (label), `78` (value), `108` (festival name), `132` (description), `140` (review note); `TodayScreen.kt:184–198`; `DayDetailSheet.kt:125`, `330`, `369`;
  - month header/era: `TodayStrip.kt:69` (TODAY label), `80` (festival in strip), `310` (month title), `320` (English month stays English); `CalendarScreen.kt:280`, `290`, `298`; `MonthGrid.kt:103–107`, `139–141`;
  - festival screen: `FestivalsScreen.kt:98`, `308`, `321`, `395` (names/descriptions use `CopyText` at 373, so those two are bilingual);
  - cells: `DayCell.kt:148`, `199`, `218`, `234`, `251`;
  - every contentDescription / onClickLabel / loading text: `DayCell.kt:171/186/191`, `CalendarTopBar.kt:77/130`, `TodayStrip.kt:60/143/293/301/330`, `DayDetailSheet.kt:86–88/120/145`, `MonthYearPickerDialog.kt:103/134`, `FestivalsScreen.kt:211/345`, `MonthGrid.kt:145`, `LoadingSkeletons.kt:65/117/154`, `ErrorStates.kt:83`, plus `AppStrings.dayCellDescription` (`251–278`) and `festivalRowDescription` (`280–288`).
- **What is wrong:** Choosing "മലയാളം + English" / "ગુજરાતી + English" only adds English to the handful of `CopyText`/bottom-bar labels. The Today page, the day detail page, all panchang/timing rows, festival names in PrintFestivalItem, section bands, the festival count and every spoken string remain native-only. For a user who chose bilingual because they read English better (or for TalkBack in English), there is no English in the day page at all; they must switch to full English mode. The screen-reader gap is worse than the visual one: `strings.text()` is used for every content description, so even where the visible page has both lines (e.g. bottom bar labels, festival index names via CopyText), TalkBack in bilingual mode announces **only the native line**.
- **Evidence:** Grep: only `CopyText.kt:41` and `CalendarBottomBar.kt:137` call `strings.secondary`. `PrintSectionTitle`, `PrintValueRow`, `PrintFestivalItem`, `PrintTimeCell` (label), `MonthEraAndStats` and all `contentDescription` assignments call `strings.text` directly. `AppStrings.secondary` returns `null` outside `BILINGUAL`, and `text()` is identical for `NATIVE` and `BILINGUAL` (`34–37`).
- **Suggested fix:**
  - Route every `Copy` display through `CopyText` or an explicit `secondary` line, especially `PrintSectionTitle`, `PrintValueRow`, `PrintFestivalItem`, `TodayHero`, `MonthEraAndStats`, `MonthGrid` heading/banner, `DayCell`, `HolidayBadge`, `TodayStrip`, and the day-detail header.
  - For bilingual spoken output either (a) use `AppStrings.compact()`/`"$primary, $secondary"` for contentDescription and action labels, or (b) decide and document that audio follows the native line, and provide an easy per-mode English switch; the current state is an undocumented inconsistency.
  - Add a bilingual-mode screenshot for Today, day page and Festivals, and a semantics test asserting both languages are present for bilingual.

### A11Y-08 · High — 200 % system font scale (and effective 260 %) truncates or clips several core headings and labels

- **Where / what:** Independent of A11Y-01 (day numerals), several single-line caps are hard-coded at sizes that exceed their containers once `LocalDensity.fontScale = system × option.scale` grows. Baseline widths below are measured on the current 1.0× screenshots (411 dp @ xxhdpi) and scaled linearly by the `sp` factor; the effective scale is `system × 1.0/1.15/1.30` (`CalendarTheme.kt:105–108`, `AppSettings.kt:30–33`).

  | Element | Code | Cap | Measured at 1.0× / available | At 1.3× (app Extra large) | At 2.0× (system) |
  |---|---|---|---|---|---|
  | Month page title "നവംബർ 2026" | `TodayStrip.kt:309–318` | `maxLines = 1`, Ellipsis, 34 sp | 239 dp / 291 dp | **310 dp > 291 dp → ellipsis** | 477 dp > 291 dp |
  | Top-bar eyebrow "MALAYALAM CALENDAR 2027" | `CalendarTopBar.kt:109–118` | `maxLines = 1`, **no overflow → Clip**, 11 sp + 1.6 sp tracking | 186 dp / 299 dp | 242 dp fits | **372 dp > 299 dp → hard clip** (from ≈1.6×) |
  | Today hero month `TodayStrip.kt:159–168` | `maxLines = 2`, Ellipsis, 34 sp | — | 239 dp; column ≈321 dp at 1.0× | fits | word "നവംബർ" alone ≈344 dp vs ≈277 dp column → ellipsis |
  | Day-detail header title (`DayDetailSheet.kt:105–132`) | Row **fixed `height(58.dp)`** (110), title `maxLines = 1` Ellipsis | 16 sp lineHeight 22 sp | "ദിവസ വിവരങ്ങൾ" ≈115 dp / ≈251 dp (411 dp, 3×48 buttons) | fits | at 2.6× (Extra large ×2.0): ≈300 dp > 251 dp, lineHeight 57 dp vs 58 dp → ellipsis/clip |
  | Bottom-bar tab labels (`CalendarBottomBar.kt:125–147`) | `maxLines = 1` Ellipsis, 13 sp | "ഉത്സവങ്ങൾ" ≈55 dp / ≈130 dp column @411 | fits | fits | fits @411; at 2.6× ≈144 dp > 130 dp → ellipsis; at 2.0× on 320 dp 111 dp > 96 dp |
  | Section bands `PrintAlmanac.kt:36–50` | `maxLines = 1`, Ellipsis; no stacking | long native titles | fit | fit | fit at 2.0×; at 2.6× longest native titles exceed ≈359 dp → ellipsis |
  | Month era key-dates `CalendarScreen.kt:296–304` | `maxLines = 2` Ellipsis, 12 sp | 4 key dates | ≈2 lines at 1.0× | fills both lines at 1.3× (see screenshots) | at 2.0× needs >2 lines → ellipsis |
  | Today strip festival `TodayStrip.kt:78–87` | `maxLines = 1` Ellipsis | — | fits | — | at 2.6× squeezed by "TODAY" + chevron → ellipsis |
  | Festival index description `FestivalsScreen.kt:383–391` | `maxLines = 2` Ellipsis | 13 sp bodySmall | 2 lines | 2 lines | 2 lines at 2.0× → long reviewed descriptions truncate (TalkBack still gets full text) |
  | `PrintValueRow` value `PrintAlmanac.kt:77–85` | `maxLines = 2` Ellipsis; rows never stack | 16 sp in 1.2/2.2 of width | fits | fits | at 2.6× / 320 dp a 118 dp time range needs ≈307 dp vs 2 × 155 dp → possible ellipsis |
  | Error banner detail `ErrorStates.kt:73–78` | `maxLines = 3`, default Clip | bodySmall | — | — | raw error text clipped at ≥2.0× |
  | `HolidayBadge` `TodayStrip.kt:251–266` | `maxLines = 1`, default Clip | 11 sp | fits | fits | at 2.6× can clip rather than ellipsize |

- **Why it matters:** WCAG 1.4.4 (Resize Text) requires 200 % without loss of content; the project's own contract says "200 % font scale without clipping, overlap, or loss; 320 dp width reflow; no fixed text heights; tables stack at large font" (`docs/ui-redesign-research.md:459, 532, 543`; `ui-design-notes.md:219, 290`). In practice the month title already ellipsizes at the app's own Extra-large setting on a 411 dp phone, the top-bar eyebrow hard-clips from ≈1.6×, and the hero month, day-page title, bottom nav and section bands fail at 2.0–2.6×. The only test is `ScreenshotTest.calendarScreenExtraLargeText` (app 1.30 at system 1.0, 411 dp), so none of this is caught.
- **Evidence:** Measured baseline widths from `screenshots/malayalam-calendar-light.png` (month title dark-pixel band x=258–974 px = 716 px = 239 dp; masthead eyebrow x=171–729 px = 186 dp); container arithmetic from `TodayStrip.kt:286–333` (Row 411−16 = 395 dp; two 48 dp arrows → 299 dp; minus 2×4 dp column padding → 291 dp) and `CalendarTopBar.kt:62–135` (411−8−48−48−8 = 299 dp). `CalendarBottomBar` column = (411−8)/3 − 4 = 130 dp. The large-text screenshots in `screenshots/` do not reflect current `DayCell`/theme output (A11Y-32), so they cannot be used to refute these numbers. **Calculated, not device-captured.**
- **Suggested fix:**
  - Remove `maxLines = 1` from the top-bar eyebrow (allow 2 lines or hide the eyebrow at larger scale; give it Ellipsis at minimum), the month title (allow 2 lines / use auto-size to fit 291 dp), the bottom-bar labels (allow 2 lines at ≥1.6× or shorten native labels), and the day-detail header (replace `.height(58.dp)` with `heightIn(min = 58.dp)` and let the title wrap to 2 lines or hide the English eyebrow).
  - Stack `PrintValueRow` label above value at ≥1.3× (the design notes said tables stack; the code does not); allow section bands 2 lines; allow the key-dates line to grow or reduce to 2 items at large scale.
  - Add `overflow = TextOverflow.Ellipsis` wherever Clip is currently implicit, but treat ellipsis as a last resort and ensure the truncated string is available elsewhere/accessible.
  - Add screenshot tests at system font scale 1.3 / 1.6 / 2.0 with `TextSizeOption.NORMAL` and `EXTRA_LARGE`, at 320 / 360 / 411 dp, for month, Today and day page.

---

## Medium

### A11Y-09 · Medium — Heading semantics are missing on almost every heading; docs claim otherwise

- **Where:** `PrintAlmanac.kt:36–50` (`PrintSectionTitle` — no `heading()`); `TodayStrip.kt:309–318` (month title); `TodayStrip.kt:159–168` (Today hero month); `FestivalsScreen.kt:296–309` (month section header); `DayDetailSheet.kt:124–132` (day-page title) and `300–308` (day date); `SettingsScreen.kt:219–234` (sections use `PrintSectionTitle`). `heading()` exists only in `CopyText.kt:52` when `heading = true`, and `heading = true` is passed only in `ErrorStates.kt:128`, `EmptyStateCard.kt:65`, `MonthYearPickerDialog.kt:83` (3 call sites).
- **What is wrong:** TalkBack heading navigation (swipe up/down by heading) finds the error/empty title and month-picker title, but not the month title, month-section headers, Today/day-page section bands, the day date, or any Settings section. A user cannot jump between "Panchang", "Sunrise/sunset", "Special observances"; they must swipe through every label/value row and every day cell. `docs/ui-review/ui-design-notes.md:217` explicitly claims "Headings | month title, section headings, empty/error card titles, day-sheet date"; three of those four do not exist in code.
- **Evidence:** Grep for `heading` across `ui/` returns only `CopyText.kt` (implementation/import) and the three call sites listed. `PrintSectionTitle` takes a `Copy` and paints a `Text` without semantics; `MonthHeader`/`MonthSectionHeader`/`DayMasthead` are plain `Text`. `docs/ui-redesign-research.md:461` requires headings.
- **Suggested fix:** Add `.semantics { heading() }` to `PrintSectionTitle` (it is the de-facto section band everywhere), the month title, the month section header, the day-page date/month and the Today hero month. Since `PrintSectionTitle` is a `Column` around the band text, put `semantics { heading() }` on the `Text` or `mergeDescendants` on the band. Add a Compose UI test using `SemanticsMatcher.expectValue(SemanticsProperties.Heading, Unit)` / `isHeading()`.

### A11Y-10 · Medium — Almanac label/value rows are two unrelated accessibility nodes

- **Where:** `ui/components/PrintAlmanac.kt:66–86` (`PrintValueRow`: label `Text` with `weight(1f)` and value `Text` with `weight(1.2f)` are sibling nodes in a non-clickable `Row`); `TodayScreen.kt:183–198` (`PrintTimeCell` label/value `Column`); `DayDetailSheet.kt:189–214`; `SettingsScreen.kt:153–164` (dataset facts also use `PrintValueRow`).
- **What is wrong:** Because the row is not clickable/selectable and has no `semantics(mergeDescendants = true)`, TalkBack stops on the label ("തിഥി"), then on the value ("സപ്തമി") as a separate, context-less node. A user navigating linearly hears a stream of bare values; skipping a label loses which panchang attribute the value belongs to. The Sunrise/sunset table in `TodayScreen` has the same problem. On the day page this adds roughly 16–20 extra focus stops (8–10 rows × 2). A related pattern in `SettingsScreen` reads "Dataset ID" then "malayalam-2027.2" separately.
- **Evidence:** No `semantics`/`mergeDescendants`/`contentDescription` in `PrintValueRow` or `PrintTimeCell`; both `Text`s are direct children of `Row`/`Column`; `clearAndSetSemantics` is not used. Contrast with `DayCell`/`FestivalRow`, which explicitly merge.
- **Suggested fix:** On the row: `.semantics(mergeDescendants = true) { }` so TalkBack reads "തിഥി, സപ്തമി" as one node, or (better for pronunciation/order control) `.clearAndSetSemantics { contentDescription = "$label: $value" }` with the label/value text still visible; optionally add `heading()` for the section above. For `PrintTimeCell`, merge label + time. Mirror in tests.

### A11Y-11 · Medium — English pluralisation is wrong for real dataset counts ("1 festivals", "1 holidays")

- **Where:** `ui/copy/Copy.kt:218` (`holidaysCount = "%1\$d holidays"` ML), `239` (`"%1\$d festivals"` ML), `269` (`"%1\$d days"` ML), `364` / `385` / `415` (GU equivalents); rendered through `AppStrings.kt:148–150`, `CalendarScreen.kt:264–273`, `FestivalsScreen.kt:97–101`, `SettingsScreen.kt:292–297`.
- **What is wrong:** There is one English form per count, always plural. In English mode the month header shows "2 festivals · 1 holidays" for Jan 2027 Malayalam, "1 festivals" in a month with one festival, etc. The app's own dataset makes this visible in normal browsing.
- **Evidence (from `content/*/calendar-2027.json`):**
  - Malayalam: Jan 2027 has 2 festivals and **1** public holiday; also Aug and Dec 2027 have 1 holiday. Months with exactly **1** festival: 2026-02, 2026-03, 2028-07, 2028-11.
  - Gujarati: months with exactly **1** public holiday in 2027: May, Dec; months with exactly **1** festival in 2027: Feb, May, Dec (and 2026-02/05/12, 2028-05/11/12). The curated 2027 list itself has 31 festivals; month sections therefore include "1 festivals".
  - `gujarati-settings-light.png` shows only the first dataset rows (through "Available dates"); the "Contents" row is below the fold, so the month header is where the bug is visible in the shipped screenshots.
- **Suggested fix:** Add a `plural(count, one, other)` helper per language or move these to Android `<plurals>` (English `one`/`other`, Malayalam/Gujarati one form); use for `festivalsCount`, `holidaysCount`, `daysCount`, `contentsCopy`. Add a unit test for counts 0, 1, 2.

### A11Y-12 · Medium — Clock times, date order and digits are not localised

- **Where:** `AppStrings.kt:320–334` (`DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)` in `sunTime`; used by `TodayScreen.kt:61–62`, `DayDetailSheet.kt:201–214`, `timeRange` `AppStrings.kt:152–156`); `AppStrings.kt:224–238` (`coverageCopy`, month-day-year order); `AppStrings.kt:47–52` (`String.format(Locale.ROOT, …)` for all `%d` strings); `AppStrings.kt:240–246` (`generatedCopy` → day-month-year via `gregorianDateCopy`); `SettingsScreen.kt:300–303` (`referenceLocationCopy` returns the same Latin name for both languages); `AppStrings.kt:225–226/295–296` match a Latin location into a native sentence.
- **What is wrong:**
  - Every clock time is formatted with **`Locale.ENGLISH` `h:mm a`** — "6:11 AM", "6:00 PM", "4:31 PM – 6:00 PM" appear verbatim in the Malayalam Today screenshot and in the native day page. Native readers get English AM/PM and Latin digits; the time format does not follow the chosen native locale.
  - `coverageCopy` builds **"ജനുവരി 1, 2026 – ഡിസംബർ 31, 2028"** / **"જાન્યુઆરી 1, 2026 – ડિસેમ્બર 31, 2028"** (US month-day-year order, visible in `gujarati-settings-light.png`) while `gregorianDateCopy` (`AppStrings.kt:120–139`) and `monthDayCopy` use day-month-year ("ഞായറാഴ്ച, 1 നവംബർ 2026"). The same Settings page therefore mixes both orders (e.g. "Generated" date is day-month-year, "Available dates" is month-day-year).
  - All numerals are ASCII Latin digits, including inside native copy (`"%1$d"` with `Locale.ROOT`, `.toString()`, `date.year`). That is a defensible India-wide convention, but it is neither documented nor locale-aware; `NumberFormat`/`DecimalFormatSymbols` for `ml-IN`/`gu-IN` are never used.
  - The reference location is only in Latin ("Thiruvananthapuram") inside native sentences; `referenceLocationCopy` duplicates the English value as "native".
- **Evidence:** Code above; `screenshots/malayalam-today-light.png` shows "6:11 AM", "6:00 PM", "4:31 PM – 6:00 PM", "Thiruvananthapuram" inside Malayalam copy; `gujarati-settings-light.png` shows the month-day-year coverage line; `docs/device-screenshots/malayalam-day-page.png` shows the same. `Locale.ENGLISH` / `Locale.ROOT` are used explicitly.
- **Suggested fix:**
  - Format times with a locale-aware formatter for the active language (`DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)` or ICU `android.icu.text.DateFormat.getTimeInstance`) and decide on the AM/PM wording per language; keep an "IST" suffix stripped from the formatter input as now.
  - Use one date order everywhere (day-month-year is what the app already uses elsewhere); prefer `DateTimeFormatter.ofPattern("d MMMM yyyy", locale)` / localized medium date for coverage/generated.
  - Use `NumberFormat.getInstance(locale)` for counts/dates if native digits are wanted; otherwise document the Latin-digit policy in `docs/ui-api.md` and centralise it.
  - Give `referenceLocationCopy` a native/localized form (or add a native location field to dataset metadata); at minimum flag it as a proper noun in the copy.

### A11Y-13 · Medium — English mode "Key dates" line mixes native-script festival names

- **Where:** `ui/screens/CalendarScreen.kt:256–263` (`highlights` built as `"${date.dayOfMonth} ${festival.nameNative}"`), rendered at `297–304` as `"${strings.text(strings.copy.monthHighlights)}  $highlights"`.
- **What is wrong:** The heading is localised by `strings.text(copy.monthHighlights)` ("Key dates" in English mode) and the count lines above are English, but the festival names in the key-dates line are always `nameNative`. In English mode the November 2026 header reads "Key dates 8 ദീപാവലി · 21 ഗുരുവായൂർ ഏകാദശി" — Malayalam names in the middle of an English UI. The same happens for Gujarati. This is the only English-mode mixed-script line I found in the month page (other English-mode strings use `festivalName` correctly).
- **Evidence:** Code above; `CalendarScreen.kt` is the only place `nameNative` is read directly (grep `nameNative` in `ui/`: only `highlights` and `AppStrings.festivalName`). The UI in English mode renders `strings.text(era)` and `strings.text(counts)` in English, so the mismatch is visible in the same block.
- **Suggested fix:** Build the highlights as `Copy` per item using `strings.festivalName(festival)` and select via `strings.text(...)`, or in English mode use `festival.nameEnglish`; keep the native line only in NATIVE/BILINGUAL and use the `CopyText` secondary for bilingual if desired. Add an English-mode month screenshot test.

### A11Y-14 · Medium — Public-holiday state in the month grid is colour-only, and its wash/legend swatch is 1.11:1–1.17:1

- **Where:** `ui/components/DayCell.kt:71–76` (`isHoliday → accents.holidayWash`), `83–91`, `145–155` (tertiary: festival name red for every festival; `publicHoliday` only when there is no festival), `232–247`; `ui/components/MonthGrid.kt:213–225` (`CalendarLegend` holiday swatch = `Box(11dp).background(accents.holidayWash)` on paper; festival swatch = 7 dp red dot; today = 11 dp red outline); `ui/theme/CalendarColors.kt:41, 57`; `CalendarTheme.kt:93`.
- **What is wrong:** In the month grid, whether a festival is a **public holiday** is encoded only by a background wash. Every festival name is red whether it is a holiday or a cultural observance. The wash itself measures **1.11:1** against light paper (#F3E1DC on #F7F0E2) and **1.17:1** in dark (#2D1D1A on #14110E) — far below the 3:1 expected for a state indicator / graphical object, and effectively invisible for low vision (and for many colour-blind users on the dark theme). The legend's 11 dp holiday swatch uses the same wash and is equally invisible; the legend is also cut off below the fold in the shipped calendar screenshots. TalkBack users are covered (`dayCellDescription` adds "public holiday" when `day.isHoliday`), and the day page shows a "Public holiday" text badge, but the month grid — the primary surface — does not. `docs/ui-review/ui-design-notes.md:218` claims "holidays always have a text badge", which is false for the grid.
- **Evidence:** Measured ratios in the contrast table below; `screenshots/gujarati-calendar-dark.png` cells 8–11 and `gujarati-calendar-light.png` cells 9–11 show how faint the wash is; `MonthGrid.kt:213–225` shows the 11 dp swatch; `DayCell.kt:145–155` shows the tertiary is the festival name / `publicHoliday` only when no festival, so a public-holiday festival never gets the words "public holiday" in the grid.
- **Suggested fix:** Add a non-colour cue to holiday cells: e.g. prefix/suffix the tertiary with a small "അവധി"/"રજા" tag or a patterned border, or show the `publicHoliday` label instead of/alongside the festival name when the day is a holiday; at minimum give the wash a ≥3:1 boundary (outline/dot) and replace the legend's fill swatch with an outlined chip containing the word. Keep TalkBack description behaviour.

### A11Y-15 · Medium — Search/filter result count and empty state are not live regions

- **Where:** `ui/screens/FestivalsScreen.kt:92–109` (count `Text(strings.festivalCountLabel(state.visibleFestivals.size))`), `125–138` (`EmptyStateCard` for no results); `FestivalFilter` changes at `239–247`. By contrast `LoadingSkeletons.kt:64–67, 116–119, 153–156` and `ErrorStates.kt:48–51` do set `liveRegion = LiveRegionMode.Polite`.
- **What is wrong:** After typing in the search field or changing a filter, the list and the count text change silently. A TalkBack user who types "ദീപാവലി" gets no announcement of how many festivals matched, nor of the "No festivals match this search" empty state. They have to navigate away from the search field and back to discover whether anything changed. The research design explicitly specifies "Count line: … `liveRegion = polite` when the count changes after filtering/search" (`docs/ui-redesign-research.md:298`) and "live regions for loading/error/search count" (`:541`); only loading and global error are implemented.
- **Evidence:** `liveRegion` occurs only in `LoadingSkeletons.kt` and `ErrorStates.kt` (grep across `ui/`); `FestivalsScreen.kt` has none. `EmptyStateCard`/`ErrorCard` don't set it either (A11Y-17).
- **Suggested fix:** Put `Modifier.semantics { liveRegion = LiveRegionMode.Polite }` on the count row / a single status line that reads e.g. "26 festivals" / "3 festivals" / "No festivals match this search"; consider `stateDescription` on the list. Avoid announcing on every keystroke — debounce if needed. Add a TalkBack manual test or a semantics test asserting the liveRegion property.

### A11Y-16 · Medium — 2026/2028 festival descriptions fall back to English inside native and bilingual modes

- **Where:** `ui/copy/AppStrings.kt:186–195` (`pairCopy`: when `nativeValue == null && englishValue != null` → `Copy(englishValue!!, englishValue)`), used by `festivalDescription` (`202–203`) and `panchangCopy` (`175–184`); rendered by `FestivalIndexRow` (`FestivalsScreen.kt:383–391`), `PrintFestivalItem` (`PrintAlmanac.kt:101–135`, used on Today + day page) and `FestivalDetailItem` (unused).
- **What is wrong:** The dataset has many observances with an English description but a blank `descriptionNative`. `pairCopy` turns that into a `Copy` whose *native* value is the English string, so native-mode and bilingual-mode users see an English sentence as the primary description in the Gujarati/Malayalam day sheet and Today page. Affected: **48 Gujarati** and **12 Malayalam** festivals in 2026/2028 (0 in the curated 2027 list), e.g. gu 2026-01-15 "વસી ઉત્તરાયણ" → "Second day of the Uttarayan observance."; ml 2026-03-20 "ഈദുൽ ഫിത്ർ" → "1 Shawwal (arithmetic Hijri; subject to crescent sighting +/-1 day)." Because Today is 2026-12-25 on the device clock used for the screenshots and users can browse 2026/2028, this is reachable in normal use.
- **Evidence:** Dataset counts (script over `content/*/calendar-2027.json`): Malayalam 76 festivals → 50 blank descriptionNative, 38 blank descriptionEnglish, 12 native-blank/English-present; Gujarati 93 → 91 blank native, 43 blank English, 48 native-blank/English-present, e.g. the five listed above. `pairCopy` lines 190–192. (For panchang/tithi/nakshatra all 1,096 days have both scripts, so this is specifically festival descriptions.)
- **Suggested fix:** Prefer authoring native descriptions for all 2026–2028 observances. In the interim, change `pairCopy`/`festivalDescription` to return a native-only `Copy` when the native text is missing (so the description is omitted rather than substituted with a foreign language) and/or expose English as a secondary line with a visible "English only" marker in native mode; never put English in the `native` slot. Add a data-completeness test asserting `descriptionNative.isNotBlank()` for every festival, or a documented allow-list.

### A11Y-17 · Medium — Error cards are not announced, and raw English error strings leak into native UI

- **Where:** `ui/components/ErrorStates.kt:96–166` (`ErrorCard` — no `liveRegion`; `technicalDetail` `Text` at `141–148`), `ErrorStates.kt:73–78` (banner raw `message`, `maxLines = 3` no overflow); `ui/CalendarViewModel.kt:109, 121, 133, 145, 160, 193, 224` (`_globalError.value = throwable.message ?: "Calendar data could not be loaded"` etc.).
- **What is wrong:**
  - Only `GlobalErrorBanner` sets `liveRegion = Polite` (`ErrorStates.kt:51`). `ErrorCard` (used for month load failure, Today failure, Festivals failure) is not a live region, so when a loading skeleton is replaced by the error card, TalkBack announces nothing; the user must explore the screen to discover the failure and Retry button.
  - The `message`/`technicalDetail` shown in both surfaces comes from `throwable.message` or hard-coded English fallbacks in the ViewModel ("Calendar data could not be loaded", "Today's calendar data could not be loaded", "Festivals could not be loaded", "Dataset information is unavailable"). In native Malayalam/Gujarati or bilingual mode, an English exception string appears under the localised title; `GlobalErrorBanner` truncates it to 3 lines with Clip.
- **Evidence:** `liveRegion` only at `ErrorStates.kt:51`; `ErrorCard` body/title are `CopyText` (localised) but `technicalDetail` is a raw `String` from `monthState.error`/`todayState.error`/`festivalState.error`, populated from `throwable.message` or the English literals listed. `CalendarViewModel.kt` has no mapping of exception types to localised copy.
- **Suggested fix:** Add `Modifier.semantics { liveRegion = LiveRegionMode.Polite }` (or `Assertive`) to the `ErrorCard` surface/title and add a `heading()` there; map exceptions to localised `Copy` ("Could not read calendar data", etc.), keep the raw technical string only under a debug flag or clearly secondary ("Technical detail: …"), and localise/replace the ViewModel fallbacks. Allow the banner message to wrap (remove `maxLines = 3` or use Ellipsis + expandable detail).

### A11Y-18 · Medium — Remaining user-visible hard-coded strings (English milestone label, fixed "2027")

- **Where:** `ui/screens/SettingsScreen.kt:209–213` — `Text(text = "MILESTONE 1 · OFFLINE EDITION", ...)`; `ui/screens/FestivalsScreen.kt:104–108` — `Text(text = "2027", ...)`. Related hard-coded copy already covered above: `SettingsScreen.kt:292–298` (A11Y-06), `CalendarScreen.kt:256–263` (A11Y-13), ViewModel English errors (A11Y-17), `AppStrings.kt:320–321` English time formatter (A11Y-12).
- **What is wrong:**
  - "MILESTONE 1 · OFFLINE EDITION" is an internal development label shown at the bottom of Settings in every language mode and both flavours, in English only. It is also stale: the release is v1.1.3 ("Milestone 1" was the original prototype commit), so it misrepresents the product.
  - "2027" in the Festivals header is a literal in the composable, not copy/string or derived from the filtered list; it is consistent with the ViewModel's deliberate 2027-only filter (`CalendarViewModel.kt:155–158`), but will silently drift if the filter year or edition changes, and is not localised (Latin digits; fine visually here). It is also a second "2027" alongside the masthead eyebrow.
- **Evidence:** Code lines above; `SettingsScreen` screenshot (`gujarati-settings-light.png`) shows the page ends before the About section, so the milestone string is not in the screenshot but is composed unconditionally at line 210. The `Copy.kt` doc comment claims "The UI never shows a hard-coded string: every label goes through an AppCopy entry" (`Copy.kt:8–9`) — untrue.
- **Suggested fix:** Remove the milestone label or replace it with a localised "About / version 1.1.3 · offline edition" built from `BuildConfig.VERSION_NAME` and `strings.copy`; add `festivalListYear` (or derive from the filtered festival set) to the copy/state; run a grep-based check for string literals in `Text(`/`contentDescription =` in CI.

### A11Y-19 · Medium — Large-text mode is buried in Settings, mislabelled for its effect, and its largest step degrades the grid

- **Where:** `ui/screens/SettingsScreen.kt:114–131` (Text size radio rows); `model/AppSettings.kt:29–33` (labels `normal`/`large`/`extra_large`, scales 1.0/1.15/1.30); entry only via top-bar gear (contentDescription "Settings"/native) → Settings; no onboarding/empty-state pointer; `MainActivity.kt:22–39` sets no first-run hint.
- **What is wrong:** A user who needs larger text must know to tap the gear, find "Text size" among the five Settings groups (Language, Theme, Text size, Dataset, About), and choose "Large" or "Extra large". Nothing on the calendar, Today or Festivals surfaces mentions the option; the labels don't say how much bigger (15 % / 30 %) and the largest step is only 1.30× (below the 200 % WCAG expectation on its own) while **removing festival/nakshatra text from the grid** (A11Y-02) and already ellipsizing the month title at 411 dp (A11Y-08). Because the option multiplies with system font scale with no ceiling, a user who sets both Extra large and system 200 % gets 2.6× — the layout breaks in the places listed in A11Y-01/08. Discoverability is therefore technically present but practically weak, and the option is not a safe accessibility lever.
- **Evidence:** Only references to `onTextSizeChange`/`TextSizeOption` in UI are `SettingsScreen.kt:58–131` and `IndiaCalendarApp.kt:174`; no other screen mentions text size. `docs/ui-redesign-research.md:475–480` lists large-text expectations. The app's `Large` (1.15) is 274.5 dp month title (fits 291 dp) but `Extra large` (1.30) is 310 dp (ellipsis) by the arithmetic in A11Y-08.
- **Suggested fix:** Add a first-run/About hint (or an "Aa" text-size action next to the Settings gear on first launch), label options with a live preview and percentage ("Large 115 %", "Extra large 130 %"), show effective scale when system font scale > 1, and make the large layout lossless (A11Y-01/02/08). Consider capping the in-app multiplier when system scale is already large, or explicitly switching to the agenda fallback at effective > 1.5×.

### A11Y-20 · Medium — Day cells: below 48 dp on small phones and in the system back-gesture zone

- **Where:** `ui/components/DayCell.kt:173–194` (`.heightIn(min = 86.dp)` then `.clickable`; width comes from `MonthGrid.kt:159–200`), `MonthGrid.kt:160–173` (Row, 0.6 dp `Box` rule between cells, no spacing), `ui/screens/CalendarScreen.kt:168–176` (`Modifier.padding(horizontal = 8.dp)` around the grid).
- **What is wrong:**
  - The cell's tappable width is `(screenWidthDp − 21.2) / 7`: **42.7 dp at 320 dp**, **48.4 dp at 360 dp**, 55.7 dp at 411 dp. Android's 48 dp minimum is only met at **≥ 357.2 dp** screen width; on 320 dp narrow phones (still supported; the design notes acknowledge ≈43–45 dp) the primary interaction of the app is under-sized. The cells are contiguous (0.6 dp rule, no gap), so there is no spacing compensation; a slightly off-centre tap opens the adjacent day.
  - The grid sits only **8 dp** from the screen edge; the first (Sunday) and last (Saturday) columns therefore overlap Android's edge back-gesture zone (~18–24 dp). A horizontal swipe starting on those columns can trigger system Back instead of scrolling/tapping. The filter tabs have the same issue at 10 dp (A11Y-04).
- **Evidence:** Width formula above (also `DayCell.kt:113–117`); `docs/ui-review/ui-design-notes.md:224–227` records the known 320 dp gap as 43–45 dp; `MonthGrid` shows 0 spacing between cells. Back-gesture inset is the standard Android gesture navigation inset (`~18–24 dp` per side); the app applies no `systemGestures` horizontal padding around the grid.
- **Suggested fix:** For <360 dp width, switch to a 5/6-column compact layout, an agenda list, or make the outer columns' hit area extend inward while keeping the printed grid; add horizontal `WindowInsets.systemGestures` padding (or at least 16–24 dp page padding on gesture-nav devices) so edge columns are not inside the back zone; document that adjacent-day mis-taps are harmless (they open a detail sheet, no destructive action) and consider a small vertical gap or 1 dp rule for visual separation. Verify target sizes with Accessibility Scanner at 320 dp.

---

## Low

### A11Y-21 · Low — Day-cell spoken description repeats the weekday, omits visible nakshatra/special-tithi, and derives "holiday" from only one flag

- **Where:** `ui/copy/AppStrings.kt:251–278` (`dayCellDescription`); `AppStrings.kt:120–139` (`gregorianDateCopy` already starts with the weekday); `262–265` appends `weekdayCopy(date)` again; `DayCell.kt:171` and `190–193`.
- **What is wrong:** Every cell announcement includes the weekday **twice**: `text(gregorianDateCopy(date))` returns "ഞായറാഴ്ച, 1 നവംബർ 2026" and then `weekdayCopy(date)` appends "ഞായറാഴ്ച" again → "ഞായറാഴ്ച, 1 നവംബർ 2026, 1202 തുലാം 15, ഞായറാഴ്ച, ഇന്ന്, പൊതു അവധി, …". On a 35-cell grid this is 35 redundant utterances. The description also omits two things the cell visibly prints: the nakshatra (when it fits, `DayCell.kt:141–153`) and Purnima/Amavasya (`specialTithiLabel`, `159–163`), and it derives "public holiday" only from `day?.isHoliday == true` (`270–273`), whereas `DayCell.kt:71` treats `festivals.any { it.isPublicHoliday }` as holiday too. (Current datasets have 0 mismatches between these flags — verified — so this is latent, but it is duplicated logic.) "selected" is correctly provided via `selected` semantics; "today", traditional date and all festival names are present, so the requested fields are otherwise complete.
- **Evidence:** `gregorianDateCopy` lines 122–128/131–137 include `weekdaysNativeFull`/`weekdaysEnglishFull`; `dayCellDescription` 262–265 appends `weekdayCopy` again; `DayCell.kt:71` vs `AppStrings.kt:270`. Current data: 0 festival-public-holiday dates lacking `day.isHoliday` (both flavours).
- **Suggested fix:** Delete the second `weekdayCopy` append. Append `specialTithiLabel(day)` and, if printed, the nakshatra; derive holiday from `day?.isHoliday == true || festivals.any { it.isPublicHoliday }`. In bilingual mode include the English string (see A11Y-07). Add a unit test on `dayCellDescription` for a Sunday holiday with two festivals.

### A11Y-22 · Low — Calendar grid has no collection semantics; weekday headings are seven unrelated stops

- **Where:** `ui/components/MonthGrid.kt:159–200` (Rows/Columns, no `collectionInfo`/`collectionItemInfo`), `137–155` (seven `Text` nodes each with its own `contentDescription`).
- **What is wrong:** TalkBack cannot say "row 2, column 3 of 7" or support row/column navigation; the 30–35 day cells are a flat sequence of buttons between seven separate weekday-heading stops. Reading order is row-major and correct, but orientation for a blind user depends on counting from "Sunday". `CalendarLegend` rows are non-focusable, good.
- **Evidence:** No `collectionInfo`/`collectionItemInfo`/`traversalIndex` anywhere in `ui/` (grep). `MonthGrid` is a `Column` of `Row`s inside `verticalScroll`.
- **Suggested fix:** Add `Modifier.semantics { collectionInfo = CollectionInfo(rowCount = rowCount, columnCount = 7); collectionItemInfo = CollectionItemInfo(rowIndex = …, columnIndex = …, rowSpan = 1, columnSpan = 1) }` to the rows/cells (or use `LazyVerticalGrid` with `GridCellsType` semantics); merge the seven heading `Text`s into one header node with a single `contentDescription = "Weekdays: Sunday to Saturday"` (or leave them visible but `clearAndSetSemantics` on six). Keep `selected`/today content per cell.

### A11Y-23 · Low — Low-contrast secondary/disabled/control-boundary pairs (some exempt, some not)

- **Where:** disabled month/picker arrows `TodayStrip.kt:359` and `MonthYearPickerDialog.kt:104, 135` (`onSurfaceVariant.copy(alpha = 0.38f)`); unselected month choice border `MonthYearPickerDialog.kt:198–201` (`outlineVariant.copy(alpha = 0.8f)`); `FilledTonalButton` fill (`ErrorStates.kt:153`, `secondaryContainer`); hairlines `outlineVariant` via `accents.rule` (`CalendarTheme.kt:90`); `Positive`: unselected checkbox border `accents.ruleStrong` = outline passes 3:1.
- **What is wrong / measured:** Disabled arrows composite to **1.89:1** light / **2.41:1** dark (disabled controls are exempt from WCAG 1.4.3/1.4.11, and `enabled = false` is correctly exposed, so this is a visibility/polish issue rather than a violation). Unselected `MonthChoice` border = **1.45:1** light / **1.62:1** dark (below 3:1 for the component boundary; the month name label remains readable at 15.37/13.22:1 so selection is still usable, and selected state is a filled primary chip with 6.5/9.0:1). Tonal button fill vs page: OchreSoft/Paper **1.26:1**, NightPaperHigh/Night **1.18:1** (boundary not distinguishable; the dark label identifies it). Structural hairlines `outlineVariant`: **1.60:1** light / **1.89:1** dark — decorative, but the printed grid's rules are part of its structure. `PaperDeep` badge fill vs paper 1.21:1, `ErrorContainerLight` vs paper 1.10:1 — grouping/decoration only.
- **Evidence:** Contrast table rows below; `CalendarTheme.kt:90` sets `rule = colorScheme.outlineVariant`; Material3 `outlineVariant` is not passed through `readableOn` (only `outline` is, with 3:1 at `CalendarColors.kt:108, 152`).
- **Suggested fix:** Raise disabled alpha to ≈0.55–0.6 (still visibly disabled; keep enabled state in semantics); use `outline` (3.43/3.65:1) for unselected control borders and structural rules where feasible (or a darker custom rule token); give tonal buttons an outline or a stronger container; keep decorative washes exempt.

### A11Y-24 · Low — Light-mode masthead rule is ochre on vermilion at 1.40:1 (decorative)

- **Where:** `ui/theme/CalendarTheme.kt:101` (`mastheadRule = if (darkTheme) NightOchre else Ochre`), drawn at `CalendarTopBar.kt:137–142` as a 3 dp rule under the masthead.
- **What is wrong:** In light mode #9C6A10 on #B3261E (ML) = **1.40:1**; on #A63A1B (GU) = **1.38:1**. If considered part of the masthead's visual boundary/graphic, that fails the 3:1 non-text threshold. It is decorative — the vermilion-to-paper boundary itself is 5.76/5.71:1 and the rule is 3 dp — so WCAG does not require it; it is flagged only so it isn't mistaken for a compliant UI separator. Dark mode's NightOchre on NightVermilionDeep is **7.83:1** (pass) and the contrast direction reverses, which makes the light rule look like an oversight.
- **Evidence:** Table rows; screenshots show the thin olive/ochre line between red masthead and paper; dark screenshot shows a clearly visible gold rule.
- **Suggested fix:** Use a paper-coloured or darker-vermilion rule in light mode (e.g. `onMasthead` at 6.5:1 or `VermilionDark` on paper), or drop the rule; keep ochre only for text/large graphics in dark mode.

### A11Y-25 · Low — System high-contrast / bold-text settings are ignored

- **Where:** `ui/theme/CalendarColors.kt` (all colours are fixed hex palettes + Oklab mixed), `CalendarTypography.kt` (fixed `fontWeight`s), `CalendarTheme.kt` (builds a deterministic scheme; no accessibility-manager checks).
- **What is wrong:** The app never reads Android's high-contrast-text / bold-text accessibility settings (e.g. `Settings.Secure.HIGH_TEXT_CONTRAST_ENABLED`, `Configuration.fontWeightAdjustment`, `AccessibilityManager` contrast APIs). A user who enables system high contrast still gets the same paper/wash palette (including the 1.11:1 holiday wash) and the same 11–13 sp light weights; bold-text setting is overridden by explicit `FontWeight.Normal/Medium` in typography. Colour correction (colour-blindness / greyscale) is handled at the display layer and is not the app's job, but the app's colour-only holiday state (A11Y-14) is where colour correction hurts. "Remove animations" is honoured in practice: the app has no custom or infinite animation (static skeletons, see below) and framework transitions use the system animator scale.
- **Evidence:** Grep for `HIGH_TEXT_CONTRAST`, `fontWeightAdjustment`, `isHighTextContrast`, `AccessibilityManager` across `ui/`, `MainActivity.kt`: none. `LoadingSkeletons.kt:28–31` documents "Deliberately not animated"; no `rememberInfiniteTransition`/`animate*` in `ui/`.
- **Suggested fix:** Provide a high-contrast theme variant when `Settings.Secure.HIGH_TEXT_CONTRAST_ENABLED == 1` (pure ink on paper, remove alpha text, raise rules/washes to ≥3:1, thicker structural rules); respect `Configuration.fontWeightAdjustment` in the typography (use `fontWeightAdjustment` to thicken weights); test with Android's "High contrast text" and "Colour correction" settings and with greyscale. Keep the no-custom-animation property and document it.

### A11Y-26 · Low — Keyboard / D-pad / Switch Access: focusable but with only a ripple state layer as focus indicator

- **Where:** `DayCell.kt:185–189`, `TodayStrip.kt:59–63, 142–146, 300–304`, `FestivalsScreen.kt:244–247, 289–293, 344–348`, `MonthGrid.kt` via DayCell, `CalendarBottomBar.kt:99–105`, `SettingsScreen.kt:251–257`, `MonthYearPickerDialog.kt:188–194` — all use Compose `clickable`/`selectable` with `LocalIndication.current` / ripple; no explicit focused border.
- **What is wrong:** Every control is technically focusable and in a sensible linear order (top bar → today strip → month header → grid row-major → legend → bottom bar; dialogs trap focus), so D-pad/Tab traversal should work. But focus is shown only by the Material ripple/state layer (a faint tint), which is hard to see on paper surfaces and nearly invisible on the vermilion selected cell or dark theme; there is no 2 dp focus ring or high-contrast outline. Switch Access inherits the same nodes and is impacted by the unlabeled search, unselected filter tabs and 32 dp tabs (A11Y-03/04/05). There is no keyboard/switch instrumentation and no `focusProperties`/`traversalIndex`; auto-scroll of a focused cell in the long scroll column is left to Compose defaults and unverified.
- **Evidence:** No `focusable`/`focusRequester`/`border` tied to focus state in `ui/` (grep: no focus handling except `LocalIndication`). Material3 ripple draws a `FocusInteraction` state layer; tests contain no key events.
- **Suggested fix:** Add a visible focus ring via `interactionSource.collectIsFocusedAsState()` on day cells, tabs, buttons and rows (e.g. 2 dp `outline`/`onMasthead` border with 2 dp offset), or use `Modifier.focusable` + `bringIntoViewRequester`; verify D-pad traversal through header → grid → bottom bar, and inside both dialogs; add Compose keyboard tests and a Switch Access pass. This is also a prerequisite for a credible "switch access" claim.

### A11Y-27 · Low — Duplicate announcements in English mode and from the brand image / merged Today surfaces

- **Where:** `CalendarTopBar.kt:52–55, 99–119` (title and eyebrow both English in English mode: "Malayalam Calendar 2027" + "MALAYALAM CALENDAR 2027"); `TodayStrip.kt:159–174` (`monthYear` "August 2027" + `englishMonth(...).uppercase()` "AUGUST 2027"); `DayDetailSheet.kt:300–314` (same duplication); `DayDetailSheet.kt:329–333` (`traditionalDate` label uppercase English in English mode + value; okay); `SettingsScreen.kt:172–179` vs `204–208` (brand logo `contentDescription = appTitle` immediately followed by an `appTitle` Text); `TodayStrip.kt:56–66` and `119–219` (whole strip/hero clickable → merged node reads 5–7 utterances).
- **What is wrong:** In English mode, the month and the app name are each announced twice (once as the primary label, once as the all-caps eyebrow). In native mode the English eyebrow is a deliberate print-style secondary, but it still reads as a duplicate month/year in the monologue. On Settings, the logo announces the app title and the text below announces it again. TodayStrip/TodayHero as one giant button reads a long string before the action; that is acceptable for a card but wordy.
- **Evidence:** `strings.monthName` returns `monthsEnglish` in ENGLISH mode (`AppStrings.kt:68–71`) and `englishMonth` always returns English (`146`); `appTitle` is used for both Image alt and the Text. Screenshots `screenshots/malayalam-calendar-light.png` show both "നവംബർ 2026" and "NOVEMBER" in native mode; in English mode they would both be English.
- **Suggested fix:** In English mode, suppress the eyebrow when it equals the primary (e.g. `if (mode != ENGLISH)`) or mark decorative eyebrows `clearAndSetSemantics {}`; set the brand `Image` contentDescription to `null` since the app title is adjacent; optionally give the Today strip a concise `contentDescription` and put festival details in the normal focus order.

### A11Y-28 · Low — Favourite toggle's contentDescription describes the action, not the state

- **Where:** `ui/screens/DayDetailSheet.kt:86–88` (`favouriteDescription = text(if (isFavorite) removeFavourite else addFavourite)`), `149–163` (`IconToggleButton(checked = state.isFavorite, …)`, Icon contentDescription = that string).
- **What is wrong:** `IconToggleButton` already exposes a checked/toggle state; the changing contentDescription ("Add to favourites" when off, "Remove from favourites" when on) mixes an action label with the toggle state. TalkBack can announce "Add to favourites, checkbox, not checked" or "Remove from favourites, checkbox, checked" — grammatically contradictory and potentially double-speaking state. It can also make the node's name change under focus.
- **Evidence:** Code above; the icon is a filled/outlined star (`155–159`) with no text label.
- **Suggested fix:** Use a static name ("Favourite"/"പ്രിയപ്പെട്ടത്"/"મનપસંદ") as contentDescription and let the checked state (or `stateDescription = "Added"/"Not added"`) carry the on/off information; or keep Action semantics but drop the toggle role. Verify with TalkBack.

### A11Y-29 · Low — Missing selection groups / partial bilingual in MonthYearPicker and bottom nav

- **Where:** `MonthYearPickerDialog.kt:140–156` (six `Row`s of month choices, no `selectableGroup()`; `MonthChoice` at `184–224` has `Role.RadioButton` + `selected` correctly); `MonthYearPickerDialog.kt:207–214` (`strings.monthName(monthValue)` only — native in bilingual mode; no English secondary); `CalendarBottomBar.kt:55–62` (Row of three tabs has no `selectableGroup()`; each item is `selectable(Role.Tab, selected)` correctly).
- **What is wrong:** Individual radio/selected state is correct and audible, but without a group TalkBack doesn't announce "radio button, 1 of 12" or "tab 1 of 3"; month names in the picker are native-only in bilingual mode (English mode and native mode are fine). Low impact.
- **Evidence:** `selectableGroup()` exists only in `SettingsScreen.kt:230`; not in picker/bottom bar. `MonthChoice` line 207 uses `monthName` only.
- **Suggested fix:** Add `Modifier.selectableGroup()` to the months container in the dialog and to the bottom bar Row; in bilingual mode show `strings.compact(strings.monthYearCopy(YearMonth.of(year, monthValue)))` or primary + secondary inside the month cell (with wrapping and 2-line availability). Keep roles/selected as is.

### A11Y-30 · Low — Android locale plumbing and per-app language are not wired up

- **Where:** `AndroidManifest.xml:5–28` (no `android:localeConfig`), `android/app/build.gradle.kts:22` (`resourceConfigurations += listOf("en", "ml", "gu")` inside `defaultConfig`), `build.gradle.kts:47, 57` (`resValue app_name` per flavour), `src/main/res/**` has no `values-ml` / `values-gu` (only `resValue app_name`), `src/malayalam/res` and `src/gujarati/res` only carry fonts/drawables/colours; language setting lives in DataStore (`SettingsRepository.kt:36–44`) and is read only by `AppStrings`.
- **What is wrong:** The app is in-app multilingual only. There is no `res/xml/locales_config.xml` and no `android:localeConfig`, so Android 13+ Settings → Apps → Language shows no per-app language choice; the in-app choice does not call `AppCompatDelegate.setApplicationLocales` / `LocaleManager`, does not set `Locale.setDefault`, and does not affect the launcher label (`app_name` is native-script in both flavours regardless of the in-app English mode) or framework strings. `resourceConfigurations` in `defaultConfig` is the old resource-shrinking filter and, with all copy held in Kotlin `Copy.kt`, there are no `values-ml/gu` resources for Android to switch anyway. `BuildConfig.UI_LOCALE` is set but unused. This is a product-level limitation rather than a crash; for an offline two-script app it still matters for system/TTS language, per-app language, and launcher discoverability for English-preferring users.
- **Evidence:** Manifest has only `label`, `icon`, `roundIcon`, `theme`, `supportsRtl`, backup rules, `enableOnBackInvokedCallback`; no `localeConfig`. Resource folders enumerated: no `values-ml`, `values-gu`, `values-en`. `SettingsRepository` stores `language_mode` as a string preference; `AppStrings` is the only reader. `BuildConfig.UI_LOCALE` appears only in `build.gradle.kts`.
- **Suggested fix:** Add `res/xml/locales_config.xml` (`en`, `ml`, `gu`) + `android:localeConfig="@xml/locales_config"`; optionally sync the in-app mode to `LocaleManager.setApplicationLocales` (API 33+) / `AppCompatDelegate.setApplicationLocales` so TalkBack/system share follow the app language; move plural/critical strings into `values-ml`/`values-gu` or keep Kotlin copy but document the in-app-only behaviour; use `UI_LOCALE` or remove it. (Positives: `supportsRtl="true"` is harmless even though no RTL locale is supported; app label is correctly native per flavour.)

### A11Y-31 · Low — IME/edge-to-edge: no imePadding and ImeAction.Search not handled

- **Where:** `ui/screens/FestivalsScreen.kt:185–203` (`keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)` with no `keyboardActions`), `ui/IndiaCalendarApp.kt:88–114` (Scaffold without `imePadding`/`contentWindowInsets`), `MainActivity.kt:19` (`enableEdgeToEdge()`), `AndroidManifest.xml:22` (`windowSoftInputMode="adjustResize"`).
- **What is wrong:** With edge-to-edge (`decorFitsSystemWindows = false`), the IME inset is not consumed by the Scaffold/Column: opening the keyboard from the top search field can leave the bottom of the festival list and the bottom nav covered by the keyboard instead of resizing/padding; `adjustResize` does not reliably do this on API 30+ with edge-to-edge. The IME Search action has no handler, so pressing Search does nothing beyond default (possibly hiding the keyboard). Not verified on a device; flagged Low because the field is at the top and the user can still scroll.
- **Evidence:** No `imePadding`, `WindowInsets.ime`, or `keyboardActions`/`KeyboardActions` anywhere in `ui/` or `IndiaCalendarApp.kt` (grep). `CalendarViewModel.setFestivalQuery` already filters on each change, so no search handler is needed for functionality, only to clear focus / dismiss keyboard.
- **Suggested fix:** Add `Modifier.imePadding()` to the Festivals list/Scaffold content, add `keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })`, and verify the search field + bottom bar remain reachable with the keyboard open on API 26 and API 36.

### A11Y-32 · Low — Shipped evidence and design docs are stale; no accessibility tests exist

- **Where:** `docs/ui-review/ui-design-notes.md:76–88` (contrast table), `215–227` (48 dp / headings / holiday badges / "M3 bottom-sheet" / "only the Serif numeral is single-line"), `283–291` (known 130 %/1.6 risk); `docs/ui-redesign-research.md:484` (`#F06A5E` dark red); `screenshots/*-large-text.png`; `git log -- screenshots`; tests: `android/app/src/test/java/com/bharatcalendar/ScreenshotTest.kt`, `CalendarDataRobolectricTest.kt`, `androidTest/.../CalendarDataContractTest.kt`.
- **What is wrong (documentation/QA):**
  - The design-notes contrast table is from an older palette (`#FBF7EF` paper) and reports values (onBackground 15.86/14.84, onPrimary/primary 7.96/7.94, onSurfaceVariant/background 7.30/9.90, secondary/background 4.89/10.47) that do not match the current code (15.97 / 15.37; 6.54 / 8.97; 7.80 / 9.86; 5.24 / 11.13 for ML). The current tokens still pass for text, but the doc gives false confidence.
  - It claims headings on month title/section headings/day sheet, a holiday text badge in the grid, 48 dp for every control, 56 dp nav, 58 dp min day cells, "M3 bottom-sheet entrance", and "only the Serif numeral is single-line". Actual: no heading semantics on those three (A11Y-09), no text badge in grid (A11Y-14), filter tabs 32 dp (A11Y-04), day-cell width can be 42.7 dp (A11Y-20), DayDetail is now a full-screen `Dialog`, and many labels are single-line (A11Y-08). Caveat: some of these were written for an earlier tree; regardless the shipped docs misdescribe the current app.
  - `screenshots/malayalam-calendar-large-text.png` / `gujarati-calendar-large-text.png` were last changed in `7f00c2e`, while `DayCell.kt`/`MonthGrid.kt`/`CalendarTheme.kt` changed later in `a2b29ec` and only the light/dark screenshots were regenerated there. Their glyph metrics (e.g. 30 sp numerals measured at the same 66 px height as the 1.0× render, top-bar title only ≈1.12× wider) do not match current code, so they cannot be used to verify current Extra-large layout. There is no device screenshot of Extra large, 1.5× or 2.0×.
  - No accessibility tests: `ScreenshotTest` only renders 1.0× and app 1.30× (system 1.0) at 411 dp; there are no `assertIsSelected`/`assertContentDescription`/touch-target/font-scale assertions and no Espresso/Compose accessibility checks. `README.md:251` itself lists "Add screenshot + accessibility instrumentation tests on real devices/emulators" as future work. Eight unused composables (`FestivalRow`, `FestivalDetailItem`, `FestivalDot`, `PaperCard`, `SectionHeading`, `InfoRow`, `PanchangRow`, `PanchangRows`) still contain stale or parallel semantics patterns that are not wired into any screen (grep: definitions only) — dead code that can mislead future edits.
- **Suggested fix:** Regenerate all screenshots (including large-text) from the current commit and add day-page/Today/Festivals captures at 1.3/1.6/2.0× and 320/360/411 dp, both themes and flavours; recompute the design-notes contrast table from the actual scheme (or link to this report); add Compose semantics tests for headings, selected tabs, content descriptions, live regions, touch-target bounds via `assertTouchWidthIsAtLeast(48.dp)`/`assertTouchHeightIsAtLeast(48.dp)`, and screenshot/golden tests at 200 %; remove or wire up dead components; add Accessibility Scanner/Espresso `AccessibilityChecks` to CI.

### A11Y-33 · Low — Loading skeletons always announce "Loading calendar…" regardless of screen

- **Where:** `ui/components/LoadingSkeletons.kt:65, 117, 154` all use `strings.copy.loadingCalendar` ("Loading calendar…" / native); used by `CalendarSkeleton`, `ListSkeleton` (Festivals) and `TodaySkeleton` (Today).
- **What is wrong:** On the Today and Festivals screens a TalkBack user hears "Loading calendar…" although a Today or Festival list is loading; minor copy mismatch and i18n gap, no separate strings.
- **Evidence:** All three composables reference the same `loadingCalendar` key; no `loadingToday`/`loadingFestivals` in `Copy.kt`.
- **Suggested fix:** Add per-surface loading copy keys or use a generic "Loading…"; keep `liveRegion = Polite`.

---

## Contrast table (measured ratios)

**Method.** WCAG 2.x relative-luminance formula over 8-bit sRGB hexes: `L = 0.2126R + 0.7152G + 0.0722B` on linearised channels, ratio `(L1+0.05)/(L2+0.05)`. Raw palette pairs are exact. Material colour-scheme roles are computed by re-implementing `readableOn()` from `CalendarColors.kt:168–182` (loop: while contrast < minimum, `lerp(candidate, target, 0.10)` toward white on dark backgrounds / black on light, up to 24 steps) and Compose's Oklab `lerp` (verified in `ColorKt.lerp-jxsXWHM` bytecode to convert to `ColorSpaces.Oklab`); derived hexes/ratios should agree with the app within ≈±0.05 / ±1 LSB. Thresholds: **4.5:1** normal text, **3.0:1** large text and UI components/state indicators (WCAG 1.4.3 / 1.4.11); disabled controls are exempt (noted). Script: `D:\Calendar\.tmp\a11y-m3\contrast.py`; raw output in `contrast-out.txt`.

### Derived scheme roles (from the shipped accents and palette)

| Flavour / theme | primary | onPrimary | secondary | tertiary | outline (`ruleStrong`) | onSurfaceVariant |
|---|---|---|---|---|---|---|
| Malayalam light (accent `#B3261E`, secondary `#B7791F`) | `#B3261E` | `#FFFFFF` | `#895A15` (darkened from `#B7791F`) | `#875B0C` (darkened from `#9C6A10`) | `#8E7F6A` | `#55483A` |
| Gujarati light (accent `#A63A1B`, secondary `#C18A2E`) | `#A63A1B` | `#FFFFFF` | `#7D581A` (darkened from `#C18A2E`) | `#875B0C` | `#8E7F6A` | `#55483A` |
| Malayalam dark (`lerp(accent, white, 0.55)`) | `#E5A399` | `#14110E` | `#E0C2A1` | `#E0B45F` (NightOchre) | `#7A6B58` | `#C7BAA7` |
| Gujarati dark | `#DCA798` | `#14110E` | `#E4CAA6` | `#E0B45F` | `#7A6B58` | `#C7BAA7` |

> `docs/ui-redesign-research.md:484` says the dark red is `#F06A5E`; the current code derives `#E5A399` / `#DCA798` (still AA). Text roles all pass.

### Light theme

| # | Pair (role) | Foreground | Background | Measured | Required | Verdict |
|---|---|---|---|---|---|---|
| L1 | Body ink on paper | `#1A1511` | `#F7F0E2` | **15.97:1** | 4.5 | Pass |
| L2 | Body ink on PaperWhite | `#1A1511` | `#FFFCF5` | **17.68:1** | 4.5 | Pass |
| L3 | Secondary `InkMuted` on paper | `#55483A` | `#F7F0E2` | **7.80:1** | 4.5 | Pass |
| L4 | `onSurfaceVariant` on `PaperTint` (error/empty cards) | `#55483A` | `#F0E7D7` | **7.21:1** | 4.5 | Pass |
| L5 | `InkMuted` on `PaperDeep` (DateBadge weekday) | `#55483A` | `#E6DBC8` | **6.46:1** | 4.5 | Pass |
| L6 | `InkMuted` on HolidayWash | `#55483A` | `#F3E1DC` | **7.00:1** | 4.5 | Pass |
| L7 | Primary red ML on paper (month counts, red text, arrow tint) | `#B3261E` | `#F7F0E2` | **5.76:1** | 4.5 | Pass |
| L8 | Primary red GU on paper | `#A63A1B` | `#F7F0E2` | **5.71:1** | 4.5 | Pass |
| L9 | Red ML on HolidayWash (festival names / today red) | `#B3261E` | `#F3E1DC` | **5.17:1** | 4.5 | Pass |
| L10 | Red GU on HolidayWash | `#A63A1B` | `#F3E1DC` | **5.12:1** | 4.5 | Pass |
| L11 | Red ML on PaperDeep | `#B3261E` | `#E6DBC8` | **4.77:1** | 4.5 | Pass |
| L12 | Red GU on PaperDeep | `#A63A1B` | `#E6DBC8` | **4.73:1** | 4.5 | Pass |
| L13 | White on masthead ML | `#FFFFFF` | `#B3261E` | **6.54:1** | 4.5 | Pass |
| L14 | White on masthead GU | `#FFFFFF` | `#A63A1B` | **6.48:1** | 4.5 | Pass |
| L15 | `onPrimaryContainer` (VermilionDark on HolidayWash) | `#8B1C17` | `#F3E1DC` | **7.30:1** | 4.5 | Pass |
| L16 | Secondary gold text ML on paper | `#895A15` | `#F7F0E2` | **5.24:1** | 4.5 | Pass |
| L17 | Secondary gold text GU on paper | `#7D581A` | `#F7F0E2` | **5.61:1** | 4.5 | Pass |
| L18 | Tertiary on paper | `#875B0C` | `#F7F0E2` | **5.23:1** | 4.5 | Pass |
| L19 | `ErrorLight` on paper | `#9A2B24` | `#F7F0E2` | **6.75:1** | 4.5 | Pass |
| L20 | `ErrorLight` on `ErrorContainerLight` | `#9A2B24` | `#F7E2DF` | **6.16:1** | 4.5 | Pass |
| L21 | `onSecondaryContainer` (Ink on OchreSoft, tonal button text) | `#1A1511` | `#E9D6AE` | **12.68:1** | 4.5 | Pass |
| L22 | Selected-cell secondary (`onMasthead` @86 % over masthead), ML / GU | `#F5DAD7`-ish | `#B3261E` / `#A63A1B` | **5.19 / 5.21:1** | 4.5 | Pass |
| L23 | `outline` / `ruleStrong` on paper (borders, arrows, hairline legend) | `#8E7F6A` | `#F7F0E2` | **3.43:1** | 3.0 | Pass (graphic) |
| L24 | `Ink` on PaperDeep | `#1A1511` | `#E6DBC8` | **13.22:1** | 4.5 | Pass |
| L25 | `Ochre` on paper (not used as text; `tertiary` is adjusted) | `#9C6A10` | `#F7F0E2` | 4.13:1 | 4.5 | N/A (never painted as text) |
| L26 | **HolidayWash on paper** (state fill + legend swatch) | `#F3E1DC` | `#F7F0E2` | **1.11:1** | 3.0 | **FAIL** (A11Y-14) |
| L27 | **Ochre masthead rule on masthead**, ML / GU (decorative 3 dp) | `#9C6A10` | `#B3261E` / `#A63A1B` | **1.40 / 1.38:1** | 3.0 | **FAIL if counted as UI** (A11Y-24) |
| L28 | Disabled arrow (`onSurfaceVariant` 38 % over paper) | `#B9B0A2` | `#F7F0E2` | **1.89:1** | — | Exempt (disabled), faint (A11Y-23) |
| L29 | Unselected `MonthChoice` border (`Line` 80 % over paper) | `#D4C9B4` | `#F7F0E2` | **1.45:1** | 3.0 | **FAIL boundary** (A11Y-23) |
| L30 | `FilledTonalButton` fill (OchreSoft) vs paper | `#E9D6AE` | `#F7F0E2` | **1.26:1** | 3.0 | **FAIL boundary** (label still 12.68:1) |
| L31 | `PaperDeep` badge fill vs paper | `#E6DBC8` | `#F7F0E2` | 1.21:1 | 3.0 | Informational (grouping only) |
| L32 | Hairline rules `Line` on paper | `#CBBFA9` | `#F7F0E2` | 1.60:1 | 3.0 | Decorative (A11Y-23) |
| L33 | `ErrorContainerLight` vs paper (banner boundary) | `#F7E2DF` | `#F7F0E2` | 1.10:1 | 3.0 | Informational (text 6.16:1) |

### Dark theme

| # | Pair (role) | Foreground | Background | Measured | Required | Verdict |
|---|---|---|---|---|---|---|
| D1 | Body ink `NightInk` on Night | `#F1E7D7` | `#14110E` | **15.37:1** | 4.5 | Pass |
| D2 | `NightInk` on NightPaper | `#F1E7D7` | `#1C1814` | **14.41:1** | 4.5 | Pass |
| D3 | `NightInk` on NightPaperHigh | `#F1E7D7` | `#26211B` | **13.04:1** | 4.5 | Pass |
| D4 | `NightInk` on NightPaperHighest (DateBadge) | `#F1E7D7` | `#312A23` | **11.54:1** | 4.5 | Pass |
| D5 | `NightInk` on NightHolidayWash | `#F1E7D7` | `#2D1D1A` | **13.17:1** | 4.5 | Pass |
| D6 | `NightInkMuted` on Night | `#C7BAA7` | `#14110E` | **9.86:1** | 4.5 | Pass |
| D7 | `NightInkMuted` on NightPaper | `#C7BAA7` | `#1C1814` | **9.25:1** | 4.5 | Pass |
| D8 | `onSurfaceVariant` on NightPaperHigh | `#C7BAA7` | `#26211B` | **8.37:1** | 4.5 | Pass |
| D9 | `onSurfaceVariant` on NightPaperHighest (DateBadge weekday) | `#C7BAA7` | `#312A23` | **7.41:1** | 4.5 | Pass |
| D10 | Primary ML dark on Night | `#E5A399` | `#14110E` | **8.97:1** | 4.5 | Pass |
| D11 | Primary GU dark on Night | `#DCA798` | `#14110E` | **9.00:1** | 4.5 | Pass |
| D12 | Primary ML dark on NightPaperHigh | `#E5A399` | `#26211B` | **7.61:1** | 4.5 | Pass |
| D13 | Primary GU dark on NightPaperHigh | `#DCA798` | `#26211B` | **7.64:1** | 4.5 | Pass |
| D14 | Primary ML dark on NightHolidayWash | `#E5A399` | `#2D1D1A` | **7.69:1** | 4.5 | Pass |
| D15 | Primary GU dark on NightHolidayWash | `#DCA798` | `#2D1D1A` | **7.72:1** | 4.5 | Pass |
| D16 | `onPrimary` Night on primary dark (ML / GU) | `#14110E` | `#E5A399` / `#DCA798` | **8.97 / 9.00:1** | 4.5 | Pass |
| D17 | `onMasthead` `NightInk` on NightVermilionDeep (masthead, section bands, selected cell) | `#F1E7D7` | `#3B1E1A` | **12.37:1** | 4.5 | Pass |
| D18 | Selected-cell secondary (`NightInk` @86 % over NightVermilionDeep) | blended | `#3B1E1A` | **9.49:1** | 4.5 | Pass |
| D19 | `NightOchre` masthead rule on NightVermilionDeep | `#E0B45F` | `#3B1E1A` | **7.83:1** | 3.0 | Pass (contrast reverses vs light) |
| D20 | Secondary ML dark on Night | `#E0C2A1` | `#14110E` | **11.13:1** | 4.5 | Pass |
| D21 | Secondary GU dark on Night | `#E4CAA6` | `#14110E` | **11.94:1** | 4.5 | Pass |
| D22 | Secondary ML / GU on NightPaperHigh | `#E0C2A1` / `#E4CAA6` | `#26211B` | **9.44 / 10.13:1** | 4.5 | Pass |
| D23 | Tertiary `NightOchre` on Night | `#E0B45F` | `#14110E` | **9.73:1** | 4.5 | Pass |
| D24 | `ErrorDark` on Night | `#F2B8B5` | `#14110E` | **11.02:1** | 4.5 | Pass |
| D25 | `ErrorDark` on `ErrorContainerDark` | `#F2B8B5` | `#4A211C` | **8.06:1** | 4.5 | Pass |
| D26 | `outline` on Night | `#7A6B58` | `#14110E` | **3.65:1** | 3.0 | Pass (graphic) |
| D27 | `outline` on NightPaperHigh | `#7A6B58` | `#26211B` | **3.09:1** | 3.0 | Pass (graphic) |
| D28 | `outline` on NightPaperHighest (not typically painted there) | `#7A6B58` | `#312A23` | 2.74:1 | 3.0 | Informational |
| D29 | **NightHolidayWash on Night** (state fill + legend swatch) | `#2D1D1A` | `#14110E` | **1.17:1** | 3.0 | **FAIL** (A11Y-14) |
| D30 | Disabled arrow (`onSurfaceVariant` 38 % over Night) | `#585148` | `#14110E` | **2.41:1** | — | Exempt (disabled), faint (A11Y-23) |
| D31 | Unselected `MonthChoice` border (`NightLine` 80 % over Night) | `#40372E` | `#14110E` | **1.62:1** | 3.0 | **FAIL boundary** (A11Y-23) |
| D32 | `FilledTonalButton` fill (NightPaperHigh) vs Night | `#26211B` | `#14110E` | **1.18:1** | 3.0 | **FAIL boundary** (text 13.04:1) |
| D33 | `NightLine` hairlines on Night | `#4B4136` | `#14110E` | 1.89:1 | 3.0 | Decorative (A11Y-23) |
| D34 | NightVermilionDeep masthead vs Night surface | `#3B1E1A` | `#14110E` | 1.24:1 | 3.0 | Informational (masthead boundary, large filled area) |
| D35 | `ErrorContainerDark` vs Night (banner boundary) | `#4A211C` | `#14110E` | 1.37:1 | 3.0 | Informational (text 8.06:1) |
| D36 | `NightInk` on primary dark (not a used pair — `onPrimary` is Night) | `#F1E7D7` | `#E5A399` | 1.71:1 | 4.5 | Informational / do not use |

**Bottom line on contrast:** every text-bearing role the app actually paints passes 4.5:1 in both themes, for both flavours, including red on holiday wash (5.12–5.17 light, 7.69–7.72 dark), selected cells, masthead white/cream, and error containers. The failures are *non-text state/UI* values: the holiday wash (1.11/1.17), the light masthead rule (1.40/1.38), the unselected month border (1.45/1.62), and tonal-button fill boundaries (1.26/1.18); the disabled tint (1.89/2.41) is exempt but faint. `readableOn` works as designed for text against `Paper`/`Night`; note its guard is checked against paper, not against `HolidayWash`/`PaperDeep`, yet those pairs still pass in light (5.17/4.73) because the wash/deep tones are close to paper.

---

## Verified-OK

These items were checked and are working as intended (so they are not findings):

1. **Text contrast, both themes/flavours** — see table: body 15.97/15.37; muted secondary 7.80/9.86; red primary 5.76–5.71 light / 8.97–9.00 dark; red on holiday wash 5.17–5.12 / 7.69–7.72; white on vermilion 6.54/6.48; dark masthead cream on maroon 12.37; selected-cell secondary 5.19–5.21 / 9.49; `ErrorLight`/`ErrorDark` 6.75/11.02; `DateBadge` weekday 6.46/7.41; `onSecondaryContainer` 12.68/13.04. `readableOn` is real and adjusts gold/saffron and ochre into text-compliant values; raw `Ochre` is never used as text (only `tertiary` adjusted `#875B0C`).
2. **Theme wiring** — light/dark/system modes work (`CalendarTheme.kt:72–76`); the runtime derives masthead/onMasthead/mastheadRule as separate deep-maroon/cream/gold roles in dark (`84–103`), so dark filled surfaces no longer rely on the light-salmon `primary` (this was a real fix; bytecode-free static read confirms the roles are used consistently at `CalendarTopBar`, `DayCell`, `DayDetailSheet`, `PrintSectionTitle`, `HolidayBadge`, `SettingsScreen` check icon).
3. **Decorative icons are silent** — every decorative `Icon` has `contentDescription = null`: top-bar calendar glyph (`CalendarTopBar.kt:86–91`), three bottom-tab icons (`CalendarBottomBar.kt:118–123`), Today-strip chevron (`TodayStrip.kt:88–93`), "Go to today" icon (`CalendarScreen.kt:136–141`), search icon (`FestivalsScreen.kt:178–183`), festival-row chevrons (`FestivalsScreen.kt:313–318, 402–407`), error/empty icons (`ErrorStates.kt:59–63, 115–120`; `EmptyStateCard.kt:52–57`), check icons (`SettingsScreen.kt:277–282`, `MonthYearPickerDialog.kt:216–221`), bottom-nav decorations. No decorative icon was found with a stray description.
4. **Icon-only controls are labelled and 48 dp+** — top-bar Back/Settings (`CalendarTopBar.kt:71–80, 124–134`, `Modifier.size(48.dp)`); month arrows (`TodayStrip.kt:347–361`, 48 dp, enabled state); picker year arrows (`MonthYearPickerDialog.kt:96–106, 127–137`, 48 dp); day-page back/share/favourite (`DayDetailSheet.kt:114–123, 133–148, 149–163`, 48 dp); banner dismiss (default 48 dp IconButton, `ErrorStates.kt:80–86`); search clear (`FestivalsScreen.kt:205–215` — source `.size(40.dp)` but Material3 1.4.0 `IconButton` applies `minimumInteractiveComponentSize()` inside; bytecode `MinimumInteractiveModifierNode.measure` reports `max(child, 48 dp)`, so the touch target is 48 dp; verify visually). All descriptions are localised via `strings.text`.
5. **Other touch targets** — bottom-nav items `heightIn(min = 58.dp)` + `windowInsetsPadding(navigationBars)` (`CalendarBottomBar.kt:96–106, 57–59`); Settings `ChoiceRow` `heightIn(min = 52.dp)` (`SettingsScreen.kt:247–257`); month title centre `heightIn(min = 54.dp)` full remaining width (`TodayStrip.kt:296–305`); festival index rows ≈65 dp (10+45+10; `FestivalsScreen.kt:341–350`); month section headers ≈70 dp (`FestivalsScreen.kt:286–295`); month-picker choices `heightIn(min = 48.dp)` (`MonthYearPickerDialog.kt:184–194`); Select/Cancel `heightIn(min = 48.dp)` + M3 Surface min (`160–171`); "Go to today" `heightIn(min = 44.dp)` is lifted to 48 dp by M3 `Surface`'s min-interactive modifier (verified the clickable `SurfaceKt$Surface$2/3/4` classes reference `minimumInteractiveComponentSize`); `EmptyStateCard` action `heightIn(min = 48.dp)`; ErrorCard Retry tonal button 48 dp. Day cells are ≥48 dp at ≥358 dp width (narrow-phone exception is A11Y-20).
6. **Day-cell semantics** — `DayCell.kt:185–193`: clickable with `role = Role.Button`, `onClickLabel = "Open day details"` localised, `semantics(mergeDescendants = true)` with `contentDescription = description` and `selected = isSelected`. Description includes Gregorian date, traditional date, weekday, "today" when applicable, "public holiday" when `day.isHoliday`, and **all** festival names; selected is exposed via semantics (not only colour). The 7-column reading order is row-major in composition order. (Issues: weekday duplication/omissions in A11Y-21; collection semantics in A11Y-22; bilingual in A11Y-07.)
7. **Merged interactive rows** — Compose Foundation 1.9.4 `AbstractClickableNode.getShouldMergeDescendantSemantics()` exists (bytecode confirmed), so `clickable`/`selectable` merges descendants for: bottom tabs, settings rows, month choices, day cells, Today strip, Today hero, month title centre, month section headers, FestivalIndexRow, and the explicit `FestivalRow` (unused). FestivalIndexRow has no custom contentDescription but its text is merged; FestivalRow (unused) has an explicit merged description and remains correct if wired up.
8. **Selection/state semantics that do work** — bottom tabs `selectable(selected = …, role = Role.Tab)` (`CalendarBottomBar.kt:99–105`); Settings sections `selectableGroup()` (`SettingsScreen.kt:227–232`) with `selectable(selected, role = Role.RadioButton)` rows (`251–257`); month picker `selectable(selected, role = Role.RadioButton)` (`MonthYearPickerDialog.kt:188–194`) with heading on the dialog title (`77–84`); favourite `IconToggleButton(checked = …)`; month/picker arrows `enabled = …`; day cells `selected`; error/empty titles `heading = true`; loading skeletons `liveRegion = Polite` + contentDescription (`LoadingSkeletons.kt:64–67, 116–119, 153–156`); global error banner `liveRegion = Polite` (`ErrorStates.kt:51`).
9. **No permissions / minimal manifest** — `AndroidManifest.xml` declares no `<uses-permission>` (matches "fully offline; no internet or location permission" copy); only `MainActivity` is exported (true) with MAIN/LAUNCHER; no services/providers/receivers; `enableOnBackInvokedCallback="true"`; `windowSoftInputMode="adjustResize"`; `supportsRtl="true"` (harmless, no RTL locale); `targetSdk 36`, `minSdk 26`.
10. **Backup rules match the real files** — `allowBackup = true`; `backup_rules.xml` and `data_extraction_rules.xml` include `database/calendar.db` (matches `CalendarDatabase.kt` `DATABASE_NAME = "calendar.db"`) and `file/datastore/` (matches the `calendar_settings` Preferences DataStore at `SettingsRepository.kt:27–29`). Backup intentionally covers favourites/settings/seed; no secrets.
11. **Motion / remove-animations** — no custom animations, no infinite transitions, no shimmer: `LoadingSkeletons.kt:28–31` static boxes; grep for `animate`/`rememberInfiniteTransition`/`AnimatedVisibility` in `ui/` returns nothing; only standard Material ripples and Navigation Compose's framework transitions, which follow the system animator scale. "Remove animations" is satisfied in practice. (The docs still mention a "M3 bottom-sheet entrance" that no longer exists — the day page is now a full-screen `Dialog`, `DayDetailSheet.kt:90–97`.)
12. **Edge-to-edge / insets where implemented** — top bar `statusBarsPadding()` (`CalendarTopBar.kt:65`), bottom bar `windowInsetsPadding(WindowInsets.navigationBars)` (`CalendarBottomBar.kt:58`), day sheet `statusBarsPadding()` on header (`109`) and `navigationBarsPadding()` on scroll content (`174`), Scaffold inner padding consumed (`IndiaCalendarApp.kt:109–114`); search IME is the remaining gap (A11Y-31).
13. **Copy catalogue completeness/parity** — both `AppCopy` instances define every field; `CalendarNames` requires 12 months/7 weekdays; all format strings checked for matching `%1$s/%1$d` placeholders between native/English (`holidaysCount`, `festivalsCount`, `daysCount`, `openMonth`, `sunriseSunsetReference`, `dayDataStatus`, `panchangFootnote`); `Locale.ROOT` prevents accidental locale changes in `String.format`; `uppercase()` is locale-invariant; `pairCopy` keeps one-sided panchang values visible (all 1,096 days have both scripts for tithi/paksha/nakshatra/traditional date). English copy is consistent between flavours apart from the flavour-specific native names.
14. **Language switch behaviour** — `AppStrings` is rebuilt from `AppSettings.languageMode` immediately (`IndiaCalendarApp.kt:60–72`); both `NATIVE` and `ENGLISH` are complete for labels (subject to the bilingual gaps A11Y-07, date/plural issues); `secondary()` suppresses an identical English secondary, so rows like "English"/"English" do not duplicate (`AppStrings.kt:40–45`, `CopyText.kt:54`); the bottom bar and `CopyText`-based screens (Settings, Error/Empty cards, FestivalIndexRow, TodayStrip dates) correctly show native + English in bilingual mode.
15. **Search matching is script-independent** — `CalendarViewModel.kt:169–176` filters against both `nameNative` and `nameEnglish` with `ignoreCase`, so an English query works in native mode and vice versa; filter ALL/HOLIDAYS/CULTURAL logic is correct (`178–182`) and the filtered list is the source of the count. (Accessibility of the field/filter is A11Y-03/04/05.)
16. **Weekday abbreviations at large text are a good pattern** — `MonthGrid.kt:139–145` shows `weekdayTiny` only when `fontScale >= 1.25` while retaining `contentDescription = fullLabel`; `weekdayTiny` (`AppStrings.kt:100–111`) gives real regional initials ("ഞാ", "തി", … / "ર", "સો", …), not clipped words. Visually cryptic but semantically complete; it is the pattern the third/fourth grid lines should have followed instead of disappearing (A11Y-02).
17. **Locale fallback is deterministic** — `appCopyFor(regionId, uiLocale)` (`Copy.kt:457–462`) picks the flavour catalogue and falls back by UI locale; no crash on unknown ids. Both product flavours set `UI_LOCALE`/region/dataset ids correctly in `build.gradle.kts:42–64`; the app label is native per flavour.
18. **Accessibility settings that are OS-level** — colour correction/colour blindness and greyscale are handled by the display; the app's only colour-only state is the holiday wash (A11Y-14). High-contrast text/bold text are not honoured (A11Y-25), but remove-animations is (item 11); no custom view drawing that would bypass Compose semantics was found.

---

*Prepared as a read-only audit. Contrast numbers are reproducible via `D:\Calendar\.tmp\a11y-m3\contrast.py`; dataset counts via Python over `content/*/calendar-2027.json`; line numbers refer to the `D:\Calendar` working tree at commit `4fe4e00`.*
