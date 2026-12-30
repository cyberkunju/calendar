# Overview

## One app, many editions

Every app is a Gradle product flavour of `android/app`. The code is shared. A flavour supplies:

| Part | Malayalam, Gujarati | The other 30 |
|---|---|---|
| Data | `content/datasets/<app>/calendar-2027.json` | the same |
| Interface text | `ui/copy/Copy.kt` | `src/<app>/java/.../FlavourCopy.kt`, generated |
| Build settings | written in `build.gradle.kts` | read from `android/app/editions.json`, generated |
| Font, icon, widget strings | `src/<app>/res` | the same, generated |

`FlavourCopy.kt` returns an `AppCopy`. Besides the words, it states how the calendar behaves:
star or market-day line in the day box, how the day is numbered, birthday by star or tithi,
right-to-left layout, and whether there is a horoscope tab. The code has no per-language branches
for these, so a new edition needs no Kotlin changes.

## From source to app

```
docs/research-2027/            research
        |  (written by hand, per edition)
content/editions/<app>/        edition.json, festivals.json
content/editions/_strings/     interface translations
        |  python -m calendar_pipeline.editions      -> content/datasets/<app>/
        |  python tools/make_editions.py             -> android/app/src/<app>/, editions.json
        |  python tools/make_store_listings.py       -> store/<app>/
        |  tools/gradle.ps1 :app:bundleRelease       -> APKs and Play bundles
```

Malayalam and Gujarati have their own builder, `python -m calendar_pipeline build --all`, which
computes their festival rules for 2026 to 2028 from `content/reference/`. The apps show 2027.

## Inside the app

- `data/`: imports the bundled JSON into Room once; settings, saved days and events live in
  DataStore, so a data update cannot erase them.
- `ui/`: Compose screens, components, theme and text.
- `reminders/`: one alarm for the next reminder, re-armed after restart, update or a clock change.
- `news/`: reads the app's announcement file from [the admin page](../../server/README.md) while
  the app is open and in a periodic `JobScheduler` job. No push service or library.
- `widget/`: Today and Month widgets as plain `RemoteViews`.

## Adding an edition

1. Create `content/editions/<id>/` (format: [content/editions/README.md](../../content/editions/README.md)).
2. Add a translation in `_strings/` if the interface language is new, and its font family in
   `tools/make_editions.py`.
3. Run the three commands above, run `tools/make_push_panel.py`, and build the flavour.
4. Open it on a phone and check the month page: long names must fit the day boxes.
