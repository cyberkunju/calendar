# UI/UX & visual audit — India Calendar 2027, v1.1.3

**Audit date:** 2026-12-25  
**Target:** both flavours (Malayalam `#B3261E`, Gujarati `#A63A1B`), v1.1.3, git `4fe4e00`  
**Scope:** read-only review of all UI code under `android/app/src/main/java/com/bharatcalendar/ui/**`, all 12 PNGs in `screenshots/`, the 10 unique v1.1.3 emulator captures plus the launcher capture, and the v1.1.2 device captures as a baseline. No source or Gradle changes were made. All paths below are repository-relative unless noted; line numbers refer to the audited `4fe4e00` tree.

**Evidence notes**

- Device captures are Android 16 / API 36 at 1080×2400, **420 dpi ⇒ ≈411×914 dp**, with a 3-button system navigation bar. That is not a 360 dp phone; narrower phones are untested and will be tighter than the captures.
- `releases/v1.1.3/device-screenshots/gujarati-01-launch.png` is **not a normal dark launch**. It is the persisted **Dark + English + Extra-large (1.30×)** state: the same selections are visible in `settings-xl.png`, and the grid has the two-line Extra-large cell shape with no tertiary rows (`DayCell.kt:69`). Read its "launch" filename with that in mind; it is the best real-device proof for the Extra-large defects below.
- The rendered `screenshots/*` are mixed-vintage. Only the four calendar light/dark images were regenerated in `a2b29ec` (2026-12-25 04:04). `malayalam/gujarati-calendar-large-text.png` and **all** Today/Festivals/Settings renders were last touched on 2026-11-02 (commits `3880412` / `7f00c2e`), before the v1.1.3 grid-fitting and masthead changes. Treat them as indicative, not final-build proof.
- The release notes for v1.1.3 present `"അമാവാ / സി"` and `"പൗർണ്ണ / മി"` as a fix and claim "large text (1.30× verified)". This audit treats both claims as contradicted by the rendered XL images and the real XL device capture.

---

## Summary

The concept is strong and visibly not a generic AI dashboard: the warm paper, flat vermilion masthead with ochre rule, ruled seven-column table, editorial serif display type and custom page icons read as a printed regional almanac. The palette is engineered rather than guessed, and the dark "lamp edition" is a genuine improvement in v1.1.3. **The build is not yet UI/UX sign-off quality**: it loses core information in Extra-large mode, cuts the calendar and legend at the first viewport on the tested device, overlays system navigation on the day page's provenance text, breaks Malayalam festival names mid-word, and carries a cluster of visible English/native pluralisation and localisation defects.

**Findings: 32 total — 1 Critical, 10 High, 15 Medium, 6 Low.**

The five things I would fix before calling this release visually done:

1. **Extra-large text silently removes festival, special-tithi and nakshatra information from the month grid** — non-holiday festivals become indistinguishable from ordinary days (UI-01).
2. **The month is not visible at a glance on the actual device**: five-week months lose the bottom of the fifth row and the whole legend; six-week months (Jan 2027) lose 24–31; even the rendered 411×891 sheets cut the legend mid-line (UI-04).
3. **The full-screen day page is still a `Dialog` with its own window**, so system navigation buttons sit on top of the provenance text and the status-bar icons drop to 2.38:1 contrast (UI-02, UI-03).
4. **Malayalam grid names still break inside the word and ellipsize** (`അമാവാ/സി`, `മകരവിള/ക്ക്`, `ഗുരുവാ/യൂർ ഏ…`), despite the v1.1.3 "text no longer truncated" claim (UI-05).
5. **Copy correctness**: "1 festivals · 1 holidays" / "1 അവധികൾ" / "1 તહેવારો · 1 રજાઓ", "Key dates 25 નાતാല" in English mode, and Gujarati Settings showing Malayalam "Contents" copy (UI-07–UI-09).

**v1.1.2 → v1.1.3 regression check:** I found no newly introduced visual regression in the four re-rendered screens. The dark masthead is markedly better (deep maroon replaces the pale-salmon bar; see `v1.1.2/gujarati-09-festivals-dark-xl.png` vs the v1.1.3 code/captures). The grid change traded visible ellipses for mid-word two-line breaks and longer cells; it did not solve legibility. The day-page status/nav problems, orphan "At sunrise" row, duplicate festival blocks, pluralisation, native-script key-date leak and below-fold legend all pre-date v1.1.3 (they are visible in `v1.1.2/malayalam-05-day-page.png` / `malayalam-01-launch.png`). The new month-start banner is a useful idea but is unlabelled (UI-22).

---

## Critical

### UI-01 · Critical — Extra-large text erases the almanac layer and all non-holiday festival cues from the month grid

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/components/DayCell.kt:69, 145–169, 232–259`; `.../components/MonthGrid.kt:60, 140`.
- **What is wrong:** `showTertiary = density.fontScale < 1.3f`; at Extra-large (1.30×) the tertiary `Text` is simply not composed. That hides festival names, Purnima/Amavasya, and nakshatras. No replacement marker is drawn. `containerColor` only changes for selected or holiday cells, so a non-holiday festival day (e.g. Makaravilakku, Guruvayoor Ekadashi, Vasi Uttarayan) becomes visually identical to an ordinary day. The design contract itself (`docs/ui-redesign-research.md:210, 268, 477`) specifies a 6×6 dp red square + legend as the Large-text fallback for exactly this reason. At ≥1.3× the subtle holiday wash is also the only remaining state cue.
- **Evidence:** In `screenshots/malayalam-calendar-large-text.png` and `gujarati-calendar-large-text.png` every cell has only two lines (civil numeral + traditional day); no festival name, no nakshatra, no festival marker survives. On the real Extra-large capture `gujarati-01-launch.png`, 25 Dec reads only `25 / વદ 2`; "Christmas" is absent from the cell, and no nakshatra appears anywhere in the grid. In the Malayalam XL render, 21 Nov (Guruvayoor Ekadashi) looks like an ordinary Saturday even though it is in the key-date strip. `docs/device-testing.md` records "tertiary lines hidden" as passing, and the release notes call 1.30× "verified"; no real-device capture named as XL Calendar validates this loss.
- **Suggested fix:** Do not make essential content a pure function of `fontScale`. At fontScale ≥1.3 keep a compact non-text marker on every festival/observance day (red 6×6 square or corner flag, plus a stronger holiday cue) and keep the legend visible. At combined font scale ≥1.6 (or width <320 dp) switch to the vertical month index described in the research contract (§7.2) so names remain in the list. Add device tests for 411×914 and 360×800 at XL; regenerate the stale XL renders and correct the release-note claim.

---

## High

### UI-02 · High — Day detail paints its provenance text underneath the system navigation buttons

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/screens/DayDetailSheet.kt:90–97, 103–175, 169–176`.
- **What is wrong:** The "full-screen day page" is still a `Dialog` with `decorFitsSystemWindows = false`; its content is drawn edge-to-edge in a separate window. `navigationBarsPadding()` is applied **inside** the scrolling `Column` (after `.verticalScroll(...)`, line 172 then 174), so it only adds space at the very end of the scroll range, not around the visible viewport. At scroll-top the 3-button system nav glyphs are composited over the last three lines of provenance.
- **Evidence:** `releases/v1.1.3/device-screenshots/malayalam-02-day.png` and `malayalam-03-day-fav.png` (identical in `v1.1.2/malayalam-05-day-page.png`). Cropping y=2140–2400 shows the triangle, circle and square sitting directly on "അടിസ്ഥാനത്തിൽ തയ്യാറാക്കിയതാണ്…" and the "Thiruvananthapuram അടിസ്ഥാനമാക്കിയതാണ്" line. The text is not missing — it is unreadable at rest, and the system controls have no clean surface.
- **Suggested fix:** Promote the day page to a real navigation destination (`day/{epochDay}`, as already planned in `docs/ui-redesign-research.md` §3.6) so it inherits the activity window and Scaffold insets. If it must stay a dialog, apply `WindowInsets.navigationBars` padding to the viewport container outside `.verticalScroll`, give the nav-bar region an opaque surface, and consume the insets before scrolling. Verify all three navigation modes (3-button, 2-button, gesture).

### UI-03 · High — Day detail status-bar icons are dark charcoal on vermilion (2.38:1), while every other screen uses white icons

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/screens/DayDetailSheet.kt:90–97`; `.../ui/theme/CalendarTheme.kt:110, 126–142`.
- **What is wrong:** `ApplySystemBarAppearance` sets `isAppearanceLightStatusBars = false` on the **activity** window via `LocalView`, but the day page is a separate `Dialog` window that never gets this call. The system therefore draws dark status icons on the vermilion header.
- **Evidence:** `malayalam-02-day.png` / `malayalam-03-day-fav.png` top strip: time and Wi-Fi/battery glyphs are `rgb(72,15,12)` on `rgb(179,38,30)` = **2.38:1**; the same colour pair in `malayalam-01-calendar.png` uses white icons = **6.54:1**. `gujarati-01-launch.png`, `settings-xl.png` and all main routes have light icons. The day page's own back/share/star icons are white, so the dark system row looks accidental and is barely legible.
- **Suggested fix:** Same route fix as UI-02 (best: the dialog window disappears). Otherwise call `WindowCompat.getInsetsController(dialogWindow, decorView).isAppearanceLightStatusBars = false` in a `SideEffect` owned by the dialog content, and add a screenshot assertion that status icons are light on every top-level page. Also align the header's bottom rule with `accents.mastheadRule` rather than the secondary colour.

### UI-04 · High — The first calendar viewport cuts the month table and hides the legend; six-week months lose two whole weeks

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:96–101, 119–150, 168–199`; `.../ui/IndiaCalendarApp.kt:101–113, 119–122`; `.../components/MonthGrid.kt:159–200`.
- **What is wrong:** The page is a `verticalScroll` Column, so content is reachable, but the initial viewport above the reserved bottom bar is too short for the fixed chrome. On the tested device the table starts ≈370 dp down and the bottom bar starts ≈800 dp down (≈430 dp available); the traditional-month banner + weekday row consume ≈60 dp, and five 86 dp rows need 430 dp, so the grid needs ≈490 dp. Result: only four full rows show, the fifth is cut horizontally at the nav-bar boundary, and the legend (≈70 dp) is entirely below the fold. `gujarati-02-calendar.png` shows only the tops of 27–31; `malayalam-01-calendar.png` shows only the tops of 27–31 with no legend. For January 2027 (`malayalam-05-jan2027.png`, six rows + an extra 44 dp "Go to today" row), 24–31 are completely invisible. In the 411×891 renders the fifth row fits, but the legend's first line is still cut by the bottom bar: `gujarati-calendar-light.png` shows only the top sliver of a legend glyph at ≈2478 px before the bar starts at ≈2500 px, and `malayalam-calendar-light.png` shows just the first of three legend rows. There is no fade, scroll hint, sticky legend or summary row to tell the user the month continues.
- **Evidence:** `gujarati-02-calendar.png`, `malayalam-01-calendar.png`, `malayalam-05-jan2027.png`, both `*-calendar-light.png` renders. The bottom bar does **not** z-overlap content in the main Scaffold; the viewport is clipped at its top edge. That distinction matters for the fix: this is a fit/priority problem, not a z-order bug.
- **Suggested fix:** Treat "whole month + legend visible at first glance" as the primary constraint on 411×914 and 360×800. Collapse/merge the Today strip with the "Go to today" action (one ruled row, 48–56 dp, as the research contract §3.2 already asks), trim the era/stat block to two lines, and tighten 8–10 dp of pre-grid spacing. Put the legend in one horizontal read-only strip above the grid or pin it directly above the bottom bar so it cannot fall below the fold. If a six-row month still cannot fit, reduce non-essential chrome or make rows nearer 76 dp, and add a bottom fade/chevron affordance. Keep the bottom-bar reservation; do not overlap it.

### UI-05 · High — Festival names still break inside words and elide; the v1.1.3 "no truncation" claim overstates the result

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/components/DayCell.kt:48–50, 118–169, 232–247`; `.../components/MonthGrid.kt:159–200`.
- **What is wrong:** `tertiaryMaxLines = if (tertiaryIsRed && !tertiaryFits) 2 else 1`, then `maxLines = 2, overflow = TextOverflow.Ellipsis`. Compose breaks long single words at grapheme boundaries because the cell is only ≈56 dp wide with 11 sp bold type. Multi-line wrapping therefore produces mid-word splits for exactly the flagship observances. Long names that still don't fit are ellipsized, contradicting the KDoc "Nothing is silently ellipsized" and the contract's "never truncated to an unreadable fragment" (§8.2).
- **Evidence:** `malayalam-01-calendar.png`: 8 Dec `അമാവാ` / `സി`; 24 Dec `പൂർണ്ണ` / `മി`; `malayalam-05-jan2027.png`: 15 Jan `മകരവിള` / `ക്ക്`; `screenshots/malayalam-calendar-light.png`: 8 Nov `ദീപാവ` / `ലി`, 9 Nov `അമാവാ` / `സി`, 21 Nov `ഗുരുവാ` / `യൂർ ഏ…` (cropped at 235×280). The release notes cite these splits as a fix; visually they read as damage to the word, not a typographic wrap. The topbar "Key dates" strip does contain the full name for the first four, but a fifth festival would have no full-name fallback on the calendar.
- **Suggested fix:** Never wrap a single lexeme across lines in a 56 dp cell. Choose one of: (a) a curated short grid label per festival (2–6 graphemes) plus the full name in the key-date strip and day page; (b) a red square/marker when the full name does not fit on one line, as the contract specifies; or (c) make the grid wider by allowing horizontal scroll on small phones. If a name is ellipsized, enforce the "not shorter than 10 characters" rule and always provide the full name in the visible key-date strip. Add a screenshot unit test for every festival name that contains a single long compound; remove the "nothing is silently ellipsized" comment and reword the release note.

### UI-06 · High — An orphan "At sunrise" row appears with no value after the panchang table on Today and every Day detail page

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/screens/TodayScreen.kt:104–113`; `.../screens/DayDetailSheet.kt:188–197`.
- **What is wrong:** Both screens unconditionally render `strings.copy.atSunrise` as a standalone `Text` after the Tithi/Paksha/Nakshatra rows. It is meant as a qualifier ("values at sunrise"), but visually it is a label with no value, styled like a table row label (`labelSmall`), immediately before the next red section band. If `panchangCopy` is null, the whole Panchang section becomes a red band followed only by this dangling text. `panchangUnavailable` exists in `Copy.kt` but is never used here.
- **Evidence:** `screenshots/malayalam-today-light.png` and `gujarati-today-light.png`: after the Nakshatra row, `സൂര്യോദയ സമയത്ത്` / `સૂર્યોદય સમયે` sits alone above a new double rule and the sunrise/sunset band. `malayalam-02-day.png`: same on the real device at y≈993 px, directly under `പുനർതം`. It looks like a missing/blank data value and invites the user to wonder what failed.
- **Suggested fix:** Delete the standalone Text. Append the qualifier to the Panchang band or a caption under it (e.g. "Values at sunrise · calculated for Thiruvananthapuram"), or make the row labels "Tithi (at sunrise)" etc. When `panchangCopy?.isEmpty != false`, show `panchangUnavailable` instead of the rows and the orphan label. Add a screenshot assertion that no table row label is rendered without its value.

### UI-07 · High — Singular counts are pluralised in English and both native languages, including on the first screen

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/copy/Copy.kt:218, 239, 364, 385`; `.../ui/copy/AppStrings.kt:148–150`; usage `.../ui/screens/CalendarScreen.kt:264–273`, `.../ui/screens/FestivalsScreen.kt:98, 308`.
- **What is wrong:** The format strings are fixed plurals (`%d festivals`, `%d holidays`, `%d ഉത്സവങ്ങൾ`, `%d അവധികൾ`, `%d તહેવારો`, `%d રજાઓ`) with no singular path. Malayalam/Gujarati also use the plural form after numerals >1, so the 1 case needs its own singular noun; "1 അവധികൾ" / "1 તહેવારો" is ungrammatical. English "1 festivals · 1 holidays" is visually prominent.
- **Evidence:** `gujarati-01-launch.png` (English, December 2026): `1 festivals · 1 holidays`; the same capture's key strip and today header contradict it with one Christmas. Rendered native November: `2 ഉത്സവങ്ങൾ · 1 അവധികൾ` and `8 તહેવારો · 3 રજાઓ`; rendered Gujarati Festivals: February 2027 `1 તહેવારો ›`; Malayalam Festivals: `2 ഉത്സവങ്ങൾ ›` okay but any single-event month will show the plural. `FestivalsScreen.kt:98` repeats the bug in the count line for a 1-result search/filter.
- **Suggested fix:** Replace the flat `Copy` entries with singular/plural variants (e.g. `festivalsCountOne` / `festivalsCountMany`, `holidaysCountOne/Many`, native equivalents) or a `pluralize(count, one, many)` helper; use `Locale.ROOT` formatting. Unit-test 0, 1, 2 for all six noun/count pairs in all three modes and both flavours.

### UI-08 · High — English mode leaks native-script key dates and drops the era name

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/screens/CalendarScreen.kt:248–263`.
- **What is wrong:** `highlights` is built unconditionally from `festival.nameNative`, so in English mode the key-date strip mixes English UI with Gujarati/Malayalam names. Separately, the English `era` line joins only numeric years (`yearsEnglish.joinToString("–")`) and month names, so the English reader sees `2083 · Kartak – Magshar` with no "Vikram Samvat"; native gets `વિક્રમ સંવત ૨૦૮૩`. The same resolution path runs for every month.
- **Evidence:** `gujarati-01-launch.png` (English): `Key dates 25 નાતાલ` in the middle of an otherwise English screen; era line `2083 · Kartak – Magshar`. The no-festival English MonthEraAndStats math is the same in every month. Native mode correctly shows native names, so this is mode-resolution, not data.
- **Suggested fix:** Build highlights from `strings.text(strings.festivalName(festival))` (and in BILINGUAL optionally add the English secondary); add an English era-name field (`Vikram Samvat` / `Kollavarsham`) to the data mapping and prepend it in `yearsEnglish`. Add a test that English mode never emits native-script UI strings except the dataset's native date/tithi content the product explicitly keeps native.

### UI-09 · High — Gujarati native/bilingual Settings shows Malayalam "Contents" text

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/screens/SettingsScreen.kt:152, 160, 292–298`.
- **What is wrong:** `contentsCopy(info, strings)` returns `Copy(native = "${info.festivalCount} ഉത്സവങ്ങൾ · $dayCount ദിവസങ്ങൾ", english = "${…} festivals · ${…} days")` — Malayalam is hard-coded for **both** flavours. In the Gujarati app, NATIVE and BILINGUAL mode therefore show Malayalam in the "સામગ્રી" / Contents row. The existing `AppCopy.datasetContents` and `daysCount`/`festivalsCount` entries are not used. The English branch also bypasses the pluralisation helper.
- **Evidence:** Code inspection only; the row is below the fold in `settings-reset.png` (the capture ends at "ચકાસણી" before "સામગ્રી" / Coverage / Contents), which is itself a coverage gap. For `gujarati-2027.2` the rendered string would be `93 ഉത്സവങ്ങൾ · 1096 ദിവസങ്ങൾ` under a Gujarati section band.
- **Suggested fix:** Put the full format in `Copy` (or resolve with `strings.copy.datasetContents` style plus plural-aware `festivalsCount` / `daysCount`) so Gujarati gets `93 તહેવારો · 1096 દિવસો`. Scroll to and capture the dataset + About region in native Gujarati as part of QA.

### UI-10 · High — Several primary controls are below the 48 dp minimum touch target

- **Where:**
  - `.../screens/FestivalsScreen.kt:174–222` — search row: `BasicTextField` is one body-large line (24 dp); the Row is ≈24 dp tall with no clear button, ≈40 dp once the clear button appears. `:204–215` — clear button is `Modifier.size(40.dp)`.
  - `.../screens/FestivalsScreen.kt:235–267` — filter tabs: `padding(top = 8.dp)` + 17 dp label + 5 dp spacer + 1–2 dp rule ≈ 31–34 dp; no `heightIn(min = 48.dp)`.
  - `.../screens/CalendarScreen.kt:132–135` — "Go to today" `heightIn(min = 44.dp)`.
  - `.../screens/TodayScreen.kt:161–164` — "View month" `heightIn(min = 44.dp)`.
  - `.../screens/DayDetailSheet.kt:262–264` — "View month" TextButton has no min height (M3 default 40 dp).
  - `.../components/ErrorStates.kt:153–160` — Retry / Dismiss rely on the M3 40 dp button default.
- **What is wrong:** These are the main ways to clear a search, switch festival category, jump to today, or leave the day page; several are 40–44 dp tall and the filter tabs are ~33 dp. The footer and month arrows are 48 dp; the search and filter rows are the outliers. `docs/ui-redesign-research.md` §3.4 asks for a 56 dp search box and 48 dp filter cells; `docs/ui-api.md` says 48 dp minimum.
- **Evidence:** Code sizes above; visual height on `malayalam-06-search.png`: All/Holidays/Cultural labels occupy roughly y=330–361 px with the underline at y≈397 px, inside a row only ≈90 px (≈34 dp) tall; search text has no enclosing border/height. Rendered Festivals shows the same thin rows.
- **Suggested fix:** Make the search control a 56 dp tall ruled box; make clear 48×48; give each filter tab `heightIn(min = 48.dp)` and ideally a full-height hit area; raise Go to today, Today View month, Day View month to `heightIn(min = 48.dp)` (52 dp for the two primary CTAs); give error actions 48 dp. Add a lint/unit check or a manual 48 dp overlay capture.

### UI-11 · High — Public-holiday state relies on colour alone and on a wash that is only 1.11:1 against the paper

- **Where:** `android/app/src/main/java/com/bharatcalendar/ui/components/DayCell.kt:71–76, 83–87, 145–155`; `.../components/MonthGrid.kt:217–224`; `.../ui/theme/CalendarColors.kt:41, 57`.
- **What is wrong:** A holiday cell differs from an ordinary festival cell only through `HolidayWash` (`#F3E1DC` on `#F7F0E2` = **1.11:1**; dark `#2D1D1A` on `#14110E` = **1.17:1**). The festival name is the same red as non-holiday festivals, and the design contract's second cue — a 1 dp vermilion inset left edge (§3.2/§8.2: "wash + left rule + named in the legend") — is not implemented. The only other place the distinction is named is the legend, which is below the fold (UI-04) and whose holiday swatch is the same low-contrast 11 dp wash square. In Extra-large mode (UI-01) the wash is literally the only remaining cue.
- **Evidence:** Rendered `gujarati-calendar-light.png`: 9–11 Nov wash is barely warmer than paper; dark render `gujarati-calendar-dark.png`: 9–11 Nov wash is nearly indistinguishable from `#14110E`, only a slight reddish hint. The legend's second/third rows are not even in the initial viewport. `DayCell.kt` has no left-edge rule or pattern; only `containerColor` changes.
- **Suggested fix:** Add a non-colour holiday cue that survives at 56 dp: 2–3 dp vermilion left inset rule (as contracted), plus a small "PH"/native abbreviation or a diagonal/hatched square when the name is not shown. Strengthen the wash so it is clearly perceptible (aim for a visible surface delta, not WCAG text thresholds) and give the legend swatch a 1 dp border. Keep public-holiday wording in the content description (already present). Test in bright light, dark mode, and XL.

---

## Medium

### UI-12 · Medium — English mode duplicates the title in a second all-caps line on every major screen

- **Where:** `.../components/CalendarTopBar.kt:52–55, 109–118`; `.../components/TodayStrip.kt:169–174, 309–325`; `.../screens/FestivalsScreen.kt:320–325`; `.../screens/DayDetailSheet.kt:309–314`.
- **What is wrong:** The "English eyebrow" is rendered unconditionally, even when the primary title is already English. In native-script modes (NATIVE and BILINGUAL) this is a pleasing bilingual pairing; in ENGLISH it becomes literal repetition.
- **Evidence:** `gujarati-01-launch.png` (English): top bar `Gujarati Calendar 2027` then `GUJARATI CALENDAR 2027`; month masthead `December 2026` then `DECEMBER`; key strip sentence uses English but the English month under the title is redundant. `malayalam-06-search.png`: `September 2027` in the large heading and immediately `SEPTEMBER 2027` in tracked red caps, plus `2027` in the count row (three mentions of the year in one viewport). Rendered `malayalam-today-light.png` in English would show `November 2026` + `NOVEMBER 2026`.
- **Suggested fix:** Gate the secondary eyebrow on `strings.mode != AppLanguageMode.ENGLISH` (or replace it with a meaningful descriptor such as "Malayalam era" / a decorative rule). In English, keep the top-bar title only once and let the masthead breathe. Keep the bilingual eyebrow for NATIVE/BILINGUAL where it adds value.

### UI-13 · Medium — English mode falls back to system sans, losing the Noto Serif print identity

- **Where:** `.../ui/theme/NativeFont.kt:13–16`; usages `.../components/CalendarTopBar.kt:99–108`, `.../components/TodayStrip.kt:162–168, 309–317`, `.../components/PrintAlmanac.kt:42–46, 107–114`, `.../screens/FestivalsScreen.kt:297–305, 375–381`.
- **What is wrong:** `NativeSerif` contains only Noto Serif Malayalam/Gujarati faces (regular + bold). Latin strings styled with it fall back to the platform sans. Consequently the large month, festival titles, top-bar title and section bands are serif/print-like in native mode and generic sans in English mode — two different products depending on language. (Latin microlabels intentionally use sans; that is fine. The hero/serif roles are the issue.)
- **Evidence:** Native render `malayalam-calendar-light.png`: `നവംബർ 2026` and festival names are clearly Noto Serif; English `gujarati-01-launch.png`: `December 2026`, `Gujarati Calendar 2027` are a plain sans; `malayalam-06-search.png`: `Festivals`/`September 2027` sans, alongside the still-native day labels. The raked red caps eyebrow is the only remnant of the print voice in English.
- **Suggested fix:** Bundle a matching Latin serif (e.g. Noto Serif Regular/Bold, OFL) in `NativeSerif`, or define a `DisplaySerif` family that uses the Latin serif for English and the Indic serif per flavour for native, with a real fallback chain. Keep body/UI copy on sans; test English October/November long month names and festival titles in both weights.

### UI-14 · Medium — Bilingual mode is unverified and its filter tabs are designed to ellipsize; the month picker stays native-only

- **Where:** `.../ui/copy/AppStrings.kt:59–64, 68–74`; `.../screens/FestivalsScreen.kt:251–258`; `.../components/MonthYearPickerDialog.kt:207–214`.
- **What is wrong:** In BILINGUAL, `compact()` concatenates `"$native · $english"` into a single string. `FilterTabs` puts three of these into equal thirds (`Modifier.weight(1f)`), at 13 sp, `maxLines = 1`, `overflow = Ellipsis`. On the tested 411 dp width each tab gets ≈130 dp; `"സാംസ്കാരികം · Cultural"` / `"સાંસ્કૃતિક · Cultural"` at 13 sp plus tracking is wider than that, so the longest tab will be truncated; "അവധികൾ · Holidays" is borderline. Separately, month-picker cells call `strings.monthName()` which returns native only in BILINGUAL, while the dialog title and year use `CopyText` and do show English secondary — an inconsistent bilingual treatment. There is not a single bilingual screenshot in any input set.
- **Evidence:** Code only; no captured BILINGUAL state. The label in `Copy.kt` is `"മലയാളം + English"`/`"ગુજરાતી + English"`; none of the 12 renders or 10 device captures selects it. The truncation is deterministic from the width/modifier combination above.
- **Suggested fix:** Do not concatenate in a fixed one-third cell. For BILINGUAL use two-line labels inside a 48–56 dp tab (native label medium, English label small) or a horizontally scrollable three-tab strip with natural widths. Use `CopyText` (or a secondary line) for month-picker cells so September is shown in both scripts; keep month cell height flexible. Generate native + English + bilingual captures for both flavours at least on Calendar, Festivals and Settings.

### UI-15 · Medium — Single-choice settings are drawn as square checkboxes, contradicting their radio semantics

- **Where:** `.../ui/screens/SettingsScreen.kt:247–284`.
- **What is wrong:** Language / Theme / Text size are mutually exclusive; the code correctly sets `Role.RadioButton` inside `selectableGroup()`, but the visual is a 19 dp square outline with a checkmark when selected — the universal affordance for multi-select checkboxes. A user can reasonably tap a selected square expecting to clear it, or believe several can be active. The design contract (§3.5) explicitly describes a 20×20 square with an inner 10×10 vermilion square, not a tick; the current check-in-a-box is neither a conventional radio nor the contracted print indicator.
- **Evidence:** `screenshots/malayalam-settings-light.png`, `gujarati-settings-light.png`, `settings-reset.png`: three vertical squares per group, one ticked. `settings-xl.png`: same on dark, ticked squares in salmon.
- **Suggested fix:** Keep the print square but render the selected state as a centred 10 dp solid square/dot with no tick (and a clear selected ring), or use a conventional circular radio. Preserve `Role.RadioButton`, 52 dp rows and the whole-row hit target. Add a state-description check for TalkBack ("selected, 1 of 3").

### UI-16 · Medium — The month/year picker has no visible affordance; "View month" / "Go to today" read as decorative red text

- **Where:** `.../components/TodayStrip.kt:296–326`; `.../screens/TodayScreen.kt:160–170`; `.../screens/DayDetailSheet.kt:262–271`; `.../screens/CalendarScreen.kt:126–150`.
- **What is wrong:** The only way to jump months is to know that the centred month title itself is tappable (`clickable(onClickLabel = chooseMonthYear)`), but nothing in the masthead says so — no calendar icon, no chevron, no underline. With 10 months to cross, users will tap the arrows 10 times rather than discover the picker. On Today and Day detail, "View month" is a centred red uppercase text-only TextButton with no border/icon; on Calendar "Go to today" is a small red text link with a 16 dp icon and a large empty margin. In screenshots these look like captions or legend text, not primary actions.
- **Evidence:** `malayalam-01-calendar.png` month header: title flanked only by two chevrons; `malayalam-today-light.png`: "മാസം കാണുക" alone at bottom; `malayalam-05-jan2027.png`: "ഇന്നത്തേക്ക് പോകുക" floating between key dates and grid with ~44 dp empty band above the table. No visual picker control exists in any screenshot.
- **Suggested fix:** Add a small calendar/picker glyph beside the month title (or a "Choose month" text button in the masthead) with a 48 dp target, while retaining title tap. Style "View month" as an outlined 52 dp full-width button with an optional icon (per research §3.3/§3.6). Put "Go to today" on the same line as the today strip when off-month, not as a separate row that pushes the grid down. Add an accessibility test that the picker can be opened by keyboard/switch without guessing the title.

### UI-17 · Medium — The masthead calendar icon on Today/Festivals looks like Back/Home but is inert

- **Where:** `.../components/CalendarTopBar.kt:70–93`.
- **What is wrong:** On Settings the same 48 dp slot holds a working back arrow; on Calendar/Today/Festivals it is a non-clickable `Box` containing a `CalendarMonth` outline icon, with `contentDescription = null`. It is styled like a leading navigation control and sits exactly where Back appears elsewhere, so users can tap it expecting to return to Calendar or back. It is also not marked decorative in a way that removes the affordance — it just does nothing.
- **Evidence:** `malayalam-06-search.png` top bar: calendar-page icon at x≈62, then `Festivals`; `malayalam-01-calendar.png`, `malayalam-today-light.png`, `malayalam-festivals-light.png`, `gujarati-02-calendar.png` show the same. In Settings (`gujarati-settings-light.png`, `settings-reset.png`) the icon in that slot is a back arrow and is actionable.
- **Suggested fix:** Make the leading icon on Today/Festivals a real "Calendar" home action (`navigateToPrimary(CalendarRoutes.CALENDAR)`) with contentDescription "Calendar", or remove it on those routes and let the title start at the page gutter. Do not leave a 48 dp affordance-looking target that does nothing.

### UI-18 · Medium — Favourites are write-only: a star can be set, but there is no way to find a favourited day again

- **Where:** `.../ui/CalendarViewModel.kt:71, 213, 270–273`; `.../screens/DayDetailSheet.kt:149–163`; no other use of `favoriteDays`.
- **What is wrong:** `favoriteDays` is stored in DataStore and read only to fill `DayDetailUiState.isFavorite`. The calendar grid, Today page, Festivals list, Settings and share text never surface it: no star marker, no "Favourites" filter/section, no count, no sort. Once the day page is closed the only trace of the action is gone. This fails the basic feedback/retrieval loop for a persistence feature.
- **Evidence:** Grep of `favoriteDays`/`isFavorite` across `android/app/src/main/java/com/bharatcalendar` shows only the model, repository, view-model state and the star icon. `malayalam-03-day-fav.png` shows the filled star on the day page; no other capture or screen renders a favourite affordance.
- **Suggested fix:** Surface favourites: add a star glyph/badge to DayCell and festival rows (with contentDescription), and add a "Favourites" filter/tab in Festivals or a compact Favourites list in Today/Settings. At minimum, expose "N saved days" and an entry point from Settings or the Today page so the feature is recoverable. Preserve the existing star toggle feedback.

### UI-19 · Medium — A festival is announced twice in the same viewport on Day detail (and would be on a festive Today)

- **Where:** `.../screens/DayDetailSheet.kt:345–376` vs `:224–240`; `.../components/TodayStrip.kt:213–216` vs `.../screens/TodayScreen.kt:86–101`.
- **What is wrong:** `DayMasthead` already renders every festival as a red bar + red serif name + `PUBLIC HOLIDAY` badge. A few lines later the "Special observances" section repeats the same name + the same badge via `PrintFestivalItem`. On a day with a festival the page shows the same content twice in a row with different heading weight, which reads as duplicated data. The same pattern is latent on Today: `HolidayAwareFestivalHint` in the hero shows the first festival + badge, then the "Today's festivals" section lists it again. The research contract (§3.6, item 7, line 332) says to omit the "special observances" block unless there is reviewed additional content; most dataset entries have none.
- **Evidence:** `malayalam-02-day.png` / `malayalam-03-day-fav.png`: "ക്രിസ്മസ്" + "പൊതു അവധി" appears under the date (bar mark), then again under the red "പ്രധാന വിശേഷങ്ങൾ" band, with another "പൊതു അവധി" badge. The same festival name and badge appear twice in one column, separated by a heavy section band. The Today screenshots are taken on a no-festival day (1 Nov), so they do not expose the second occurrence, but the code path is clear.
- **Suggested fix:** Keep the masthead festival row as the summary and make it compact; in the body, show only the full `PrintFestivalItem` (description, verification) once. If a festival has no extra description/status, omit the body section entirely. Remove `HolidayAwareFestivalHint` from TodayHero and rely on the "Today's festivals" section, or collapse the section into a band with names.

### UI-20 · Medium — The selected-day highlight disappears as soon as the day page closes

- **Where:** `.../ui/IndiaCalendarApp.kt:130` (`selectedDate = dayDetail?.date`); `.../ui/CalendarViewModel.kt:258–260`.
- **What is wrong:** `selectedDate` is derived from the open `dayDetail`. When the user closes the day page, `closeDay()` sets `_detailDate = null`, so the calendar has no selected cell. The design contract (§3.2:274 and the checklist) requires selection to remain visible on return. This is especially noticeable when opening a day other than today: after Back, the grid looks as if nothing was chosen.
- **Evidence:** Code only; device captures show today's ring (25 Dec) and rendered calendar captures pass `selectedDate = today` explicitly in `ScreenshotTest.kt`, so no capture exercises the return path. On device, `selectedDate` is always null on the Calendar route and only the today ring is visible.
- **Suggested fix:** Track a `selectedDate` state independent of the dialog vs route, set it in `openDay`, preserve it on close, and clear it only when the month changes or another day is chosen. Render the selected fill + onMasthead text (already implemented in `DayCell`) alongside the today ring. Add a UI test: open 18 Dec, close, assert cell 18 is selected.

### UI-21 · Medium — The legend describes the wrong marks and omits two states

- **Where:** `.../components/MonthGrid.kt:206–225`; `.../components/DayCell.kt:145–155, 173–184`.
- **What is wrong:** The first legend row is a 7 dp **filled red square** labelled "Festival day". In the actual grid a festival day is shown by **red text at the bottom of the cell**; the only solid-red cells are the selected day (and the entire selected cell). So the legend's most salient swatch points to the selected state, not the festival state. Two states are not in the legend at all: selected (solid vermilion fill, white text) and Sunday (red numeral + red weekday heading). The research contract (§3.2:271) asks for "Red = Sunday or festival · Wash = public holiday · Top rule = today · Filled = selected" and "legend is required, not optional". Add the fact that the legend is below the fold (UI-04) and the 11 dp holiday swatch nearly invisible (UI-11).
- **Evidence:** `screenshots/gujarati-calendar-light.png` bottom: grid shows 1 Nov solid red and 8–11 red text; the only legend row visible in the Malayalam render is a red square + "ഉത്സവമുള്ള ദിവസം". In `malayalam-calendar-large-text.png` the legend is not in the viewport at all. The source confirms only three `LegendRow`s and the first swatch is `Box(7.dp).background(red)`.
- **Suggested fix:** Design the legend to map truthfully: filled vermilion square = selected, red "Aa"/red underline = festival name, pale wash + red left rule = public holiday, outlined square/2 dp top rule = today, red numeral = Sunday. Put it in a single wrapping row directly below the weekday header or above the grid so it is always visible in the first viewport. Use 11–12 dp labels and 1 dp borders on pale swatches.

### UI-22 · Medium — The new month-start banner is unlabelled and reads like a week range or selected date

- **Where:** `.../components/MonthGrid.kt:79–129`.
- **What is wrong:** The v1.1.3 banner prints a native date + Gregorian date separated by a dot, e.g. `1202 ധനു 1 · 16 ഡിസംബർ` / `1 Magshar (Shukla) 2083 · 9 December`, between two hairlines inside the top of the table, with no verb or label. It is not obvious that this means "the traditional month begins on this civil date". A reader can easily read it as a week range, a selected date, or a second "today" line. In English it appears directly above the Su–Sa header with no bridging copy.
- **Evidence:** `malayalam-01-calendar.png` (`1202 ധനു 1 · 16 ഡിസംബർ`), `gujarati-01-launch.png` (`1 Magshar (Shukla) 2083 · 9 December`), rendered November (`1202 വൃശ്ചികം 1 · 17 നവംബർ` / `2083 કાર્તક સુદ ૧ · 10 નવેમ્બર`). The normal grid also starts with a different traditional month (e.g. 1 Nov is Tulam 15 / Asho Vad 9) and 9/10 Dec both show `સુદ 1`, so the reader has to reconcile three date systems with no explanatory cue.
- **Suggested fix:** Add a short label: "Dhanu begins · 16 December" / "ധനു ആരംഭം · 16 ഡിസംബർ" / "માગશર શરૂ · 9 ડિસેમ્બર", or move this into the era line as a second sentence ("Vikram Samvat 2083 · Kartak–Magshar · Magshar begins 9 Dec"). Alternatively mark the day cell with a small "begins" flag. Keep it to one line at 12–13 sp; do not let it wrap to two lines or ellipsize.

### UI-23 · Medium — Festivals search/filter has weak focus feedback and incomplete accessibility semantics

- **Where:** `.../screens/FestivalsScreen.kt:178–203, 218–222, 235–267, 92–109`.
- **What is wrong:** (a) The search `BasicTextField` has no label/contentDescription; once text is entered TalkBack has no stable "Search festivals" label (placeholder disappears), and the leading search icon is `contentDescription = null`. (b) The underline turns red only when `query.isNotEmpty()`, not on focus, so an empty focused field has no visible focus state beyond the caret. (c) Filter tabs use `.clickable(role = Role.Tab)` rather than `.selectable(selected = …, role = Role.Tab)` inside a `selectableGroup`; TalkBack cannot announce which filter is active. (d) The result count is a plain `Text` with no `liveRegion`, so screen-reader users get no announcement when the count changes after search/filter; the research contract §3.4:298 explicitly asks for a polite live region. (e) The clear button is 40 dp (UI-10).
- **Evidence:** Code above; `malayalam-06-search.png` shows the query underline red and the filters with only a visual 2 dp underline; no other focus/label semantics exist. Device test only exercises typing "Onam" visually.
- **Suggested fix:** Add `Modifier.semantics { contentDescription = searchLabel }` (or a `TextField` with visible label) and `Role.Search`; tint the underline on focus via `interactionSource.collectIsFocusedAsState()`. Use `selectable(selected = isSelected, role = Role.Tab)` and a `selectableGroup` around the row. Add `liveRegion = Polite` to the count line. Make clear 48 dp. Run TalkBack through the search→filter→clear flow.

### UI-24 · Medium — Filtering or searching the festival list does not reset the scroll position

- **Where:** `.../screens/FestivalsScreen.kt:72, 139–143`.
- **What is wrong:** `listState = rememberLazyListState()` is never reset when `state.query` or `state.filter` changes. `grouped` is recomputed with `remember(state.visibleFestivals)` and the `LazyColumn` keeps the previous first-visible index. If a user scrolls to, say, October and then types "Onam" (2 results in September) or selects "Holidays", LazyList clamps to the end of the much shorter list, so the first search result is not at the top and the user may see the last row with blank space above. From the top (as tested) this bug is invisible.
- **Evidence:** Code only; the device search capture (`malayalam-06-search.png`) is taken from the top of the list, and no test scrolls before searching.
- **Suggested fix:** Add `LaunchedEffect(state.query, state.filter) { listState.scrollToItem(0) }` (or use a keyed `LazyListState`), and consider resetting only when the query/filter actually changes, not on recomposition. Add a UI test that scrolls to October, types a September query, and asserts the September header is visible at the top.

### UI-25 · Medium — System navigation strip does not match the paper palette and flips to black after the search capture

- **Where:** `.../ui/theme/CalendarTheme.kt:126–142`; `.../components/CalendarBottomBar.kt:53–59`; screenshots.
- **What is wrong:** Only the icon appearance is set on API ≥29; the bar background is left to `enableEdgeToEdge()`/system contrast scrim. In the light captures the bottom 48 dp strip is `rgb(254,254,252)` (near-white) while the app bottom bar is `rgb(247,240,226)` (cream), producing a visible white slab under every light screen. In `malayalam-06-search.png` the same strip is pure black `rgb(0,0,0)` with white icons while the app is still light — a jarring state change after the keyboard/search flow (the other light captures at the same timestamp have the white strip). Dark captures use `rgb(23,22,25)` vs the app's `#14110E`; close, but not the contracted `Night`.
- **Evidence:** Pixel samples at y=2300–2380 across `malayalam-01-calendar.png`, `gujarati-02-calendar.png`, `malayalam-05-jan2027.png`, `settings-reset.png` → `(254,254,252)`; `malayalam-06-search.png` → `(0,0,0)`; `settings-xl.png` → `(23,22,25)`. The bottom bar itself is `(247,240,226)`.
- **Suggested fix:** Decide one owner for the system-bar background (prefer transparent nav bar with the Scaffold/bottom-bar paper extending behind the inset, plus a contrast scrim only when needed), or set `window.navigationBarColor` consistently on API ≥29 via `enableEdgeToEdge` style/insets. Re-assert after IME dismissal; test 3-button and gesture modes in light/dark.

### UI-26 · Medium — TalkBack cell description reads the weekday twice

- **Where:** `.../ui/copy/AppStrings.kt:120–139, 251–277` (weekday built into `gregorianDateCopy` at 120–139, appended again at 262–265).
- **What is wrong:** `dayCellDescription` starts with `text(gregorianDateCopy(date))`, which already contains the full weekday, then appends `weekdayCopy(date)` again. A cell is announced as "Friday, 25 December 2026, 2 Magshar (Krishna) 2083, Friday, Today, Public holiday, Christmas." This makes every cell announcement longer and more confusing for screen-reader users, and is the kind of thing the merged-cell semantics were built to get right.
- **Evidence:** Code paths above; this is the only description consumed by `DayCell` (`DayCell.kt:171, 190–193`). `festivalRowDescription` is not used by the current `FestivalIndexRow` (it sets clickable label only), so no equivalent capture exists.
- **Suggested fix:** Remove the second weekday append (or stop building the weekday into `gregorianDateCopy` and format date-only for descriptions). Have a unit test assert the exact spoken string for a festival/today/holiday cell, including no repeated weekday and no duplicate festival name.

---

## Low

### UI-27 · Low — Native copy polish, date order and place names need a native-reviewer pass

- **Where:** `.../ui/copy/Copy.kt:229, 236, 332, 383, 387`; `.../ui/copy/AppStrings.kt:224–238`; `.../ui/screens/SettingsScreen.kt:300–303`.
- **What is wrong / candidates:**
  - Gujarati `dismiss = "કાઢી નાખો"` is literally "remove/throw away" for a dismissible data-error banner; `"બંધ કરો"` / `"અવગણો"` would be less alarming. `clearSearch = "શોધ ચોખ્ખી કરો"` is a literal "make search clean" rather than idiomatic "શોધ સાફ કરો".
  - Gujarati `openMonth = "%1$s મહિનો કેલેન્ડરમાં ખોલો"` becomes "January 2027 month in the calendar" because the passed argument already includes the month; drop the trailing "મહિનો". (TalkBack label only.)
  - Malayalam `noFestivalToday = "ഇന്ന് പ്രത്യേക ഉത്സവമില്ല"` is clipped/telegraphic; `"ഇന്ന് പ്രത്യേക ഉത്സവങ്ങളൊന്നുമില്ല"` reads more naturally. `searchFestivals = "ഉത്സവം തിരയുക"` uses the singular where the screen searches a list ("ഉത്സവങ്ങൾ തിരയുക").
  - Native coverage dates are formatted month-first with an English comma: `"ജനുവരി 1, 2026 – ഡിസംബർ 31, 2028"` / `"જાન્યુઆરી 1, 2026 – ડિસેમ્બર 31, 2028"` (seen in `malayalam-settings-light.png` and `gujarati-settings-light.png`). The English order should not be copied into native strings; use day-month-year or a native phrasing.
  - The reference city is Latin-only in both native modes (`referenceLocationCopy` returns the same `referenceLocationName` for native and English), so the Malayalam footnote reads `… Thiruvananthapuram അടിസ്ഥാനമാക്കിയതാണ്`. Add native names for Thiruvananthapuram/Ahmedabad (with Latin as bilingual secondary), or treat as proper nouns deliberately.
- **Evidence:** Code lines above; `malayalam-settings-light.png` / `gujarati-settings-light.png` bottom rows for date order; `malayalam-today-light.png` / `malayalam-02-day.png` footnotes for the Latin place name. Release notes acknowledge no native-speaker sign-off yet.
- **Suggested fix:** Put these through the native reviewer gate alongside the release's existing caveat; add a short copy checklist for date order, verbs for destructive-sounding actions, and place names.

### UI-28 · Low — Settings footer shows internal "MILESTONE 1 · OFFLINE EDITION" jargon in English on every flavour/language

- **Where:** `.../ui/screens/SettingsScreen.kt:204–213`.
- **What is wrong:** The About footer hardcodes `"MILESTONE 1 · OFFLINE EDITION"` in English instead of a user-facing version string. "Milestone 1" is internal project vocabulary, not meaningful to a user of v1.1.3, and it does not localize into native or bilingual mode. It sits below the app title and above no build/version information.
- **Evidence:** Code only; About is below the fold in the single Settings render and in `settings-reset.png` (bottom row visible is verification), so this leak is not yet in any screenshot. In native mode it will render as English caps under the native app title.
- **Suggested fix:** Replace with a localized "Version 1.1.3 · Offline edition" or "v1.1.3 · No account, no network" line, and ideally include the build version from `BuildConfig`. Remove "Milestone 1" from user-facing copy; keep it in release notes.

### UI-29 · Low — Red is asked to carry too many roles on the day page, flattening the hierarchy

- **Where:** `.../ui/screens/DayDetailSheet.kt:104–168, 292–323, 345–376`; `.../ui/components/PrintAlmanac.kt:28–53, 93–149`; `.../ui/components/TodayStrip.kt:251–266`.
- **What is wrong:** On one day screen, solid vermilion/deep maroon is the masthead, the 78 sp day numeral, the "traditional date" label, the holiday badge fill, three full-width section bands, the festival name, and the data-status/metadata emphasis; on Today, the month eyebrow and traditional-date label add more red. Because the same saturated fill is used for chrome, section structure, event names and tags, the eye has no single path: the giant numeral, the badges and the bands all shout at the same volume. The "Special observances" section is especially heavy for one festival.
- **Evidence:** `malayalam-02-day.png`: vertical sequence of red masthead → red `25` → red `പരമ്പരാഗത തീയതി` → red badge → red `പഞ്ചാംഗം` band → red `ഉദയാസ്തമയ സമയം` band → red `പ്രധാന വിശേഷങ്ങൾ` band → red `ക്രിസ്മസ്` title → red badge. The print concept is right, but one of these layers should recede.
- **Suggested fix:** Reserve solid bands for the masthead and top-level sections; make holiday tags an outlined/square tag (vermilion text on transparent or ochre wash) rather than a second solid band; set festival titles in Ink/deep maroon serif with a red vermilion bar; keep red metadata labels to a single role. This also reduces the "red = warning" feeling on a festive day.

### UI-30 · Low — Loading skeletons use rounded Material card shapes and Today's skeleton is double-inset

- **Where:** `.../ui/components/LoadingSkeletons.kt:35, 98, 134, 152`; `.../ui/screens/TodayScreen.kt:64–70, 72`.
- **What is wrong:** The rest of the UI has a 0–4 dp "printed sheet" grammar, but skeletons use `RoundedCornerShape(8.dp)` (default) and 12 dp rounded cards. That makes the brief loading state look like a generic Material dashboard and causes a shape pop when content appears. `TodayScreen` already wraps its content in `.padding(horizontal = 16.dp)`, while `TodaySkeleton` adds another `horizontal = 20.dp`; its placeholders therefore sit 36 dp from the edge versus 16 dp for the loaded hero. `CalendarSkeleton` also uses a 5-row generic grid rather than the real 4–6 row month shape.
- **Evidence:** Code; no loading capture exists in either render set or device set, so this is a latent visual inconsistency. The skeleton is explicitly meant to be calm and print-like (`LoadingSkeletons.kt:28–31`; contract §3.2:276 says "static ruled 7×5 grid + header lines, no shimmer").
- **Suggested fix:** Use square/small-radius (0–2 dp) ruled skeleton rows matching actual content widths: masthead block, today line, month title, ruled 7-column grid with the current month's row count, and list rows at the Festivals gutter. Remove the extra 20 dp inset in `TodaySkeleton` (or the screen's padding) so the crossfade doesn't jump. Capture loading and error states in the visual QA set.

### UI-31 · Low — Launcher labels are truncated and the two supplied-art icons are hard to tell apart at drawer size

- **Where:** `android/app/build.gradle.kts:47, 57`; `docs/device-screenshots/launcher-app-drawer.png`.
- **What is wrong:** The launcher labels are the full native titles (`മലയാളം കലണ്ടർ 2027`, `ગુજરાતી કેલેન્ડર 2027`), which Android truncates to `മലയാ…` / `ગુજરાતી કે…` in the app drawer. Both supplied-art adaptive icons are dense orange/yellow calendar covers with tiny lettering; side by side they read as the same tile at 48 dp, so users cannot quickly distinguish the two apps by icon or full label. This is outside Compose but is part of the shipped visual identity.
- **Evidence:** `launcher-app-drawer.png`: both apps sit in the bottom row with truncated names and near-identical warm cover art; icon lettering is illegible at the rendered size.
- **Suggested fix:** Consider shorter launcher labels (`മലയാളം കലണ്ടർ`, `ગુજરાતી કેલેન્ડર`) while keeping the 2027 edition in the app masthead/About, and derive simpler monochrome/duotone adaptive foregrounds per flavour (or distinct accent field + large script initial) for small-size recognition. Keep the supplied artwork as the About/store mark.

### UI-32 · Low (evidence/process) — The QA screenshot set is stale and mislabelled, so several states in this report have no final-build proof

- **Where:** `screenshots/*.png` history; `docs/device-testing.md`; `releases/v1.1.3/device-screenshots/`.
- **What is wrong:** `a2b29ec` regenerated only the four calendar light/dark PNGs. The XL renders, Today, Festivals and Settings renders are from 2026-11-02 and predate the v1.1.3 code. `gujarati-01-launch.png` shows Dark + English + Extra-large despite its "launch" name. There is no capture of: Bilingual mode; month/year picker; loading skeleton; error / empty states; Today, Festivals or Day detail at XL; Settings scrolled to Dataset/About; English normal (non-XL) calendar in light; a 360 dp or 320 dp device; system font scale 200%. The "large text 1.30× verified" and "cold launch Malayalam + Gujarati OK" claims cannot be audited from the supplied set as labelled.
- **Evidence:** `git show a2b29ec --stat -- screenshots` lists only `gujarati/malayalam-calendar-{light,dark}.png`; file mtimes for the other renders are 03:58 vs 04:04 for the four; `settings-xl.png` selections match the "launch" capture; `docs/device-testing.md` says Extra large "tertiary lines hidden" without a Calendar XL capture.
- **Suggested fix:** Regenerate all 12 renders from the final commit/APK, add a device matrix (Malayalam/Gujarati × native/English/bilingual × light/dark × normal/XL, plus pickers, loading/error/empty, scrolled Settings, Today/Festivals/Day XL) and rename captures by state (`gujarati-xl-dark-english-calendar.png`). Add a 360×800 emulator/AVD run. This is process, not product UI, but it is necessary to trust "verified".

---

## What works well

- **A real point of view, not template UI.** The flat vermilion masthead, ochre 3 dp rule, warm `#F7F0E2` stock, hairline ruled table with 0.6–0.8 dp rules, serif month and festival titles, squared tags, and custom page-style bottom icons build a coherent print-almanac identity. I found no gradients, glass, pills, card grids or generic Material chrome on the primary surfaces; the few rounded skeletons are the only notable exception (UI-30).
- **Colour is mostly engineered, not eyeballed.** Measured from the actual token pairs: Ink on Paper **15.97:1**, InkMuted on Paper **7.80:1**, Malayalam/Gujarati primary on Paper **5.76/5.71:1**, white on vermilion **6.54/6.48:1**; dark NightInk on Night **15.37:1**, NightInkMuted on NightPaperHigh **8.37:1**, light-salmon primary on Night **8.39/8.78:1**, NightInk on deep-maroon masthead **12.37:1**. The `readableOn` contrast guard is a good pattern; the contrast exceptions found here are system-chrome and low-alpha wash issues, not body text.
- **The dark "lamp edition" is a genuine improvement.** `#3B1E1A` deep-maroon masthead with warm ink instead of the v1.1.2 pale-salmon bar; the selected cell becomes deep maroon with cream text, festival text lightens to salmon, and the gold rule survives. `malayalam-calendar-dark.png` / `gujarati-calendar-dark.png` are among the strongest images in the set.
- **Editorial hierarchy on the month masthead and day hero.** Centred large serif month/year with flanking chevrons, a tracked red eyebrow, a full-width rule, and the oversized red day numeral against black serif month are distinctive and readable. The day hero's grid ratio (25 / December 2026 / Friday) is effective in `malayalam-02-day.png`.
- **Festivals index rows have a clear rhythm.** Date-column hanging indent, weekday in red, serif red event names, red hairline section separators and right-aligned counts give a fast-scanning printed-index feel. Selected tab is conveyed by weight + colour + rule (not colour alone) in normal modes.
- **Real, not fake, state handling.** No network/account/permission requests; loading skeletons are static (no infinite shimmer), errors have a retry, empty searches offer clear-search/show-all, coverage is clamped by the dataset, and TalkBack descriptions on cells attempt to carry full festival/holiday/today information. The detail share text and favourite star are functional; the share sheet opens with proper native text.
- **Good touch work where it exists.** Month arrows, top-bar icons, day-page back/share/favourite, Settings rows (52 dp), month-picker cells (48 dp) and bottom nav items (58 dp) meet the target; the grid cells are whole-cell targets ≥86 dp tall. Selected/today/holiday/festival states all have *some* non-colour semantics in normal mode.
- **Flavour consistency in layout.** Malayalam and Gujarati share the same geometry, spacing, section rhythm and interaction model; the red accents are close tonal relatives, typography sizes match, and neither flavour feels like the "less finished" one. The problems are shared code, plus the Gujarati Contents leak (UI-09) and the Latin place-name/date-order polish (UI-27).

---

## Recommended design changes (prioritised)

### P0 — before calling v1.1.3 visually shippable

1. **Make Extra-large honest (UI-01, UI-05, UI-11, UI-21).** Restore a visible festival marker in Extra-large: red square/corner flag for every festival, not just holiday wash; keep a one-line legend above the grid. Never break a compound mid-word: use a curated short label plus marker, or switch to a vertical month index when the 7-column matrix cannot carry the names. Rewrite the v1.1.3 release notes / device-testing claims to match what is actually shown. Add real device captures at 411×914 and 360×800 in XL.
2. **Promote the day page to a route (UI-02, UI-03).** Replace the `Dialog` in `DayDetailSheet` with a `day/{epochDay}` NavHost destination or a full-window page that shares the activity window and Scaffold insets. Reserve the nav-bar inset outside the scroll container; set light status icons on the page's own window if a dialog is kept. Verify with 3-button, 2-button and gesture navigation.
3. **Make the month page fit the phone (UI-04, UI-16).** Collapse today + Go-to-today into one ruled row (as the research contract §3.2 describes), tighten pre-grid chrome to two era lines, and put the legend in a single visible strip above the grid or pinned at the bottom. Fit five rows and the legend on 411×914; for six-week months, either accept ~76 dp rows with slightly smaller non-essential chrome or provide an obvious, stable scroll/fade cue. This directly resolves the clipped Jan 24–30/31 and the missing legend.
4. **Fix the "At sunrise" template bug (UI-06).** Delete the standalone `Text` in both `TodayScreen` and `DayDetailSheet`; attach the sunrise qualifier to the Panchang band/caption and render `panchangUnavailable` when data is missing. Add a smoke test that scans for label-only rows.

### P1 — copy, localisation and accessibility cleanup (same release train)

5. **Do one copy pass with a plural helper and mode assertions (UI-07, UI-08, UI-09, UI-12, UI-14, UI-23, UI-26, UI-27, UI-28).** Singular/plural entries for counts; localised key-date names; English era names; Gujarati Contents via the copy catalogue; hide English eyebrows in English mode; two-line or scrollable bilingual filters; stop using `monthName()` alone in the bilingual picker; localise place names/date order; remove duplicate weekday in TalkBack; replace "Milestone 1" with version. Run native reviewer sign-off against the exact strings before release.
6. **Bring every primary control to 48 dp and give search/filter real semantics (UI-10, UI-23, UI-24).** 56 dp search box, 48 dp clear, 48 dp filter cells, 48–52 dp Go-to-today / View-month, 48 dp error actions. Add field label/contentDescription, focus-tinted underline, `selectable` + `selectableGroup` for filters, polite live region on counts, scroll-to-top on query/filter change. Capture the flow with TalkBack.
7. **Make state and retrieval legible (UI-11, UI-18, UI-19, UI-20, UI-22).** Add the missing holiday left rule + non-colour cue; star markers/favourites entry point; keep selected date after close; show each festival once; label the month-start banner ("Dhanu begins · 16 Dec"); rebuild the legend so each swatch maps to what is actually drawn. In Extra-large, the legend and holiday cue become mandatory, not optional.
8. **Make navigation discoverable (UI-16, UI-17, UI-15).** Put a picker glyph on the month title; make the masthead leading calendar icon a real Calendar/home action or remove it; style View month as an outlined 52 dp action; draw Settings selection as a radio/inner-square indicator instead of a checkbox tick. These are small code changes with large perceived-quality return.

### P2 — visual polish and proof

9. **Restore the print identity in English (UI-13, UI-29).** Add a Latin serif companion to the native serif family; pull red back from badges/festival titles so section bands and the masthead own that colour. This keeps the app from looking like two different products when switched to English.
10. **Finish the edges (UI-25, UI-30, UI-31).** Own the system navigation bar background in light/dark (paper/Night, not white/black system defaults; restore after IME). Square the skeleton shapes and align Today's inset. Shorten launcher labels and simplify tiny-size icons.
11. **Regenerate the evidence set and extend it (UI-32).** All 12 renders from the final APK; real-device matrix at 360×800 and 411×914 for both flavours and both scripts; captures for native/English/bilingual, light/dark, normal/XL, picker, loading/error/empty, Today/Festivals/Day detail, and scrolled Settings/About. Rename `gujarati-01-launch.png` by its real state. This is the only way the "verified" label becomes auditable.

---

*End of audit. Prepared read-only from the v1.1.3 tree; no application source or Gradle state was modified.*
