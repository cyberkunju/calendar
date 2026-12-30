# Design

White paper, black ink and one red, the same in every app.

## Colour and type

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

## Events, reminders and widgets

- An event has a name, and optionally a time and a reminder. Its day box gets an
  ink bar; the name appears under the month, in the day panel and under
  Festivals, "Mine". Ink, so it never reads as a festival.
- Birthday by star or tithi, depending on the calendar (none for civil, Hijri and community
  editions): month, then star or tithi,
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

## Across editions

- The day box shows what the calendar uses: the traditional day, "Sud/Vad" with the tithi, the
  star, or the market day. Civil calendars show only the date.
- Urdu and Sindhi lay out right to left. Times keep their left-to-right order.
- Each script has its own bundled Noto Serif (Noto Naskh Arabic for Urdu and Sindhi).
- The Horoscope tab exists only in Malayalam and Gujarati, so the others have three tabs.
- The app asks once, on first launch, to show notifications. Announcements have their own
  Android channel, so a person can switch them off and keep reminders.
