# Design v2 — clean white calendar, single-screen month

> Superseded by the 2027 edition design. The colours, month page and cell rules below
> describe v2.0.0 and are kept for history. See "2027 edition" at the end.

v2.0.0 replaces the cream "aged paper" look with a crisp white-and-red calendar sheet
and makes the month page fit one screen without scrolling. This note records the
references, the decisions and what changed.

## References

Feature and UX cues were taken from the leading Malayalam calendar apps and the
classic print almanac; no artwork, wordmark or layout was copied.

| Source | What we took |
|---|---|
| [Manorama Calendar 2027](https://apps.apple.com/us/app/manorama-calendar-2027/id1448226707) (Malayala Manorama) | Month view as the home screen; today at a glance; jump to a date; search for special days; offline-first; a clean, uncluttered sheet |
| [Mathrubhumi Calendar](https://apps.apple.com/in/app/mathrubhumi-calendar/id1313655526) | Day page with panchang, Rahu Kalam / Yamagandam / Gulika Kalam; festivals and special days; "everything available in each page" |
| [Drik Panchang](https://play.google.com/store/apps/details?id=com.drikp.core) | Swipe between months; traditional panchang in vertical ruled rows; day detail as the place for depth |
| The printed Mathrubhumi / Manorama month page (supplied references) | Ruled 7-column table, red Sundays and festivals, bold civil numeral, traditional day under it, festival name in red, month-start line |

What we deliberately did **not** take: ads, astrology predictions, prayer timings,
organizer/notes, multi-edition switching — none of these are in this edition's data
contract, and fake controls would be worse than absence.

## Theme — white paper, red ink

| Role | Light | Dark |
|---|---|---|
| Page | `#FFFFFF` pure white | `#0E0E0F` near-black |
| Tint strip (today bar, weekday header, month-start line) | `#F6F5F3` | `#1E1E20` |
| Ink | `#161616` | `#F3F1ED` |
| Muted ink | `#5A5A5A` | `#B9B5AE` |
| Rule / strong rule | `#E6E3DE` / `#B8B2AA` | `#2E2E31` / `#55555A` |
| Red accent (regional) | Malayalam `#B3261E`, Gujarati `#A63A1B` | light salmon `#FF6B5E` for text; deep maroon `#4A1512` masthead |
| Masthead rule | gold `#C9973B` | gold `#E0B45F` |
| Holiday wash | `#FDECEA` | `#2A1614` |

The cream/beige paper (`#F7F0E2`) and ochre-tinted surfaces are gone. The masthead
stays red with white type (the calendar cover), the page is white, rules are light
grey, and red is reserved for Sundays, festivals, today and the active tab.

## Month page — one screen, no scroll

```
┌────────────────────────────────────────────┐
│ red masthead · app title · settings        │  48dp + status bar
├────────────────────────────────────────────┤
│ ● TODAY  Saturday, 26 December 2026 · …  › │  compact today bar (opens Today)
├────────────────────────────────────────────┤
│  ‹        December 2026        [Today]  ›  │  month title taps to the picker
│                 DECEMBER                   │
├────────────────────────────────────────────┤
│ Kollavarsham 1202 · Vrishchikam – Dhanu  2 festivals · 1 holiday │
│ [25 Christmas] [27 Mandala Pooja] …        │  tappable chips, scroll only if many
├────────────────────────────────────────────┤
│  1202 Dhanu 1 · 16 December                │  month-start line
│  Sun Mon Tue Wed Thu Fri Sat               │
│  ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┐│
│  │  1  │  2  │  3  │  4  │  5  │  6  │  7  ││  rows share the remaining height
│  │ 15  │ 16  │ 17  │ 18  │ 19  │ 20  │ 21  ││  equally (5 or 6 rows)
│  │ …   │ …   │ …   │ …   │ …   │ …   │ …   ││
│  └─────┴─────┴─────┴─────┴─────┴─────┴─────┘│
├────────────────────────────────────────────┤
│ ■ Festival  □ Today  ░ Holiday        (i)  │  compact legend + info sheet
├────────────────────────────────────────────┤
│   Calendar      Today      Festivals       │  bottom navigation
└────────────────────────────────────────────┘
```

- **No vertical scroll on the month page.** The table fills the remaining height; rows
  are equal. The only scrolling is the key-date chip strip (horizontal, only when a
  month has more chips than fit).
- **Swipe left/right** on the table changes month (56 dp threshold); arrows and the
  month picker remain.
- **Today pill** appears in the masthead when browsing another month.
- **Key-date chips** are tappable and open that day.
- **Info sheet (ⓘ)** explains the marks, how to use the page, the era and the data
  (dataset id, verification, coverage, reference location).
- **Day page** (tap a day) keeps the full panchang, sunrise/sunset, Rahu Kalam,
  Gulika Kalam, Yamagandam, festivals, provenance and share/favourite — it scrolls.
- **Today** and **Festivals** and **Settings** scroll as before, restyled to white.

## Cell rules (unchanged logic, tuned for the fit)

- 27 sp bold civil numeral, 13.5 sp bold traditional day, 11 sp detail line.
- Red observances wrap to two lines; when they do, the nakshatra line is dropped so
  the cell never exceeds four lines. Nakshatras show when they fit on one line.
- At ≥ 1.3× text the detail lines are replaced by a red dot on festival/holiday days.
- At ≥ 1.5× system font scale the base sizes step down (21 sp numeral) so the month
  still fits; the effective size stays large.
- Today = 2 dp red border; selected = red fill with white text; holiday = light red
  wash + red text; Sunday = red numeral.

## Accessibility notes

- Legend labels shorten at ≥ 1.25× ("Festival / Today / Holiday") so the row fits.
- Filter tabs remain 48 dp, selectable; search field has an accessible name.
- Contrast: ink on white 17.9:1, muted ink 7.0:1, red on white 6.5:1 (Malayalam) /
  6.4:1 (Gujarati), white on red 6.5:1, dark ink on near-black 16.9:1, salmon on
  near-black 8.9:1.

## 2027 edition

White paper, black ink and one red, the same in every language app.

| Role | Light | Dark |
|---|---|---|
| Page | `#FFFFFF` | `#121212` |
| Subtle surface (weekday row, sheets in dark) | `#F4F4F4` | `#1E1E1E` |
| Ink / muted ink | `#141414` / `#555555` | `#E8E8E8` / `#ADADAD` |
| Rule / strong rule | `#D9D9D9` / `#8C8C8C` | `#303030` / `#6C6C6C` |
| Red | `#C4161C` | same hue at full brightness for text; `#C4161C` for the today circle |
| Header | red with white type | page colour with a rule under it |

- Red marks Sundays, holidays, festivals, today and the open tab, and fills the
  light header. Selection is drawn in ink: a box in the month table, a filled
  segment in switches and pickers.
- No gold, tinted washes, pills, cards or capital-letter labels. A public holiday
  is written out in words.
- Type uses 13, 16, 20 and 24 sp, 12 sp in month cells, and condensed bold
  numerals for dates.
- A month cell holds what people check daily: the date, the traditional date, the
  nakshatra (Malayalam; the Gujarati date is already the tithi) and the festival,
  with the moon marks in its corner. Long star names are narrowed or set on two
  lines, and a festival named after its star is written once, in red.
- Tapping a cell raises a panel with everything else about that day. The month's
  special days are listed under the table.

### Events, reminders and widgets

- An event has a name, and optionally a time and a reminder. Its day box gets an
  ink bar; the name appears under the month, in the day panel and under
  Festivals, "Mine". Ink, so it never reads as a festival.
- Birthday by star (Malayalam) or tithi (Gujarati): month, then star or tithi,
  then the name. The later of two occurrences in a traditional year is ticked.
  Families differ, so the screen says to check, and the choice can be changed.
  Native review of this rule is still needed.
- Festival reminders are off by default and arrive at 6 PM the day before. Event
  reminders arrive at their time, or 8 AM.
- Widgets follow the phone's light or dark setting and the app's language. The
  month widget adds two-line star names and festival names when its rows are tall
  enough.
- Left out on purpose: week and hour views, tasks, invitations, and reading the
  phone's other calendars.
