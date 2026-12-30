# Editions

One folder per app. Names, month starts and festivals come from
`docs/research-2027/`; the build adds calculated sunrise, sunset, tithi and nakshatra.

Build and check (from the repository root). Output goes to `content/datasets/<id>/`:

    $env:PYTHONPATH=".pylibs;calendar-pipeline"; python -m calendar_pipeline.editions <id>

Then `python tools/make_editions.py` updates the Android folders.

## `<id>/edition.json`

```json
{
  "id": "tamil",
  "ui": "ta",
  "appName": "தமிழ் காலண்டர் 2027",
  "appNameEnglish": "Tamil Calendar 2027",
  "languageName": ["தமிழ்", "Tamil"],
  "calendarNameNative": "தமிழ் காலண்டர்",
  "calendarNameEnglish": "Tamil Calendar",
  "locale": "ta-IN",
  "city": {"native": "சென்னை", "english": "Chennai", "lat": 13.0827, "lon": 80.2707},
  "months": {"mode": "list", "starts": [
     {"date": "2026-12-16", "native": "மார்கழி", "english": "Margazhi", "index": 9},
     {"date": "2027-01-15", "native": "தை", "english": "Thai", "index": 10}
  ]},
  "years": [
     {"from": "2026-01-01", "number": 2056, "native": "பராபவ ஆண்டு"},
     {"from": "2027-04-14", "number": 2058, "native": "பிலவங்க ஆண்டு"}
  ],
  "dayNumber": "sequential",  // "tithi", "sequential" or "none"
  "panchang": true,
  "cellNakshatra": true,
  "cycleLine": null,
  "tithiNames": [["native", "english"], "... 16: 1..14, Purnima, Amavasya"],
  "pakshaNames": [["native", "Shukla"], ["native", "Krishna"]],
  "pakshaMarks": [["native short", "Sud"], ["native short", "Vad"]],
  "nakshatraNames": [["native", "english"], "... 27, Ashwini first"],
  "weekdayTiny": null,
  "digits": null,
  "birthday": "star"
}
```

- `ui`: which strings file in `_strings/` the app uses.
- `months.mode`: `amanta` or `purnimanta` (computed; give `"names"`: 12 `[native, english]`
  pairs, **Chaitra first**, and `adhikaPrefix`), or `list` (give `starts`; the first one must be
  on or before 2027-01-01, and `firstDay` may set the number of its first day).
- `years`: the year number and native label that apply from each date.
- `dayNumber`: `tithi` shows paksha and tithi in the day box (needs `pakshaMarks`);
  `sequential` counts days from the month start.
- `panchang`: `false` removes tithi, nakshatra and Rahu Kalam (community and civil calendars).
- `cellNakshatra`: show the star (or cycle day) in each day box.
- `cycleLine`: a repeating day-name cycle shown where the star would be, e.g. the Khasi
  8-day market week: `{"names": [[n, e], ...], "anchorDate": "2027-07-12", "anchorIndex": 0,
  "label": ["Market day native", "Market day"]}`.
- `dayNumbers`: optional `{"2027-03-09": 1}` overrides where a calendar skips or repeats a day.
- `digits`: the native zero digit (for example `"०"`) if day numbers use native digits.
- `birthday`: `star`, `tithi` or `none`.

## `<id>/festivals.json`

A list of 2027 entries:

```json
{"date": "2027-04-14", "native": "தமிழ் புத்தாண்டு", "english": "Tamil New Year",
 "category": "cultural", "holiday": true, "major": true,
 "descNative": "...", "descEnglish": "..."}
```

`category` is `religious`, `national` or `cultural`. `holiday` means a public holiday in the
app's main state. `major` marks the few days that should win when several share a date.
Descriptions are optional. `altDate` (ISO) records a disputed alternative.

## `_strings/<lang>.json`

Same keys as `_strings/en.json`. Keep placeholders such as `%1$d` and `%1$s`.
`names.weekdaysFull` and `weekdaysShort` start on Monday; `weekdayTiny` starts on Sunday.
