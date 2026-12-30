# Data

| Apps | Source | Builder | Years |
|---|---|---|---|
| Malayalam, Gujarati | `content/reference/` and the pipeline's festival rules | `calendar_pipeline` | 2026 to 2028 |
| The other 30 | `content/editions/`, taken from [the research pack](../research-2027/README.md) | `calendar_pipeline.editions` | 2027 |

Both calculate sunrise, sunset, tithi and nakshatra from JPL DE421 with the Lahiri ayanamsa, for
one reference city.

## How far to trust it

- Malayalam and Gujarati: see the [accuracy notes](accuracy-notes.md) and [sources](sources.md).
- The other 30: the research pack was spot-checked on 30 December 2026 (weekdays, astronomy, about
  20 major festivals, the central and Kerala holiday lists). Regional dates were not checked one by
  one. Some state holiday lists were partly filled from general knowledge.
- Most source links in the research pack are temporary search redirects that expire. Replace them
  before citing the pack as evidence.

Entries with a disputed date carry `altDate`, and the app shows the other date.

## Files per app (`content/datasets/<app>/`)

`calendar-2027.json` is what the app bundles. Malayalam and Gujarati also keep `days.csv`,
`festivals.csv`, `calendar-2027.sqlite` and `manifest.json` for review.
