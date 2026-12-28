# India Calendar 2027 — Technical Contract (v1)

This contract is the boundary between the Python data pipeline and the Android app.
Both sides must not drift from it without updating this file.

## 1. Milestone 1 scope

- One shared Android codebase, two product flavours: **Malayalam** and **Gujarati**.
- Full offline daily data from **2026-01-01 through 2028-12-31** (1,096 days), so
  "today" (2026-11-01), every 2027 date, and both year transitions work offline.
- Native-language-first UI, optional English, large-text mode, dark mode.
- Calendar / Today / Festivals / Horoscope, with Settings in the top bar.
- No account and no location permission. Calendar data needs no network.

## 2. Pipeline outputs

Per region, commit:

```
content/<region>/calendar-2027.json     # canonical seed consumed by app
content/<region>/calendar-2027.sqlite   # optional QA artifact, not shipped
content/<region>/days.csv               # human-reviewable dump
content/<region>/festivals.csv          # human-reviewable dump
content/<region>/manifest.json          # version + checksums + coverage
```

`calendar-2027.json` shape:

```jsonc
{
  "schemaVersion": 1,
  "datasetId": "malayalam-2027.5",
  "region": "malayalam",
  "locale": "ml-IN",
  "timezone": "Asia/Kolkata",
  "referenceLocation": { "name": "Thiruvananthapuram", "lat": 8.5241, "lon": 76.9366, "elevationM": 10 },
  "calendarNameNative": "മലയാളം കലണ്ടർ",
  "calendarNameEnglish": "Malayalam Calendar",
  "coverage": { "start": "2026-01-01", "end": "2028-12-31" },
  "generatedAt": "2026-11-01T00:00:00+05:30",
  "generatorVersion": "1.2.2",
  "verification": "calculated-and-cross-checked", // or "reference-verified"
  "days": [ /* DayRecord */ ],
  "festivals": [ /* FestivalRecord */ ],
  "sources": [ /* SourceRecord */ ]
}
```

### DayRecord

| key | type | required | notes |
|---|---|---|---|
| `epochDay` | int | yes | `java.time.LocalDate.toEpochDay()`; primary key |
| `date` | string | yes | ISO `yyyy-MM-dd` |
| `gregorianYear` / `gregorianMonth` / `gregorianDay` | int | yes | civil date |
| `weekdayIso` | int | yes | Monday=1 … Sunday=7 |
| `traditionalYear` | int | yes | Kollavarsham / Vikram Samvat |
| `traditionalYearLabelNative` | string | yes | e.g. `കൊല്ലവർഷം 1202`, `વિક્રમ સંવત ૨૦૮૩` |
| `traditionalMonthIndex` | int | yes | 1–12, region order |
| `traditionalMonthNative` | string | yes | e.g. `മകരം`, `માઘ` |
| `traditionalMonthEnglish` | string | yes | transliteration |
| `traditionalDay` | int | yes | day of traditional month |
| `traditionalDateNative` | string | yes | display-ready e.g. `1202 മകരം 17` |
| `traditionalDateEnglish` | string | yes | e.g. `17 Makaram 1202` |
| `pakshaNative` / `pakshaEnglish` | string? | no | lunar fortnight; null for solar-only days |
| `tithiIndex` | int? | no | 1–30 |
| `tithiNative` / `tithiEnglish` | string? | no | display names |
| `nakshatraIndex` | int? | no | 1–27 |
| `nakshatraNative` / `nakshatraEnglish` | string? | no | display names |
| `sunrise` / `sunset` | string? | no | ISO-8601 with +05:30, calculated for reference location |
| `rahukalamStart` / `rahukalamEnd` | string? | no | calculated day segment, ISO-8601 +05:30 |
| `gulikakalamStart` / `gulikakalamEnd` | string? | no | calculated day segment, ISO-8601 +05:30 |
| `yamagandamStart` / `yamagandamEnd` | string? | no | calculated day segment, ISO-8601 +05:30 |
| `isHoliday` | bool | yes | public holiday / major observance |
| `isFestival` | bool | yes | any festival or observance |
| `festivalCount` | int | yes | 0..n |
| `primaryFestivalNative` | string? | no | first festival, display hint |
| `primaryFestivalEnglish` | string? | no | first festival, display hint |
| `dataStatus` | string | yes | `verified`, `calculated`, `review-needed` |

### FestivalRecord

| key | type | required | notes |
|---|---|---|---|
| `id` | string | yes | stable slug, e.g. `ml-thiruvonam-onam-2027` |
| `epochDay` | int | yes | |
| `date` | string | yes | ISO |
| `nameNative` | string | yes | |
| `nameEnglish` | string | yes | |
| `category` | string | yes | `religious`, `national`, `harvest`, `cultural`, `observance` |
| `isPublicHoliday` | bool | yes | |
| `descriptionNative` | string? | no | plain wording; required when `descriptionEnglish` is set |
| `descriptionEnglish` | string? | no | plain wording, no internal codes |
| `sourceId` | string | yes | FK to `SourceRecord.id` |
| `verificationStatus` | string | yes | `reference-verified`, `calculated`, `review-needed` |
| `ruleId` | string | yes | rule that produced the date |
| `priority` | int | yes | higher is listed first on a shared day |
| `notes` | string? | no | research note on a conflict or correction; required when `review-needed` |
| `altDate` | string? | no | ISO date given by another source or convention; only on `review-needed` rows; null or absent if there is none |

### SourceRecord

`id`, `title`, `publisher`, `url`, `accessedOn`, `notes`.

## 3. SQLite QA artifact

Same field names, snake_case columns, tables `day`, `festival`, `source`, `metadata`.
The app ships JSON, not the SQLite file, and seeds Room once on first launch.
This avoids Room prepackaged-database identity-hash fragility and lets us update
datasets atomically by version. Room remains the runtime source of truth.

## 4. Accuracy rules (non-negotiable)

1. Every calculated festival carries a rule ID and source reference.
2. Never invent a festival date to fill a grid. Omit or mark `review-needed`.
3. Location-dependent values (sunrise/sunset) use the region's reference location
   and `Asia/Kolkata`; the app must label them as such.
4. Tithi/nakshatra/sankranti boundaries are computed as instants, then mapped to
   the civil day using the documented regional rule.
5. The coverage must include 2026-01-01..2028-12-31 so New Year transitions are tested.
6. `pytest` must verify: contiguous days, unique dates, valid indexes, festival
   referential integrity, known anchor dates, and coverage boundaries.
7. A date is not `reference-verified` unless it was compared against a citable
   external authority and the evidence is recorded in the source registry.
8. For 2026 and 2027, official Gujarat and Kerala holiday lists correct dates and holiday
   flags through `content/reference/official-holiday-overrides.csv`, citing the list.
9. Rebuilding unchanged data leaves every file under `content/` unchanged.

## 5. Android baseline

- `minSdk 26`, `targetSdk 36`, `compileSdk 36`
- Kotlin 2.2.x, Compose BOM 2025.10.01, Material 3, Room 2.8.x, DataStore 1.1.x
- AGP 8.13.2 / Gradle 8.13 / JDK 21
- Package root `com.bharatcalendar`
- Flavours: `malayalam`, `gujarati`
- App IDs: `com.bharatcalendar.malayalam`, `com.bharatcalendar.gujarati`
- `INTERNET` is used only by the horoscope and its translation; the calendar works offline.
- Accessibility: 48dp touch targets, scalable text, content descriptions,
  no colour-only meaning, dark/light contrast >= 4.5:1 for body text.

## 6. Design contract

- Familiar printed-calendar feel, not a dashboard.
- Today immediately visible on open; native traditional date as a first-class line.
- Four bottom destinations: **Calendar, Today, Festivals, Horoscope**.
- Settings via top-bar icon.
- Month grid: seven columns, large Gregorian numeral, small native date, dot for
  festival, clear today ring.
- Festival information must never rely on a dot alone; screen readers get full text.
- Regional identity through accent colour and script, not religious iconography.
- Accent: Malayalam deep teal `#0F5B52` + warm gold; Gujarati indigo `#2C3E77`
  + saffron. Background warm paper `#FBF7EF`, dark `#151412`.
- Font: Android system Noto Sans/Serif for both scripts; no decorative fonts.
- Motion: restrained, <=200ms, no infinite animations.

