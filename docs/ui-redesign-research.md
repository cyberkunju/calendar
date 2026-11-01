# UI redesign research & design contract — the printed regional calendar

**Owner:** design research (task-4)
**Status:** contract for implementation — be opinionated here so engineering makes no further design decisions.
**Scope:** the Compose UI only (`android/app/src/main/java/com/bharatcalendar/ui/**`). No Kotlin, asset, build or data files are changed by this document.
**Inputs analysed:** the three local, copyrighted reference scans in `docs/reference-ui/` (gitignored — analysis only, never redistributed or copied), the ten current screenshots in `screenshots/`, the current UI code in `android/app/src/main/java/com/bharatcalendar/ui/`, `docs/ui-api.md`, `docs/ui-review/ui-design-notes.md`, `docs/calendar-data-spec.md`, `docs/branding-notes.md`.
**Evidence markers:** **[E]** = external evidence (linked), **[J]** = my design judgement from the scans, screenshots and code. Section 9 lists every source.

> The reference scans are Mathrubhumi's product. We take **genre conventions** from them (masthead, ruled month table, red section bands, dense panchang tables), never their name, logo, wordmark, artwork, copy, or a confusingly similar masthead. No scan is committed to the repo or used in the app/store.

---

## 1. Executive direction

### 1.1 The one-paragraph direction

**Design the app as a printed regional almanac page that happens to be alive, not as a Material-3 dashboard showing calendar data.** The screen is paper: warm stock, dense black ink, one vermilion masthead and one ochre rule, hairline table rules instead of floating rounded cards, and a month grid with no gutters and no decorative whitespace. Information is composed in the order a reader of a Malayalam/Gujarati calendar already expects: masthead → month/era line → weekday header → ruled date table → legend and colophon. The day page is the "inside page": a giant day numeral, a red-banded panchang table, sunrise/sunset as a small ruled time table, the three traditional day periods, and festivals with their descriptions and verification labels. Type is deliberately hierarchical and large enough for a 60-year-old reader in a bright room; density is real (three meaningful lines per cell), never faked with 8 sp decoration. The end state: a first-time user can tell the month, today, Sundays, holidays, and the next festival at first sight without tapping, and a daily user can read the panchang like a printed page rather than a feed of cards.

### 1.2 Design principles (the ten that decide arguments)

1. **Paper first, chrome never.** Every surface is paper (`#F7F0E2`); no floating cards, no shadows, no glass, no gradient, no "surface container" stack. Separation comes from rules and type, not elevation. [J]
2. **One masthead, one accent.** A single vermilion masthead band and one 3 dp ochre rule; red is reserved for Sundays, festivals, today and selection. If red appears, it means something. [J]
3. **The grid is a table, not a card wall.** Seven contiguous columns with 0.75 dp hairlines, full-bleed to the page margin, equal columns, no 2 dp gutters between cells. [E] print month grids are modular tables with column rules and gutters ([SJSU newspaper design](https://www.sjsu.edu/ajeep/docs/NewspaperDesign.pdf)); [J] this is also the visual signature of the month page.
4. **Density is information, not decoration.** Each cell carries exactly three layers: Gregorian numeral (primary), traditional day (secondary), and one meaningful at-a-glance line (festival / holiday / nakshatra / tithi, tertiary). Never invent a fourth line, never shrink essential text to fit. [J]
5. **Typography does the hierarchy.** Size, weight, case and rule weight carry meaning; icons and decoration do not. The day numeral and month name are the only display moments on a page. [E] print hierarchy uses flag/deck/subhead/cutoff-rule and modular grids, not cards ([SJSU](https://www.sjsu.edu/ajeep/docs/NewspaperDesign.pdf)); [J] Material 3's default elevation hierarchy is the thing to remove.
6. **Regional first, but no publisher's identity.** Malayalam/Gujarati month names, era line, weekday names and native panchang labels lead; English is the secondary line in bilingual mode. The visual language is a shared "almanac genre" — not one publisher's trade dress. [E] Indian regional calendars combine a masthead/nameplate, dense date tables, panchang text and red/holiday coding; the scans evidence this; [J] use the grammar, re-author the sentence.
7. **Legible small print, not small print.** No text below 11 sp anywhere; no essential information below 13 sp; grid tertiary ≥ 11 sp *and* only when the density mode can honestly fit it (otherwise hide it and keep it in the spoken description and day page). Test at 200 % font scale on a 320 dp device. [E] older adults' readability problems are dominated by small type, low contrast and small targets ([NN/g older adults](https://www.nngroup.com/articles/usability-for-senior-citizens/); [font-size systematic review](https://pmc.ncbi.nlm.nih.gov/articles/PMC9376262/)); WCAG requires 200 % resize without loss ([WCAG 1.4.4](https://www.w3.org/WAI/WCAG22/Understanding/resize-text.html)).
8. **Every value has a provenance label.** "Calculated for Thiruvananthapuram", "tithi at sunrise", "calculated, not a published panchang", "review-needed". Nothing on screen pretends to be more certain than the dataset is. [E] the data contract already fixes status vocabulary (`docs/calendar-data-spec.md` §4); [J] surface it in the day page footer and Settings, never in a modal that can be missed.
9. **Motion is a page turn, not a bounce.** 120–180 ms ease-out for route/tab/day changes; no infinite shimmer, no springy hero, no bottom-sheet bounce unless the user opened a sheet. Respect reduced-motion settings. [J] print feel is static; animation should only explain navigation.
10. **No cultural default.** No deity, temple, lamp, diya, om, crescent or cross as universal chrome or background; festivals of all faiths are content with neutral category labels. Paper, type and rules are the shared visual culture; religion stays in the data. [E/J] the repo already rejected religious artwork as brand (`docs/branding-notes.md`); the app is multi-faith in content and region-specific in language.

### 1.3 What the current UI gets right (keep it)

The current app is not broken; it is **under-committed**. Keep: the three-tab IA (Calendar · Today · Festivals + Settings), the custom auto-height top/bottom bars, the `Copy`/`CopyText` bilingual system, `AppStrings` resolution, merged cell semantics with full spoken descriptions, the `readableOn` contrast guard, the user text-size multiplier (`LocalDensity.fontScale`), the honest loading/error/empty states, the dataset-provenance card, the one-bottom-sheet architecture (it becomes a full-screen route), and the 48 dp targets. The redesign is a *visual and compositional* rewrite, not a feature rewrite. [J]

### 1.4 Reference readout (what the three local images actually show)

Measured from the local reference files only (sampled pixel values; no image is reproduced or redistributed). [J]

- **Month page** (`mathrubhumi-month-page.png`, 347×647): red masthead band sampled `#C0000E`; near-white page (`#FFFFFF`/`#F4F4F4`); near-black ink (`#101010`/`#202020`); bright red numerals `#F00000`/`#FF0000` for Sundays and festival dates; a yellow today highlight (sampled ≈ `#E6C328`); light-grey holiday washes (`#F4F4F4`); a 7-column ruled grid with black rules; red Sunday labels; bilingual month header (`നവംബർ 2026 NOVEMBER`) and a small era/range line under it; dense nakshatra/festival text inside cells at what is effectively ~8–10 px at this width.
- **Day page** (`mathrubhumi-day-page.png`, 352×707): red top bar; month header with native + English; era summary; large red day numeral flanked by prev/next arrows; panchang rows (tithi, paksha, nakshatra); red section bands with white titles for sunrise/sunset, Rahukalam, Gulikakalam, Yamagandam and prayer times; ruled two-column tables with a grey label column.
- **Day details** (`mathrubhumi-day-details.png`, 317×687): red section bands, ruled timing table, prayer-time table, and a “Pradhana Visheshangal” event list in normal body text.

**Adopt:** the information order (masthead → bilingual month + era → ruled date table → legend/colophon), the 7-column contiguous rule grid, red Sundays/festivals, a warm today highlight, holiday wash + text, red section bands on the day page, large red day numeral, and ruled label/value tables.
**Temper or reject:** the pure `#C00000`/`#FF0000` reds (harsh on OLED and harder to pair with accessible secondary text — we use `#B3261E`/`#8B1C17` and measured contrast), the 8–10 px cell text (below our 11/13 sp floors — overflow moves to the day page), the publisher's logo/oval wordmark/name and any decorative ad-like banners, prayer times (see §5.3), and the publication's exact masthead composition as trade dress (see §6.1).

### 1.5 Evidence base (what is established, with links)

**Print/editorial design.**
- **[E]** A newspaper/print design curriculum defines the exact vocabulary we need: **flag/nameplate**, **headline/deck**, **subhead**, **cutoff rule**, **column rule**, **gutter**, **modular grid**, and rule-based separation. It also notes that infographics can stand out with "a horizontal column rule and design elements … without need for background tint screens and ruled boxes" — i.e. rules over containers ([SJSU, *Introduction to Newspaper Design for Print*](https://www.sjsu.edu/ajeep/docs/NewspaperDesign.pdf)). [J] This is the operating manual for the month page and day page: flag = masthead; deck = era line; subhead = section band; column rule = grid hairline; cutoff rule = table row rule.
- **[J]** The scans themselves show the same composition: red masthead bar, a second white block with the month name, a bilingual era line, a 7-column ruled grid with red Sundays/festivals and a highlighted today cell, and a day page made of red-banded tables. The *information order* is the design; the logo is decoration. We keep the order and drop the logo.

**Why AI-designed interfaces look generic (and what to do instead).**
- **[E]** A CHI 2021 mixed-methods study measured web layouts becoming significantly more similar: average layout distance between sites fell ~43 % from 2010–2019, with shared front-end libraries, standardized colour schemes and mobile support as causes ([Goree et al., *Investigating the Homogenization of Web Design*](https://dl.acm.org/doi/fullHtml/10.1145/3411764.3445156)).
- **[E]** A 2026 HCI paper on "vibe coding" finds generative models reproduce dominant (largely Western) style conventions and that frictionless generation accelerates homogenization; its opening example is a model overriding a regional preference for **high information density** with a minimalist layout, justified as "cultural preference" ([Shin et al., *Interrogating Design Homogenization in Web Vibe Coding*](https://arxiv.org/html/2603.13036v1)). [J] Our regional calendar is exactly that test case: the "clean minimal M3" instinct erases the dense almanac genre that the audience actually reads.
- **[E]** The industry term for the failure mode is "AI slop": content perceived as low-effort, generic and template-driven ([Wikipedia: AI slop](https://en.wikipedia.org/wiki/AI_slop)). [J] Specific tells to remove from this app: purple/teal gradient accents, excessive rounded containers, floating pill chips, huge empty hero bands, anonymous Inter-for-everything styling, decorative icons over information, and identical card rhythm on every screen.
- **[E]** Even Material itself has moved away from default sameness: M3 Expressive is described as adding emphasized hierarchy and editorial-type moments; its research claims expressive designs let users spot key UI elements up to 4× faster ([Material 3 Expressive](https://m3.material.io/blog/building-with-m3-expressive)). [J] We do not adopt M3 Expressive components (too app-generic for this brief); we adopt its lesson: *one or two hero moments, strong hierarchy, real personality* — here, the masthead and the day numeral.

**Indian regional calendar/panchang conventions.**
- **[E]** Malayalam calendar = Kollam Era (Kollavarsham), a sidereal solar calendar with twelve named months (Chingam … Karkidakam) used in Kerala ([Wikipedia: Malayalam calendar](https://en.wikipedia.org/wiki/Malayalam_calendar)). Panchangam means "five limbs": tithi, nakshatra, yoga, karana and vara, and lunar months are reckoned amanta (new-moon ending) or purnimanta (full-moon ending) ([Wikipedia: Panchangam](https://en.wikipedia.org/wiki/Panchangam)); our Gujarati flavour is amanta/Kartikadi per `docs/calendar-data-spec.md` §7.
- **[E]** The Government of India's *Rashtriya Panchang* (Positional Astronomy Centre) is the standardized panchang: it publishes sunrise/sunset/moonrise/moonset for four metros, tithi, nakshatra, yoga, planetary transits and principal festivals ([IMD Rashtriya Panchang](https://mausam.imd.gov.in/imd_latest/contents/rashtriy_panchang.php)) — it is the rank-A provenance anchor, not a UI style guide. [J] The printed genre that grew around this data is dense, tabular, red-accented and bilingual; our UI should look like a well-made page of that genre, with our own identity.
- **[J]** Do not copy a specific publisher's "trade dress": red masthead alone is a genre convention; a red oval wordmark plus the same bilingual month/masthead arrangement is a publisher's identity. We use red + rules + dense tables, but our own plain wordmark (app name) and our own composition.

**Older adults and mobile usability.**
- **[E]** NN/g's research programme (123 participants 65+, across desktop/tablet/mobile) identifies small type, low contrast and tiny targets as recurring barriers; mobile app text was often "too small and lightly colored" ([NN/g, *Usability for Older Adults*](https://www.nngroup.com/articles/usability-for-senior-citizens/)).
- **[E]** A systematic review of older-adult mobile font studies finds older adults prefer and read better with larger type; several studies put practical thresholds around 12–18 pt depending on task, with no universal minimum and a clear "larger is better until a critical size" pattern ([Hou et al., *How to design font size for older adults*](https://pmc.ncbi.nlm.nih.gov/articles/PMC9376262/)).
- **[E]** A JMIR systematic review of 40 usability studies produced 27 design guidelines; the two transversal rules were **simplify** and **increase the size and distance between interactive controls**, plus large fonts, high contrast, simple language and controls away from screen edges ([Gomez-Hernandez et al., *Design Guidelines of Mobile Apps for Older Adults*](https://mhealth.jmir.org/2023/1/e43186)).
- **[E]** For touch: minimum target should be ~1 cm × 1 cm and adjacent targets need spacing to avoid slips ([NN/g, *Touch Targets*](https://www.nngroup.com/articles/touch-target-size/)); Android's practical minimum is 48 × 48 dp ([Material 3 structure](https://m3.material.io/foundations/designing/structure)); WCAG 2.2 AA sets the floor at 24 × 24 CSS px or 24 px spacing ([WCAG 2.5.8](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html)). [J] 48 dp is our target; the 7-column grid on 320 dp is the one geometric exception, documented in §7.5.
- **[E]** Android 14 supports non-linear font scaling up to 200 % ([Android 14 features](https://developer.android.com/about/versions/14/features)); WCAG expects text to resize to 200 % without loss of content ([WCAG 1.4.4](https://www.w3.org/WAI/WCAG22/Understanding/resize-text.html)), reflow at 320 CSS px ([1.4.10](https://www.w3.org/WAI/WCAG22/Understanding/reflow.html)) and no loss of content when users set line/word/letter spacing ([1.4.12](https://www.w3.org/WAI/WCAG22/Understanding/text-spacing.html)).

**Data honesty.**
- **[E]** The repo's data contract fixes time zone, reference location, sunrise-based day boundary, tithi-at-sunrise, verification vocabulary and source ranks (`docs/calendar-data-spec.md`); unofficial panchang segments must never be promoted to "verified" without evidence (§3, §13). [J] The UI must make calculation and location visible in plain language.
- **[E]** Rahukalam is an inauspicious period of ~90 minutes derived by dividing sunrise–sunset into eight equal parts and assigning a part by weekday ([Wikipedia: Rāhukāla](https://en.wikipedia.org/wiki/R%C4%81huk%C4%81la); a rank-B publisher describes the same eight-segment method: [Drik Panchang, Rahu Kaal](https://www.drikpanchang.com/panchang/rahu-kaal.html)). [J] This is computable from our existing sunrise/sunset, but it must be labelled calculated and cross-checked; see §5.
- **[E]** Prayer times are more delicate: Fajr/Isha twilight angles and interval criteria differ by method and authority (15°/13°, 18°/17°, 75/90 minutes, etc.), and are location-dependent ([PrayTimes calculation methods](https://praytimes.org/docs/calculation); [Fiqh Council of North America on Fajr/Isha calculation](https://fiqhcouncil.org/the-suggested-calculation-method-for-fajr-and-isha/)). [J] Omit prayer times in v1; see §5.4.

---

## 2. Token system (implement exactly these)

### 2.1 Colour — light "day edition"

All values are flat sRGB; **no alpha tints, no gradients, no elevation overlays**. Contrast ratios below are measured against the stated background (WCAG formula).

| Token | Hex | Role | Contrast / notes |
|---|---|---|---|
| `Paper` | `#F7F0E2` | app background, page stock | base |
| `PaperHigh` | `#FFFCF5` | dialogs, picker, raised inset (rare) | not used for cards |
| `PaperTint` | `#F0E7D7` | table header row, pressed surface, band behind flavour text | ink on it = 14.8:1 |
| `PaperDeep` | `#E6DBC8` | disabled fill, pressed table row, skeleton fill | ink on it = 13.22:1 |
| `PaperEdge` | `#D7CAB4` | dialog/picker border only | decorative |
| `Ink` | `#1A1511` | primary text, heavy rules | 15.97:1 on Paper |
| `InkMuted` | `#55483A` | labels, secondary text, table labels | 7.8:1 on Paper (AAA) |
| `InkFaint` | `#736553` | non-essential folio/colophon only; **never** dates, panchang, festivals | 4.98:1 on Paper (AA, not AAA) |
| `Rule` | `#CBBFA9` | decorative hairline (0.75 dp): inner grid ticks, table separators where a stronger rule is not needed | 1.6:1 — **not** a boundary users must perceive |
| `RuleStrong` | `#8E7F6A` | structural rule (1 dp): month table outer border, table row separators, segmented-control borders, input border | 3.43:1 on Paper — meets non-text 3:1 |
| `RuleInk` | `#1A1511` | section/cutoff rule (2 dp), masthead base rule, page header rule | 15.97:1 |
| `Vermilion` | `#B3261E` | masthead fill, selected fill, Sunday numerals/header, festival text/tags, today top rule | 5.76:1 on Paper; white on it = 6.54:1 |
| `VermilionDeep` | `#8B1C17` | small red text on paper (grid tertiary, festival secondary line), pressed vermilion | 8.13:1 on Paper |
| `HolidayWash` | `#F3E1DC` | public-holiday cell/row wash | deep vermilion on it = 7.3:1 |
| `TodayWash` | `#F6EEDC` | today cell/row wash | vermilion on it = 5.66:1 |
| `Ochre` | `#9C6A10` | **non-text only**: 3 dp masthead underline, 1 dp colophon rule, decorative marks | 4.13:1 on Paper (passes 3:1 non-text; fails text) |
| `SaffronInk` | `#7E5409` | saffron **text** role (secondary labels/tags) | 5.86:1 on Paper; 4.65:1 on `OchreSoft` |
| `OchreSoft` | `#E9D6AE` | tag fill behind ink text, “calculated” tag fill | ink on it high contrast [J] |
| `OnVermilion` | `#FFFFFF` | text/icons on vermilion or selected cells | 6.54:1 |
| `Error` | `#9A2B24` | error text/rule only; error surface = `HolidayWash` | 6.05:1 on HolidayWash |
| `Focus` | `#1A1511` | 2 dp focus ring, 2 dp offset, on paper; `#F1E7D7` on dark | non-colour state also carried by underline/selection |

Rules of use:
- Vermilion + white is the **only** filled colour pairing. Everything else is ink on paper.
- `Ochre` is a rule/mark colour, never body text on paper; use `SaffronInk` if text is unavoidable.
- Do not tint text; use the token that already has the contrast. No `alpha` on text.
- **If the in-progress print palette in `CalendarColors.kt` is retained**, apply these three corrections: (1) `RuleStrong` must be `#8E7F6A` (its current `#9D8E78` is 2.82:1 and fails non-text 3:1); (2) add `SaffronInk #7E5409` for any saffron text; (3) `InkFaint` may only be used for non-essential folio text, never content.

### 2.2 Colour — dark "lamp edition"

Dark mode is the same printed page under a warm lamp: **never pure black, never pure white, never a neon accent**.

| Token | Hex | Role | Contrast |
|---|---|---|---|
| `Night` | `#14110E` | background | base |
| `NightPaper` | `#1C1814` | dialogs, picker, day-page inset | ink = 14.41:1 |
| `NightPaperHigh` | `#26211B` | table header, pressed surface | [J] |
| `NightPaperHighest` | `#312A23` | disabled fill/skeleton | [J] |
| `NightInk` | `#F1E7D7` | primary text/heavy rules | 15.37:1 on Night |
| `NightInkMuted` | `#C7BAA7` | labels/secondary | 9.86:1 on Night |
| `NightInkFaint` | `#A99B87` | non-essential folio only | 6.92:1 on Night |
| `NightRule` | `#4B4136` | decorative hairline | 1.89:1 — decorative only |
| `NightRuleStrong` | `#8A7A62` | structural rule | 4.52:1 on Night |
| `NightRuleInk` | `#F1E7D7` | 2 dp section rule | 15.37:1 |
| `NightMasthead` | `#3B1E1A` | masthead fill (deep maroon, not crimson glare) | NightInk on it = 12.37:1 |
| `NightVermilion` | `#F06A5E` | Sunday/festival/today accents, selected text, red rules | 6.21:1 on Night |
| `NightHolidayWash` | `#2D1D1A` | holiday wash | NightVermilion on it = 5.32:1 |
| `NightTodayWash` | `#2C271E` | today wash | [J] |
| `NightOchre` | `#E0B45F` | 3 dp masthead rule, saffron text/rules | 9.73:1 on Night |
| `OnNightMasthead` | `#F1E7D7` | masthead text/icons | 12.37:1 |

System bars: on both themes, the status bar over the masthead uses light icons (the masthead is dark in both themes); the navigation bar uses paper/night with matching icons. [J]

### 2.3 Typography

**Families — use the Android system fonts; no bundled font in v1.** [J]
- **Latin/numeral display:** `FontFamily.Serif` (Android's Noto Serif). Use for Gregorian numerals, Latin month/year, times, date badges. It is printed-page credible, free, and already rendering well in the current screenshots.
- **Native script:** `FontFamily.Default` (system Noto Sans Malayalam / Noto Sans Gujarati). Use for Malayalam/Gujarati names, labels, months, panchang and body copy. Never rely on `FontFamily.Serif` for native glyphs: Android falls back to the sans script font anyway, and the fallback is easier to reason about when it is explicit.
- **Mono (optional):** `FontFamily.Monospace` for dataset IDs/coordinates at 12 sp in Settings.
- **Do not** choose a display font that only has Latin, then force it on native strings.
- **Optional single OFL family (P2, only if native reviewers ask for a serif masthead):** `Noto Serif Malayalam` (Google Fonts, OFL 1.1) for the masthead/month name in the Malayalam flavour and `Noto Serif Gujarati` for Gujarati; bundle SemiBold + Bold only, include `OFL.txt`, add ~150–300 KB. Evidence these are OFL: [Noto Serif Malayalam specimen](https://fonts.google.com/noto/specimen/Noto+Serif+Malayalam), [OFL text](https://github.com/google/fonts/blob/main/ofl/notoserifmalayalam/OFL.txt). Do **not** bundle any font without an OFL/Apache license file, and do not set faux-bold/italic.

**Native-script rules (non-negotiable):**
- Never uppercase Malayalam/Gujarati text (no case; uppercase transform is meaningless and destructive).
- Never letter-space native script: matras and conjuncts break. `letterSpacing = 0.sp` for all scripts; positive tracking only for Latin all-caps eyebrows.
- Line height ≥ 1.4× font size for native text (Malayalam/Gujarati need vertical room); Latin body 1.5.
- Use native digits only where the dataset already provides a reviewed native string; Gregorian numerals stay Latin digits.
- Do not italicise; use weight/size/colour for emphasis.

**Type scale (sp, line-height sp).** Override the M3 `Typography` tokens as shown so existing composables inherit the contract; add `Micro` as a *named custom style* only.

| Role | Size / line | Weight | Family | Tracking | Where |
|---|---|---|---|---|---|
| `displayLarge` / DayNumeral | 72 / 72 | Bold | Serif (Latin digits) | −2.0 | day page, Today hero |
| `displayMedium` | 54 / 58 | Bold | Serif | −1.2 | secondary hero (rare) |
| `displaySmall` | 40 / 46 | Bold | Serif | −0.6 | festival dates, large times |
| `headlineLarge` | 32 / 38 | Bold | Serif (Latin) / Script Bold (native) | −0.4 | month year |
| `headlineMedium` | 28 / 34 | Bold | Serif / Script | 0 | month name native, page title |
| `headlineSmall` | 24 / 30 | SemiBold | Serif / Script | 0 | date block, sheet title |
| `titleLarge` | 20 / 27 | SemiBold | Script / Default | 0 | section subhead, festival name |
| `titleMedium` | 17 / 23 | SemiBold | Default | 0 | row titles, nav page title |
| `titleSmall` | 15 / 21 | SemiBold | Default | 0 | table value emphasis, tags |
| `bodyLarge` | 16 / 24 | Normal | Default | 0 | body copy, descriptions |
| `bodyMedium` | 14 / 21 | Normal | Default | 0 | secondary body, notes |
| `bodySmall` | 12 / 17 | Normal | Default | 0 | colophon, captions — floor for essential metadata |
| `labelLarge` | 15 / 20 | SemiBold | Default | 0 | buttons, tabs |
| `labelMedium` | 13 / 18 | Medium | Default | 0 | table headers, filter labels |
| `labelSmall` | 12 / 16 | Medium | Default | 0.2 (Latin only) | tags, legend, grid tertiary floor |
| `Micro` (custom) | 11 / 15 | Medium | Default | 0.3 (Latin only) | folio only: “calculated for”, dataset ID, page number. **Never dates/panchang/festivals.** |

Hard floors:
- **No text below 11 sp. No essential text below 13 sp.** The month grid tertiary line is 11 sp and only in Comfort/Compact density; at font scale ≥ 1.3 it is removed from cells (the information remains in the day page and spoken description). This directly overrides the current in-progress 8.2 sp / 9.5 sp cell lines — they are not shippable at that size for this audience. [E/J]
- Grid numeral: 26 / 28, Bold, Serif. Grid traditional label: 13 / 16, SemiBold, Script. Never let either drop below 13 / 11.
- Table values/times use tabular numerals where available (`FontFeatureSetting("tnum")` not needed for Android serif; keep columns fixed width and right/center alignment instead).

### 2.4 Spacing scale

Base 4 dp: **2, 4, 8, 12, 16, 20, 24, 32, 40, 48, 64**. No arbitrary `13.dp`.
- Page gutter: 16 dp compact, 20 dp standard, 24 dp ≥ 600 dp.
- Section rhythm: 24 dp between sections, 16 dp between a section band and its table, 8 dp between a rule and text.
- Table row: vertical padding 10 dp (single-line) / 12 dp (two-line), horizontal 12 dp.
- Grid cell: 4 dp vertical, 2 dp horizontal; **no inter-cell spacing** (adjacent rules share a line).
- Masthead: 56 dp content height + status-bar inset; bottom nav 64 dp + navigation-bar inset.
- Minimum interactive side: 48 dp; rows/buttons 52–56 dp tall; grid cell touch target = whole cell.

### 2.5 Rules, borders, radii

| Element | Thickness | Colour |
|---|---|---|
| Decorative hairline (inner grid ticks, row separators within a table) | 0.75 dp | `Rule` / `NightRule` |
| Structural rule (cell outer border, table top/bottom, input/segmented borders) | 1 dp | `RuleStrong` / `NightRuleStrong` |
| Section/cutoff rule (page header, section bands, table header underline) | 2 dp | `RuleInk` / `NightRuleInk` |
| Masthead underline | 3 dp | `Ochre` / `NightOchre` |
| Today marker | 2 dp top edge inside cell | `Vermilion` / `NightVermilion` |
| Focus ring | 2 dp, 2 dp offset | `Ink` / `NightInk` |

Radii: **0 dp for every table, cell, band, section and nav item; 2 dp for tags; 4 dp for buttons and the month picker/dialog; 0 dp for the full-screen day page; 8 dp top corners only if a legacy sheet is kept during migration.** No pills, no stadium shapes, no circular buttons. Use 6 × 6 dp squares (not dots) for legend markers and category marks.

### 2.6 Density modes

| Mode | Trigger | Grid cell | Tertiary line | Tables |
|---|---|---|---|---|
| Comfort | default, fontScale ≤ 1.15, width ≥ 360 dp | 3 lines, min 72 dp row, 26 sp numeral | shown at 11 sp | 2-column label/value |
| Compact | width 320–359 dp or fontScale 1.16–1.3 | 2–3 lines, min 76 dp row, 24 sp numeral | shown only if 11 sp fits one line; otherwise festival red numeral + marker | label-above-value stacks if needed |
| Large text | fontScale ≥ 1.3 | 2 lines, min 84 dp row, 26 sp numeral (scales) | hidden; a 6 × 6 dp red square + spoken description + legend replaces it | all label/value tables stack vertically |
| Huge text | fontScale ≥ 1.6 or width < 320 dp | **month becomes a vertical month index** (one row per date grouped by week), no 7-column matrix | n/a | fully linear |
| Tablet | width ≥ 600 dp | 7 columns, max content width 640 dp centred; grid cell width ≥ 72 dp | shown | two-pane: page + selection panel |

[E] the "increase size and distance" guideline supports growing rows rather than shrinking text ([JMIR review](https://mhealth.jmir.org/2023/1/e43186)); [J] the month index is the honest accessible fallback when a 7-column table cannot render 200 % text.

### 2.7 Motion

- Route/day/tab change: 160 ms `FastOutSlowInEasing` fade+8 dp slide; no shared-axis bounce.
- Selected/today state: 120 ms colour/rule fade; ripple allowed (feed the eye, not the spectacle).
- No shimmer, no pulsing indicators, no parallax, no auto-playing anything.
- Day page open: page-like 180 ms fade/slide; back is instant enough to feel like paper.
- Respect `Settings.Global.ANIMATOR_DURATION_SCALE = 0` (Compose picks it up via framework animations; custom ones must check it).

### 2.8 Icons

Only familiar affordances, 20–24 dp, 1.75–2 dp stroke, tinted `Ink`/`OnVermilion`, always 48 dp target:
- back, chevron-left/right, settings (gear), search, clear, share, star/star-filled, calendar/today.
- Remove decorative section icons (sunrise/sunset symbols, festival sprinkles) from headers; the words and rules carry the meaning. If a sunrise glyph helps the time table, use a 16 dp monochrome glyph next to the word “Sunrise”, never instead of it.
- No icon-only meaning without a content description; no custom illustrative icons in v1.

### 2.9 M3 scheme mapping (so existing components inherit the contract)

Set the Material colour scheme to the print tokens and **do not** use dynamic colour:
- Light: `primary = Vermilion`, `onPrimary = OnVermilion`, `primaryContainer = HolidayWash`, `onPrimaryContainer = VermilionDeep`, `secondary = SaffronInk`, `onSecondary = white`, `secondaryContainer = OchreSoft`, `onSecondaryContainer = Ink`, `tertiary = InkMuted`, `background/surface = Paper`, `onBackground/onSurface = Ink`, `surfaceVariant = PaperTint`, `onSurfaceVariant = InkMuted`, `outline = RuleStrong`, `outlineVariant = Rule`, `error = Error`, `errorContainer = HolidayWash`, `onErrorContainer = VermilionDeep`.
- Dark: mirror with `Night`, `NightPaper`, `NightInk`, `NightInkMuted`, `NightRuleStrong`, `NightRule`, `NightMasthead`, `NightVermilion`, `NightOchre`.
- `RegionConfig.accentArgb/accentSecondaryArgb` are **demoted**: not used in app chrome. Keep them for the launcher icon and a 2 dp region marker in Settings → About only (so both regional products share one print identity; differentiation is language/content, not teal vs indigo chrome). [J]
- `shapes`: extraSmall 0, small 1, medium 2, large 4, extraLarge 4. Override `CalendarShapes` accordingly.

---

## 3. Screen-by-screen blueprint

Common frame for all screens: vermilion masthead (56 dp + status inset) → 3 dp ochre rule → scrollable paper page with 16/20 dp gutters → bottom section index (64 dp) on the three primary destinations. The Settings route replaces the bottom bar with a back arrow. [J]

### 3.1 Masthead (`CalendarTopBar.kt` → `Masthead`)

- Height 56 dp content (+ status bar). Background `Vermilion` (light) / `NightMasthead` (dark). No elevation, no rounded corners.
- Left: 22–24 sp script Bold app name in `OnVermilion` (e.g. “മലയാളം കലണ്ടർ 2027”). If bilingual mode, second line 11 sp Latin all-caps `MALAYALAM CALENDAR · 2027` at 0.78 opacity; **never 8 sp** (current implementation uses 8 sp — replace).
- Subpages: back arrow 48 dp at left, page title 17 sp SemiBold; title stays white-ish; no centered M3 top-app-bar look.
- Right: settings gear 48 dp (on Settings: nothing; keep a 48 dp balance spacer).
- Bottom edge: 3 dp `Ochre` rule across the full width (light) / `NightOchre` (dark). This is the one deliberate ornament.
- Status bar: masthead colour extends behind it; light status icons in both themes.

### 3.2 Calendar — month page (`CalendarScreen.kt`, `MonthGrid.kt`, `DayCell.kt`, `TodayStrip.kt`)

Top-to-bottom on paper:

1. **Month header block** (not a card, no hero):
   - Centered `headlineLarge` Gregorian month + year, e.g. “നവംബർ 2026” (native month name + Latin year; Latin month in English mode). This is `MonthHeader`; the centre is tappable for the month/year picker (48 dp+).
   - Chevron-left/right 48 dp icons flanking; disabled state uses `InkFaint` but still 48 dp; content descriptions “previous month / next month”.
   - **Era line** directly under, 15 sp script `SaffronInk`/`InkMuted` (not a filled container): `കൊല്ലവർഷം 1202 · തുലാം 1 – 30` / `Kollavarsham 1202 · Thulam 1–30`; in Gujarati: `વિક્રમ સંવત ૨૦૮૩ · કારતક સુદ ૧ – …`. Source: `traditionalYearLabelNative`, `traditionalMonthNative`, day range. One line, ellipsis only at 2 lines max; it is information, not a tag.
   - `RangeLine` 13 sp `InkMuted`: “1–30 November 2026 · calculated for Thiruvananthapuram” (short colophon; full provenance in day page/Settings). Never invent ranges: derive from dataset.
2. **Today line** (replaces the rounded `TodayStrip` card): one ruled row, min 48 dp, top+bottom 1 dp structural rules; left 6 × 6 dp vermilion square; text 14 sp: “Today · Sunday, 1 November 2026 · Thulam 15”; right 48 dp chevron; tapping → Today page. If today is outside the displayed month, right side becomes a 48 dp text button “Go to today”. No fill, no rounded container.
3. **Weekday header row**: 7 equal columns; 1 dp `RuleStrong` bottom; labels 12 sp SemiBold, Sunday in `Vermilion`; native weekday names in script, English secondary only in bilingual mode (one line, 11 sp `InkMuted`); height 36 dp.
4. **Month table**: 7 contiguous columns; outer border 1 dp `RuleStrong`; internal vertical/horizontal 0.75 dp `Rule`; no spacing, no rounded clip, no individual card backgrounds. Row height: 72 dp (Comfort) / 84 dp (Large text). Cell content, centred:
   - **Primary**: Gregorian day numeral, 26 sp Bold Serif (24 sp Compact). Sunday → `Vermilion`; selected → `OnVermilion`.
   - **Secondary**: traditional day label, 13 sp SemiBold Script (`15`, `Sud Padvo` → number only in grid; full paksha/tithi in day page). Malayalam: `traditionalDay`; Gujarati: paksha + day number (`સુદ 5` / `વદ 3`) as today's `DayCell` logic does. `InkMuted`; selected → `OnVermilion`.
   - **Tertiary** (one line, 11 sp, only in Comfort/Compact): priority order = first festival name (`VermilionDeep`), else “public holiday” label (`VermilionDeep`), else special tithi (Purnima/Amavasya, `InkMuted`), else nakshatra (`InkMuted`). No ellipsis truncation smaller than 10 characters; if it does not fit, drop the line and show a 6 × 6 dp vermilion festival square only; the spoken description always carries the full text. Never wrap to two lines at 8–9 sp.
   - **States**: holiday = `HolidayWash` fill + 1 dp `Vermilion` inset left edge (two cues, not colour-only); today = `TodayWash` fill + 2 dp `Vermilion` top edge + bold numeral; selected = `Vermilion` fill + `OnVermilion` all text; today+selected = selected fill with a 2 dp `OnVermilion` top edge. All states also set semantics: `selected`, and “today”/“public holiday” in the content description.
   - Blank leading/trailing cells: paper, same rules, no content.
5. **Legend** (`CalendarLegend`): 12 sp `InkMuted`, one line per item, wraps to 2 lines max. Markers are 6 × 6 dp squares/1 dp outline, not dots. Text examples: “Red = Sunday or festival · Wash = public holiday · Top rule = today · Filled = selected”. Legend is required, not optional.
6. **Colophon footer** (12 sp `InkFaint`, 1 dp `RuleStrong` above after 24 dp): dataset ID, “calculated for Thiruvananthapuram · not a government publication”, verification status. No ad, no fake “edition no.”, no decorative barcode.

Interaction: tap any cell → **full-screen day page** (not a modal sheet). Selection must remain visible on return (report `selectedDate` through the day state; see §6.5).

States: skeleton is a static ruled 7×5 grid + header lines (no shimmer); error is a 1 dp ruled box with 16 sp title, 14 sp explanation, retry row 48 dp; out-of-coverage is a ruled note with dataset range and a “Go to today” action. All fit the print grammar (square, no rounded card).

### 3.3 Today page (`TodayScreen.kt`)

1. Masthead title: “ഇന്ന് / Today” (script title; English secondary only in bilingual).
2. **Date block** (reusable `DayDateBlock`):
   - Left: 72 sp Bold Serif day numeral, `Vermilion` (72 dp line height, top-aligned).
   - Right column: weekday 20 sp SemiBold Script; Gregorian month/year 24 sp Bold Serif; traditional date 18 sp SemiBold Script (`1202 തുലാം 15` / `Kollavarsham 1202 · Thulam 15`); era line 13 sp `InkMuted`.
   - Bottom: 2 dp `RuleInk` cutoff rule full width.
   - Whole block tappable (48 dp+) → day page; no card, no background.
3. **Festival band(s)**: if today has festivals, one full-width `Vermilion` band per festival? No — one band containing all festival names separated by “ · ”, 17 sp SemiBold `OnVermilion`, with a small 11 sp tag “PUBLIC HOLIDAY” in `OnVermilion` if applicable. If none: a plain 14 sp `InkMuted` line “No festival today” after a 1 dp rule — no empty card.
4. **Panchang section**: 2 dp `RuleInk`; section band (see 3.6) “പഞ്ചാംഗം / Panchang”; a 2-column ruled table with rows Tithi, Paksha, Nakshatra, and (when present) Yoga/Karana. Label 14 sp `InkMuted`, value 17 sp SemiBold `Ink`. Footnote 12 sp: “Values prevailing at sunrise, calculated for Thiruvananthapuram (IST).”
5. **Sunrise/Sunset table**: section band; ruled 2-column table: labels 12 sp uppercase Latin `InkMuted` (“SUNRISE”, “SUNSET”), values 24 sp Bold Serif `Ink` (“6:11 AM”, “6:00 PM”); 1 dp rules; footnote 12 sp with reference city. No sun icons as the only label; no rounded card.
6. **Inauspicious periods** (only when the data exists — see §5): section band “രാഹുകാലം · ഗുളികകാലം · യമഗണ്ഡം / Rahukalam · Gulikakalam · Yamagandam”; 3-row ruled table with times 16 sp SemiBold; footnote 12 sp: “Calculated by dividing sunrise–sunset into eight equal parts; a printed panchang may differ. Location-dependent.” Tag “CALCULATED”.
7. **View month** action: 52 dp full-width outlined button (1 dp `RuleStrong`, square corners, `Ink` label, `SaffronInk`/`Vermilion` icon only if it helps), not a filled tonal pill.
8. Footer: dataset/verification colophon 12 sp; no share here (share lives on the day page).

### 3.4 Festivals page (`FestivalsScreen.kt`, `FestivalRow.kt`)

1. Masthead “ഉത്സവങ്ങൾ / Festivals”.
2. **Search field**: square 1 dp `RuleStrong` box, 56 dp tall, 16 dp body text, leading magnifier 20 dp, clear 48 dp; no rounded outlined M3 field; placeholder 16 sp `InkMuted`.
3. **Filter control**: replace `FilterChip` pills with a three-cell ruled segmented control (“എല്ലാം / All”, “അവധികൾ / Holidays”, “സാംസ്കാരികം / Cultural”): 1 dp outer rules, 1 dp divider between cells, selected cell has a 2 dp `Vermilion` bottom rule + `Ink` label; unselected labels `InkMuted`; 48 dp min height. Semantics `Role.Tab`/selected, not colour-only.
4. **Count line**: 13 sp `InkMuted`: “26 festivals”; `liveRegion = polite` when the count changes after filtering/search.
5. **Month group header**: 2 dp `RuleInk` top + red band? Use a **red band** (print section header) 40 dp tall: month native + Latin year 15 sp SemiBold `OnVermilion`; right: count 12 sp + chevron 18 dp; tapping jumps the calendar to that month. Band is square, full-width within the gutter? Full-bleed inside the page gutters.
6. **Rows**: ruled table rows (no cards), min 64 dp, 1 dp `Rule` between rows:
   - Date cell 56 dp wide, centered: numeral 24 sp Bold Serif `Ink`; weekday 11 sp (grid floor; not essential? it is essential context, so use 12 sp) `InkMuted`; public-holiday marker as a 2 dp `Vermilion` left edge on the row.
   - Content: native name 17 sp SemiBold `Ink`; English name 13 sp `InkMuted` (bilingual mode); optional square tag 11 sp “PUBLIC HOLIDAY” (`VermilionDeep` text, 1 dp `Vermilion` border, 2 dp radius) and a “REVIEW NEEDED” tag (`SaffronInk` text, 1 dp `Ochre` border) when status requires it.
   - No description in the list; description + source live on the day page. Whole row tappable → day page.
7. Empty/error states: ruled notes with a single action; distinguish “no search results”, “nothing in this filter”, “dataset out of range”.

### 3.5 Settings (`SettingsScreen.kt`)

1. Masthead with back arrow, title “ക്രമീകരണങ്ങൾ / Settings”.
2. **Text size preview** at the top (new): a 1 dp ruled box 16 dp padding showing “നവംബർ 2026 · 1” at the current effective size (respects the user multiplier); caption 12 sp “Preview”. This makes the control real and immediately understandable.
3. Sections as **red section bands** (same component as day page): Language, Appearance, Text size, Dataset, About.
4. Rows as ruled table rows (1 dp `Rule`, min 52 dp). Choice indicator: a 20 × 20 dp square, 1 dp `RuleStrong` border; selected = inner 10 × 10 dp `Vermilion` square. Keep `Role.RadioButton` + selected semantics; do not rely on fill alone. Keep text on the left, indicator right.
5. Language: native / English / both (same options, 16 sp labels + 12 sp description).
6. Appearance: system / light / dark; preview swatch 20 × 20 dp paper/night squares, not circles.
7. Text size: normal / large / extra large; label 16 sp plus live “Sample 16 sp” caption (12 sp) — the preview above shows the actual effect.
8. Dataset table: 1 dp rules, mono 12 sp for ID and coordinates; verification as square tag; coverage/generated/counts/reference location; each row label 14 sp `InkMuted`, value 15 sp `Ink`. No editing controls.
9. About: 14 sp paragraphs (not 12 sp): what the calendar is, that panchang/segments are calculated, reference location, offline-only, dataset coverage, “not affiliated with any calendar publisher”, app version. 2 dp `RuleInk` above the app name/colophon.
10. No fake toggles, no “rate us”, no empty decorative sections.

### 3.6 Full-screen day page (`DayDetailSheet.kt` → new `DayPageScreen.kt` + route)

Replace the `ModalBottomSheet` with a full-screen route (`day/{epochDay}`) so the day reads like an inside page. Keep all existing content and actions.

1. **Masthead**: back arrow; title “1 നവംബർ 2026 · ഞായർ” / “1 November 2026 · Sunday” 17 sp; right: share and favourite icon buttons (48 dp); no settings.
2. **Date header**:
   - Row: chevron-left 48 dp (previous day) · giant day numeral 72 sp Bold Serif `Vermilion` · chevron-right 48 dp (next day). Tapping chevrons calls `openDay(date ± 1)` (VM already exposes `openDay(LocalDate)`; no schema change).
   - Beneath: weekday 20 sp; Gregorian month/year 24 sp; traditional date 18 sp; era line 13 sp; 2 dp `RuleInk` cutoff.
   - Festival band(s) as on Today.
3. **Panchang table**: red band header; ruled 2-column table (Tithi, Paksha, Nakshatra, Yoga/Karana if present); labels 13 sp `InkMuted` / values 17 sp SemiBold `Ink`; footnote 12 sp: sunrise-based, reference location.
4. **Sunrise / sunset table** with 24 sp times; footnote with “calculated for <city> (IST)”.
5. **Inauspicious periods table** (when data present): red band header; three rows; times 16 sp SemiBold; footnote + “CALCULATED” square tag. Do not call them “auspicious”.
6. **Festivals section**: red band header; for each festival: native name 18 sp SemiBold; English 13 sp; public-holiday tag; description 14 sp/22; verification/status line 12 sp (`InkFaint` for non-essential, but status is essential → `InkMuted`); source publisher name (no URL needed in UI; offline).
7. **“Today’s observances / special notes” section**: only if the day has `primaryFestival` plus a reviewed note; otherwise omit. Never generate filler text like “Pradhana Visheshangal” with generic content.
8. **Verification footer**: 12 sp colophon: data status, “panchang values are calculated for Thiruvananthapuram; traditional days change at sunrise, not midnight”, dataset ID, and “not a government publication”. This is the calm, honest place for the caveat.
9. **Actions**: share (outlined square 52 dp, icon+label), favourite (icon button with state-dependent description), “View month” (outlined 52 dp) — all square, no pills.
10. Navigation: back returns to the previous destination; day state should survive configuration change; `View month` shows that month in the Calendar tab.

### 3.7 Shared section band (`SectionHeading` → `SectionBand`)

A print "section header": full-width `Vermilion` fill, 40 dp min height, 16 dp horizontal padding, native title 16 sp Bold `OnVermilion` + optional English 12 sp `OnVermilion` at 0.85 opacity on the same line (bilingual mode) or as a second line if it wraps; 2 dp `RuleInk` below; square corners. Padding 12 dp vertical. Rationale [J]: this is the reference day page's most recognisable device, and it gives strong first-sight section landmarks without cards. Accessibility: title is a heading, English secondary is not; band colour is decorative (title text carries meaning).

### 3.8 Tablet / foldable (≥600 dp)

- Month page: max content width 640 dp centred; left navigation rail (80 dp, 3 destinations, selected 2 dp vermilion left rule) replaces bottom bar; right side “selected day” panel (320 dp) shows the date block + panchang summary instead of opening the day page immediately; tapping the panel opens the full day page. [J]
- Day page: two columns at ≥840 dp — left 40 % date block + festival band; right 60 % panchang/time tables; no horizontal scroll.
- Settings: 2-column grid of sections, each max 560 dp.
- Landscape phone: keep single column; masthead 48 dp; grid rows min 64 dp; no horizontal grid scroll.

---

## 4. Keep / remove / restyle map (file + component level)

| File / component | Verdict | Required change |
|---|---|---|
| `ui/screens/CalendarScreen.kt` | keep structure, rewrite composition | month header block → era line → today line → ruled table → legend → colophon; remove `TodayStrip` card; day tap opens full-screen route |
| `ui/screens/TodayScreen.kt` | keep content, rewrite | reuse `DayDateBlock`; section bands; ruled tables; no `PaperCard`; add inauspicious table when data exists; square outlined “View month” |
| `ui/screens/FestivalsScreen.kt` | keep logic, rewrite chrome | square search, ruled segmented filter, red month bands, ruled rows; remove `FilterChip` and `OutlinedTextField` pill look |
| `ui/screens/SettingsScreen.kt` | keep controls, restyle | section bands, ruled rows, square radio indicator, text-size preview, mono dataset IDs; keep real controls only |
| `ui/screens/DayDetailSheet.kt` | **replace** with `DayPageScreen.kt` | full-screen route; same content order; prev/next day; keep share/favourite; add verification footer |
| `ui/components/TodayStrip.kt` | **delete** `TodayStrip`; split | new `TodayLine`; `TodayHero` → `DayDateBlock` reused by Today + Day page; `MonthHeader` restyle |
| `ui/components/MonthGrid.kt` | rewrite as `MonthTable` | contiguous ruled 7-column table; keep data mapping, leading blanks, row count; legend restyle |
| `ui/components/DayCell.kt` | rewrite | 3-line hierarchy; 26/13/11 sp floors; square; states as §3.2; no 8.2/9.5 sp text; accessibility description unchanged (keep `dayCellDescription`) |
| `ui/components/PaperCard.kt` | **delete** | replace with `RuledSection`/`TableSection` (rules only) — no rounded surface containers |
| `ui/components/SectionHeading.kt` | restyle → `SectionBand` | red band component; heading semantics; English secondary |
| `ui/components/InfoRows.kt` | rewrite | `TableRow` (label/value with 1 dp rule), `TimeTableRow`, keep panchang semantics; stack label/value at ≥1.3 font scale |
| `ui/components/FestivalRow.kt` | restyle | square date cell; ruled row; `HolidayBadge` pill → `SquareTag`; keep verification/status tag; `FestivalDetailItem` moves into day page |
| `ui/components/CalendarTopBar.kt` | restyle → `Masthead` | vermilion masthead + ochre rule; remove 8 sp eyebrow; back/settings 48 dp; no M3 top-app-bar look |
| `ui/components/CalendarBottomBar.kt` | restyle | flat section index, 1 dp rules, 2 dp vermilion selected top rule; no pill indicator; keep 56–64 dp height and tab semantics |
| `ui/components/EmptyStateCard.kt`, `ErrorStates.kt` | keep, restyle | square 1 dp ruled notes/boxes; no rounded cards; keep retry honesty |
| `ui/components/LoadingSkeletons.kt` | keep, restyle | static ruled-grid skeleton; remove any rounded card silhouettes; no shimmer |
| `ui/components/MonthYearPickerDialog.kt` | keep, restyle | square dialog, ruled year stepper, 4 dp max radius, 48 dp targets |
| `ui/theme/CalendarColors.kt` | rewrite tokens | adopt §2.1/2.2; demote region accent; add `SaffronInk`; darken `RuleStrong`; no dynamic colour |
| `ui/theme/CalendarTypography.kt` | rewrite | §2.3 scale; per-script families explicit; `labelSmall` 12 sp; no <12 token; keep `Micro` 11 sp custom only |
| `ui/theme/CalendarTheme.kt` | keep architecture | keep text-scale multiplier + system bar logic; masthead status icons; expose `LocalPrintTokens`/accents (masthead, rule, ruleStrong, red, saffron, paper, washes) |
| `ui/copy/Copy.kt`, `AppStrings.kt` | keep architecture, add strings | new labels: era line, today line, panchang footnote, inauspicious heading + footnote, verification footer, “calculated”, “not a government publication”; keep bilingual resolution; never machine-translate reviewed names |
| `ui/copy/CopyText.kt` | keep | bilingual primary/secondary rendering; ensure native line uses script font and no letterspacing |
| `ui/IndiaCalendarApp.kt` | keep scaffold; adjust routes | remove root `DayDetailSheet` host; add day route; keep tab state preservation; masthead parameterised |
| `ui/navigation/CalendarDestinations.kt` | keep | unchanged 3 tabs + settings route; add `DAY` route with `epochDay` argument |
| `ui/CalendarViewModel.kt` | keep API (not UI-owned) | no schema change needed for the day page: reuse `dayDetail` + `openDay`; add a `day route` argument mapping only if the Lead prefers URL-driven state |
| `ui/components/CalendarLegend` | restyle | square markers; text-only meaning; 12 sp floor |

**Explicit removals:** teal/indigo primary chrome; `primaryContainer` today card; rounded 12–28 dp shapes; `FilterChip` pills; `ModalBottomSheet` day detail; decorative sun icons in section headers; 8–9 sp eyebrow/tertiary text; “festival dot” as the only marker (keep a square + text/legend); any gradient, shadow, shimmer, or infinite animation; region accent as app identity.

---

## 5. Data implications

Current Room data (per `CalendarEntities.kt`) already has: traditional date/month/year, paksha/tithi/nakshatra, sunrise/sunset, festival rows with descriptions, `isHoliday`, `isFestival`, `festivalCount`, `primaryFestival*`, `dataStatus`, `sourceId`, `verificationStatus`. The working tree also now has `rahukalamStart/End`, `gulikakalamStart/End`, `yamagandamStart/End`, and the pipeline has `calendar-pipeline/calendar_pipeline/segments.py`. This contract endorses that direction with the following rules.

### 5.1 Add (already in flight — keep and verify)

| Field(s) | Where | Semantics | UI label/verification |
|---|---|---|---|
| `rahukalamStart`, `rahukalamEnd` | `DayEntity`, pipeline output, manifest | 8-equal-part daytime segment selected by weekday; ISO-8601 local IST strings, second precision; start/end must partition `[sunrise, sunset]` exactly and match the same sunrise/sunset used for the day | day page table row “രാഹുകാലം / Rahukalam”; footnote: “Calculated by equal division of sunrise–sunset at <reference city>. Cross-check with a printed panchang.” Status tag “CALCULATED” |
| `gulikakalamStart/End` | same | same construction, Gulika weekday cycle | same section, row 2 |
| `yamagandamStart/End` | same | same construction, Yamaganda weekday cycle | same section, row 3 |
| `segmentRuleId` (manifest, not Room) | dataset manifest | `SEG-EIGHTFOLD-DAY` + source IDs; record the weekday-cycle table version and access date | Settings → About “day periods: calculated”; no UI claim of “verified” |

Verification rules (pipeline + tests, per `docs/calendar-data-spec.md` §12.4 style):
1. Each segment start < end, and `rahukalamStart`/`end` etc. lie within `[sunrise, sunset]`.
2. The eight boundaries are monotonic and the 8th end equals `sunset`; the three named segments are distinct where the weekday mapping says so.
3. Weekday mapping matches the classical table used by the pipeline; add an anchor test reproducing the reference example (Sunday: Rahukalam = 8th part, e.g. sunrise 06:00 / sunset 18:00 → 16:30–18:00, which matches the scan's “04.30 to 06.00 pm”).
4. Cross-check at least 2 independent rank-B publisher dates before showing “reference-verified”; otherwise status stays `calculated`. Do **not** mark these values `reference-verified` merely because they are arithmetically derivable.
5. If `sunrise`/`sunset` is null, all six fields must be null; UI omits the section rather than showing placeholders.
6. Source registry must include the eight-segment rule reference (the pipeline already cites `drik-rahu-kaal` in `segments.py`; register it in `content/reference/sources.json` with access date and what it supports).

### 5.2 Derive, do not add

- **Purnima / Amavasya**: derive from `tithiIndex == 15` / `== 30` (shukla/krishna 15th) instead of adding fields; display as the tithi value (“പൗർണമി / പൂർണിമ”, “അമാവാസി”, Gujarati “પૂનમ/અમાસ”) with a footnote “tithi at sunrise; full-moon/new-moon labels follow the panchang tithi, not the evening instant”. For Gujarati amanta, the 15th of Shukla = Punam and the 15th of Vad = Amas; do not invent a “full moon day” moon-phase claim.
- **Festival count/preview in grid**: use existing `festivalCount` and `primaryFestival*`; show primary + “+N” only in the day page, not in the 11 sp grid line (no room). No new field.
- **Era line**: derive the displayed range from `traditionalMonthNative`, `traditionalYearLabelNative`, first/last `traditionalDay` in the month; never hardcode “1202”.
- **`isHoliday` / public holiday**: already present; use for wash + text tag. Do not add a second holiday flag.
- **Day page previous/next**: UI can call `openDay(date.plusDays(1))`; no data change. Guard dataset coverage edges (disable chevrons outside `DatasetInfo.coverageStart/End`).

### 5.3 Omit from v1 (and why)

- **Prayer times (Fajr/Dhuhr/Asr/Maghrib/Isha)**: omit. They require a city, a calculation method (Fajr/Isha twilight angles or interval criteria differ by authority) and often a local mosque timetable; wrong times are more harmful than missing times ([PrayTimes methods](https://praytimes.org/docs/calculation); [Fiqh Council guidance](https://fiqhcouncil.org/the-suggested-calculation-method-for-fajr-and-isha/)). The reference day page includes them because that publisher serves a specific local audience; our app covers two regions and multiple faiths. If added later, it must be a separate optional module with explicit “method/location, not an official mosque timetable” labelling and reviewer sign-off. [J]
- **Durmuhurtam, Abhijit Muhurta, Choghadiya, Bhadra, yoga/karana display**: omit v1. Yoga/karana are computable and partly in the data spec, but displaying more astrology multiplies translation/review cost and risk; add after the four core tables are native-reviewed. [J]
- **Moonrise/moonset**: optional P2, only if the pipeline adds it from the same ephemeris and labels it calculated for the reference city. [J]
- **“Pradhana Visheshangal”-style generic event list**: do not create filler. Show only real festival descriptions/notes from `FestivalEntity.descriptionNative/English`; if the field is empty, omit the paragraph. [J]

### 5.4 Verification labelling the UI must show

- Each computed section gets a small square tag: **CALCULATED** (`OchreSoft` fill, `SaffronInk` text) or **VERIFIED** (`OchreSoft` fill, `VermilionDeep` text) — text, not colour alone.
- Day-page footer: “Traditional day begins at sunrise. Panchang values and day periods are calculated for <reference city> (IST). Not a government publication.”
- Settings → About: dataset ID, coverage, verification status, source registry summary. No “official” claim.
- Festivals: `review-needed` rows get a **REVIEW NEEDED** tag in list and day page, never hidden behind a details screen. [E] data contract §4/§13 requires this.

---

## 6. Risks and non-negotiables

### 6.1 Copyright / trademark

1. **No Mathrubhumi name, logo, wordmark, masthead lettering, artwork, marketing copy, or scan** in the app, store listing, screenshots, README, or shipped assets (internal research documents may name the reference for provenance, but must not reproduce its assets). Mathrubhumi is a commercial Malayalam publisher ([Wikipedia: Mathrubhumi](https://en.wikipedia.org/wiki/Mathrubhumi)); its calendar is a product, not a public-domain template. [J]
2. The scans stay local and gitignored (`docs/reference-ui/` is already in `.gitignore`) — do not attach them to tasks, commit them, or use them as app assets. The repo's own accuracy docs say the same about third-party reference material (`docs/sources.md`, `content/reference/_raw/`). [E]
3. Copying a publisher's specific masthead/wordmark/layout signature can be copyright infringement ([India Copyright Act 1957, s.51](https://indiacode.gov.in/act/6b893162-631a-453b-a7b9-89685716889b/details); [overview](https://www.legal500.com/intelligence/india/intellectual-property/an-overview-of-the-copyright-act-1957)) and, for a confusingly similar identity, passing off/trademark infringement ([Indian trademark law](https://en.wikipedia.org/wiki/Indian_trademark_law); [passing-off explainer](https://depenning.com/blog/passing-off-trademark/)). We take **unprotectable genre conventions** (red masthead bar, ruled grid, dense tables, bilingual month line), not the publisher's distinctive mark. [J]
4. No bundled font/asset without a license file; system fonts are fine; Noto OFL needs its `OFL.txt`; no scraped illustrations/oleographs/calendar art.
5. Do not name a screen or toggle after the reference product; do not write “inspired by Mathrubhumi” in the UI or README (internal research docs may state the reference, but the shipped product must be independent).

### 6.2 Culture / religion

6. **No universal religious chrome**: no deity image, temple, lamp, diya, om, crescent, cross, or religious pattern as masthead/background/empty-state art. The repo already rejected the supplied logo concepts for this reason (`docs/branding-notes.md`); this contract extends that to the redesign. [E]
7. **Content is multi-faith and neutral**: festivals from all communities are listed with neutral categories; no “major/minor” ranking, no implied state religion; public-holiday flags are provisional and labelled as such. [E/J]
8. **Panchang is labelled traditional, not scientific fact**: show the values as printed-calendar data with “calculated” provenance; do not add advice (e.g. “avoid starting work”) or predictive claims beyond the traditional time labels. [J]
9. **Region honesty**: Malayalam flavour = Kollavarsham, Thiruvananthapuram reference; Gujarati flavour = Vikram Samvat, amanta/Kartikadi, Ahmedabad reference (`docs/calendar-data-spec.md` §5–§7). Do not present either as pan-India authority; differences elsewhere are ±1 day and must be stated in the day-page footer. [E]
10. **Language respect**: native spellings from the dataset only (native reviewer sign-off); no machine transliteration for release; no “Malayalam”/“Gujarati” text in the other script; do not letterspace/uppercase native script. [E] data contract §12.3; [J] typographic rule.

### 6.3 Product honesty

11. **No fake density**: every line in a cell must be real data or a real status; no placeholder nakshatra, no invented Rahukalam, no decorative “Pradhana Visheshangal”, no fake “edition/price/barcode”, no empty cards pretending to be content. [J]
12. **No unreadably small essential text**: hard floor 11 sp (non-essential folio) / 13 sp (essential). If it doesn’t fit, hide it and keep it accessible elsewhere; never shrink. This is the single biggest accessibility risk of a print-style redesign. [E/J]
13. **No colour-only meaning**: today, holiday, festival, selected, Sunday, error, review-needed each have a second cue (rule, tag, text, shape, semantics). [E] WCAG 1.4.1; [J] print calendars actually do this with rules/wash + text.
14. **No copyright/claims risk in store copy**: no “official”, no “government”, no “accurate panchang” claims; say “calculated for …” and link to the in-app dataset provenance. [J]
15. **No dark patterns**: no fake scarcity/ads, no “share or lose”, no infinite scroll, no fake controls; Settings only real preferences. Keep the existing rule from `docs/ui-api.md`.

### 6.4 Accessibility non-negotiables

16. Text contrast ≥ 4.5:1 (aim ≥ 7:1 for body), non-text ≥ 3:1; do not use `InkFaint` for essential text; do not use `Ochre` for text on paper. [E] WCAG 1.4.3/1.4.11.
17. 200 % font scale without clipping, overlap, or loss; 320 dp width reflow; no fixed text heights; tables stack at large font. [E] WCAG 1.4.4/1.4.10.
18. 48 dp targets (exception documented: 7-column grid on 320 dp gives ~45.7 dp; row height ≥ 76 dp and full-cell target; do not shrink further). [E] Android 48 dp; [J] documented exception.
19. TalkBack: merged grid cell descriptions include civil date, traditional date, weekday, “today”, “public holiday” and all festival names; headings; selected/checked states; icon descriptions; live regions for loading/error/search count. [E] existing `docs/ui-review/ui-design-notes.md` a11y table; [J] keep it.
20. Reduced motion; no infinite animation; focus ring visible; no orientation lock; no text in images; no `<all caps>` for native script. [E/J]

---

## 7. Responsive, large-text and dark-mode behaviour

### 7.1 Breakpoints
- `width < 360 dp`: compact; grid columns still 7 but row height 84 dp; today/festival cues simplify; no horizontal scroll.
- `360–599 dp`: standard phone; 7 columns; default density.
- `600–839 dp`: tablet, 2-pane month (grid + selected-day panel), navigation rail; max content 640 dp.
- `≥ 840 dp`: day page two columns; settings 2 columns; festival list max 720 dp centred.
- Landscape phone: single column; masthead 48 dp; grid rows 64 dp; no side rail.

### 7.2 Large text
- All text uses `sp`; no `TextUnit` in `dp`; no fixed `height` on text rows; use `heightIn(min = …)` and let content grow.
- At `fontScale ≥ 1.3`: month cell shows 2 lines (numeral + traditional); tertiary hidden; tables become stacked label-above-value; nav labels may wrap to 2 lines (min height grows to 72 dp); section bands grow.
- At `fontScale ≥ 1.6` (or width < 320 dp): replace the 7-column matrix with a **month index**: vertical list grouped by week; each row: weekday 12 sp, Gregorian date 20 sp, traditional date 14 sp, festival 14 sp; row min 56 dp; tap opens day page. This preserves all information and targets; no horizontal scrolling. [J]
- Test matrix: font scale 1.0 / 1.3 / 1.6 / 2.0 × width 320 / 360 / 412 / 800 dp × both languages × light/dark.
- Do not cap the system font scale; the app's own text-size option multiplies on top (keep current `LocalDensity` approach); ensure the two multiplies do not exceed layout capabilities — the month index fallback is the escape hatch.

### 7.3 Dark mode
- Implemented as the “lamp edition” tokens (§2.2): warm charcoal paper, warm off-white ink, deep-maroon masthead, light vermilion accents. No pure black (#000) or pure white (#FFF) surfaces. No blue-tinted dark greys.
- Re-check all contrast pairs; the red accent must lighten in dark (`#F06A5E`), the ochre rule must lighten (`#E0B45F`), holiday/today washes become very dark warm tints.
- System bars: light icons over the dark masthead; navigation bar matches `Night`.
- Dark-mode screenshots are part of acceptance (§8).

### 7.4 Bilingual mode
- Native primary, English secondary; never 50/50 noise. In the masthead, English is a small all-caps eyebrow (11 sp, tracking 1.2) or absent in NATIVE mode.
- Tables: label English on a second line only when it fits; do not shrink below 12 sp; if space is tight, the native label wins and English is available in the day page/settings.
- Never translate `traditionalDateNative`, tithi/nakshatra/festival names; use dataset strings verbatim. Keep the existing `CopyText` contract.

### 7.5 Known geometric limitation (documented, not hidden)
Seven equal columns on a 320 dp-wide device yield ≈ 45.7 dp per column; 48 dp in both dimensions is geometrically impossible without shrinking text or horizontal scroll. Decision: keep the 7-column calendar (the genre and comprehension depend on it), keep the whole-cell touch target ≥ 76 dp tall, meet WCAG 2.2 AA 24 × 24, and document the 320 dp exception in QA. On 360 dp+ devices cells are ≥ 51 dp. Do not solve this by shrinking text below the floors in §2.3. [E/J]

---

## 8. Acceptance checklist

### 8.1 Screenshot set required for sign-off

Produce native-resolution screenshots (same device/scale as the current `screenshots/`, light + dark) for **each** region:
1. Calendar month (current month, a festival/holiday month, and a month with today off-screen)
2. Today page
3. Festivals page (search active and filter active)
4. Settings
5. Full-screen day page (a festival/public-holiday day with panchang and day periods; a plain day with no festival)
6. Month page at font scale 1.3 and 2.0
7. Month index (huge-text fallback) at 2.0
8. Day page at font scale 2.0
9. 320 dp width month page
10. Tablet 800 dp month + day page

Screenshots must be captured from the built APKs, not mockups. The reference scans must not appear in any screenshot or store asset.

### 8.2 Visual review checklist (pass/fail per screenshot)

- [ ] Masthead is flat vermilion (deep maroon in dark), 56 dp + status inset, white/near-white title and icons, 3 dp ochre rule at the bottom; no gradient/shadow/rounded corner.
- [ ] There is **no** floating rounded card, no elevation shadow, no pill chip, no stadium-shaped container, no 12–28 dp radius anywhere. Max corner radius 4 dp (buttons/picker), 2 dp (tags), 0 dp (tables/cells/bands).
- [ ] Month table is contiguous 7 columns with visible hairline rules, no gutters between cells, equal column widths, full width between page gutters; outer border 1 dp.
- [ ] Grid cells show exactly the intended hierarchy: numeral 26 sp (or 24 sp compact), traditional label 13 sp, tertiary 11 sp **or no tertiary at all** — nothing at 8–10 sp.
- [ ] Sunday column/numeral vermilion; public holiday has wash **and** left rule **and** is named in the legend/spoken description; today has wash + 2 dp vermilion top rule; selected is vermilion fill with white text. No state relies on colour alone.
- [ ] Festival names in the grid are never truncated to an unreadable fragment; if they do not fit, the cell shows the festival marker and the name is available in the day page and TalkBack.
- [ ] Era line is present and correct in both languages: “Kollavarsham 1202 · Thulam 1–30” / “Vikram Samvat 2083 · Kartak …”; digits/strings come from the dataset, not hardcoded.
- [ ] Today line is a ruled row, not a filled card; “Go to today” appears when off-month.
- [ ] Legend is present and explains every visual state in words.
- [ ] Day page uses red square section bands and ruled tables; panchang, sunrise/sunset and day periods are readable without zoom; each computed section carries a CALCULATED tag and a location/verification footnote.
- [ ] Settings uses real controls only; text-size preview shows the actual rendering; dataset/verification facts are present; no fake controls.
- [ ] Festivals: search field square and 56 dp; filter is a ruled segmented control, not pills; month headers are red bands; rows are ruled, not cards; review-needed/public-holiday tags are visible as text.
- [ ] No Mathrubhumi name/logo/artwork, no deity/temple/lamp imagery, no copyrighted scan, no decorative religious marker.
- [ ] Dark mode uses the lamp tokens: no #000, no #FFF surface, red lightened, rules visible, all text contrast re-checked.
- [ ] At 200 % font scale: no clipped or overlapping text; all screens scroll; tables stack; no 8-column squeeze; month index appears if needed.
- [ ] At 320 dp: no horizontal scroll; grid still comprehensible; targets ≥ 45.7 dp (documented exception) with 76 dp rows; no text below floors.
- [ ] Screenshot looks like a printed regional calendar, not a Material-3 template: the first glance reads masthead → month/era → ruled date table; the page is full of information, not empty space.

### 8.3 Accessibility review checklist

- [ ] All text contrast: body/ink ≥ 7:1 on paper (measured), labels ≥ 4.5:1, non-text rules ≥ 3:1 for structural rules; `Ochre` never used for text; `InkFaint` only for non-essential folio.
- [ ] No essential text below 13 sp; no text below 11 sp; native text letterSpacing = 0; line height ≥ 1.4× for native script.
- [ ] Touch targets: 48 × 48 dp minimum for every control, row, nav item, tab, chevron, tag action; whole grid cell is the target; 320 dp exception documented.
- [ ] TalkBack script: grid cells read “Sunday, 1 November 2026, Thulam 15, today, public holiday, Onam”; headings announced; selected/checked states announced; icons labelled; live regions for loading/error/search count.
- [ ] Keyboard/switch access: focus order follows reading order; focus ring visible (2 dp); no focus traps; back works; day page previous/next reachable.
- [ ] Dynamic type: 200 % system font scale + app Extra-large (1.3) tested; content not lost; layout grows; no clipping at 320 dp.
- [ ] Colour-blind check: states (today/holiday/festival/selected/Sunday) all have non-colour cues; legend text; semantics.
- [ ] `contentDescription`/`onClickLabel` present on icon-only buttons; share/favourite state-dependent descriptions.
- [ ] Motion: no infinite animations; transitions ≤ 200 ms; reduced-motion respected.
- [ ] No text in images; no canvas-drawn labels; no `drawText` for essential content.

---

## 9. Evidence log and sources

Evidence used in this document (grouped):

**Print/editorial**
- SJSU AJEEP, Tim Mitchell, *Introduction to Newspaper Design for Print* — https://www.sjsu.edu/ajeep/docs/NewspaperDesign.pdf
- Material 3 Expressive (context for expressive hierarchy) — https://m3.material.io/blog/building-with-m3-expressive
- Material 3 density — https://m3.material.io/foundations/layout/grids-spacing/density

**Homogenization / generic AI design**
- Goree, Doosti, Crandall, Su, *Investigating the Homogenization of Web Design: A Mixed-Methods Approach*, CHI 2021 — https://dl.acm.org/doi/fullHtml/10.1145/3411764.3445156
- Shin, Gao, Pang, Lee, Reinecke, Tseng, *Interrogating Design Homogenization in Web Vibe Coding*, 2026 — https://arxiv.org/html/2603.13036v1
- Wikipedia, *AI slop* — https://en.wikipedia.org/wiki/AI_slop

**Indian regional calendars / panchang**
- Wikipedia, *Malayalam calendar* — https://en.wikipedia.org/wiki/Malayalam_calendar
- Wikipedia, *Panchangam* — https://en.wikipedia.org/wiki/Panchangam
- IMD, *Rashtriya Panchang* (Positional Astronomy Centre) — https://mausam.imd.gov.in/imd_latest/contents/rashtriy_panchang.php
- Wikipedia, *Rāhukāla* — https://en.wikipedia.org/wiki/R%C4%81huk%C4%81la
- Drik Panchang, *Rahu Kaal* (rank-B publisher; eight-segment method) — https://www.drikpanchang.com/panchang/rahu-kaal.html
- PrayTimes, *Prayer Times Calculation* (method differences) — https://praytimes.org/docs/calculation
- Fiqh Council of North America, *How should the times of Fajr and Isha be calculated?* — https://fiqhcouncil.org/the-suggested-calculation-method-for-fajr-and-isha/

**Older adults / accessibility**
- NN/g, Lexie Kane, *Usability for Older Adults: Challenges and Changes* (2019) — https://www.nngroup.com/articles/usability-for-senior-citizens/
- NN/g, Aurora Harley, *Touch Targets on Touchscreens* (2019) — https://www.nngroup.com/articles/touch-target-size/
- Hou, Anicetus, He, *How to design font size for older adults: A systematic literature review with a mobile device* (Frontiers in Psychology, 2022) — https://pmc.ncbi.nlm.nih.gov/articles/PMC9376262/
- Gomez-Hernandez, Ferre, Moral, Villalba-Mora, *Design Guidelines of Mobile Apps for Older Adults: Systematic Review and Thematic Analysis* (JMIR mHealth uHealth, 2023) — https://mhealth.jmir.org/2023/1/e43186
- W3C, *WCAG 2.2 Understanding SC 1.4.3 Contrast (Minimum)* — https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html
- W3C, *Understanding SC 1.4.4 Resize Text* — https://www.w3.org/WAI/WCAG22/Understanding/resize-text.html
- W3C, *Understanding SC 1.4.10 Reflow* — https://www.w3.org/WAI/WCAG22/Understanding/reflow.html
- W3C, *Understanding SC 1.4.12 Text Spacing* — https://www.w3.org/WAI/WCAG22/Understanding/text-spacing.html
- W3C, *Understanding SC 2.5.8 Target Size (Minimum)* — https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html
- Material 3, *Touch targets / structure* (48 dp) — https://m3.material.io/foundations/designing/structure
- Android Developers, *Android 14 features: non-linear font scaling up to 200%* — https://developer.android.com/about/versions/14/features

**Fonts**
- Google Fonts, *Noto Serif Malayalam* — https://fonts.google.com/noto/specimen/Noto+Serif+Malayalam
- Google Fonts, *Noto Sans Malayalam* — https://fonts.google.com/noto/specimen/Noto+Sans+Malayalam
- Google Fonts, *Noto Serif Malayalam OFL license* — https://github.com/google/fonts/blob/main/ofl/notoserifmalayalam/OFL.txt
- Google Noto documentation, *Use Noto fonts* — https://notofonts.github.io/noto-docs/website/use/

**Publisher / legal context**
- Wikipedia, *Mathrubhumi* — https://en.wikipedia.org/wiki/Mathrubhumi
- India Code, *The Copyright Act, 1957* — https://indiacode.gov.in/act/6b893162-631a-453b-a7b9-89685716889b/details
- Legal500, *An Overview Of The Copyright Act, 1957* — https://www.legal500.com/intelligence/india/intellectual-property/an-overview-of-the-copyright-act-1957
- Wikipedia, *Indian trademark law* — https://en.wikipedia.org/wiki/Indian_trademark_law
- De Penning & De Penning, *Essential Guide to Passing Off in the Indian Trademarks Act, 1999* — https://depenning.com/blog/passing-off-trademark/

**Internal evidence**
- `docs/calendar-data-spec.md` — conventions, verification vocabulary, 2027 anchors, reference locations.
- `docs/ui-api.md` — state/actions contract, required UX, 48 dp, contrast, motion rules.
- `docs/ui-review/ui-design-notes.md` — current implementation and measured contrast table.
- `docs/branding-notes.md` — decision not to ship religious artwork/logo concepts.
- The three reference scans and ten screenshots listed in the task — analysed locally; not redistributed.

---

## 10. Implementation order (suggested, not a scope change)

1. **P0 — tokens + chrome:** `CalendarColors.kt`, `CalendarTypography.kt`, `CalendarTheme.kt`, `CalendarTopBar.kt` (masthead), `CalendarBottomBar.kt`, `SectionBand`, `RuledSection` replacements. This alone removes the "generic M3" look.
2. **P0 — month page:** `MonthTable` + `DayCell` rewrite + era line + today line + legend + colophon. This is the identity screen.
3. **P0 — day page:** full-screen route, date header, section bands, panchang/sunrise/day-period tables, festival + verification footer. Remove the bottom sheet.
4. **P1 — Today, Festivals, Settings restyle** using the same primitives.
5. **P1 — large-text month index, stacked tables, dark-mode token polish.**
6. **P2 — tablet two-pane/rail, bilingual refinements, optional OFL serif masthead (only after native review).**
7. Run screenshot + a11y checklist (§8) before declaring done; regenerate the ten screenshots plus day page, large text and dark variants.

---

## Appendix A — quick token sheet (drop-in constants)

```kotlin
// Light "day edition"
val Paper = Color(0xFFF7F0E2)
val PaperHigh = Color(0xFFFFFCF5)
val PaperTint = Color(0xFFF0E7D7)
val PaperDeep = Color(0xFFE6DBC8)
val PaperEdge = Color(0xFFD7CAB4)
val Ink = Color(0xFF1A1511)
val InkMuted = Color(0xFF55483A)
val InkFaint = Color(0xFF736553)     // non-essential folio only
val Rule = Color(0xFFCBBFA9)        // 0.75 dp decorative hairline
val RuleStrong = Color(0xFF8E7F6A)  // 1 dp structural
val RuleInk = Ink                    // 2 dp section rule
val Vermilion = Color(0xFFB3261E)
val VermilionDeep = Color(0xFF8B1C17)
val HolidayWash = Color(0xFFF3E1DC)
val TodayWash = Color(0xFFF6EEDC)
val Ochre = Color(0xFF9C6A10)        // non-text only
val SaffronInk = Color(0xFF7E5409)  // text-safe saffron
val OchreSoft = Color(0xFFE9D6AE)
val OnVermilion = Color(0xFFFFFFFF)

// Dark "lamp edition"
val Night = Color(0xFF14110E)
val NightPaper = Color(0xFF1C1814)
val NightPaperHigh = Color(0xFF26211B)
val NightInk = Color(0xFFF1E7D7)
val NightInkMuted = Color(0xFFC7BAA7)
val NightInkFaint = Color(0xFFA99B87)
val NightRule = Color(0xFF4B4136)
val NightRuleStrong = Color(0xFF8A7A62)
val NightMasthead = Color(0xFF3B1E1A)
val NightVermilion = Color(0xFFF06A5E)
val NightHolidayWash = Color(0xFF2D1D1A)
val NightTodayWash = Color(0xFF2C271E)
val NightOchre = Color(0xFFE0B45F)
```

```kotlin
// Sizes / weights that must not drift
val DayNumeral = 72.sp
val MonthTitle = 30.sp
val GridNumeral = 26.sp
val GridTraditional = 13.sp
val GridTertiary = 11.sp        // hidden at fontScale >= 1.3
val Body = 16.sp
val TableValue = 17.sp
val TableLabel = 14.sp
val Footnote = 12.sp
val Micro = 11.sp                 // folio only
val Hairline = 0.75.dp
val StructuralRule = 1.dp
val SectionRule = 2.dp
val MastheadRule = 3.dp
val TagRadius = 2.dp
val ButtonRadius = 4.dp
val TableRadius = 0.dp
val CellRadius = 0.dp
val MinTarget = 48.dp
val GridRowHeight = 72.dp      // 84 dp large text; month index rows 56 dp
```
