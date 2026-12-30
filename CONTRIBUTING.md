# Contributing

One shared Android app builds 32 editions. Keep it that way: change data and resources per edition,
and code once for all. See [docs/architecture/overview.md](docs/architecture/overview.md).

## Changes
- Work on `development`; `main` takes merges from it when checks pass. See
  [branches and releases](docs/development/branching.md).
- One concern per change; keep data changes apart from UI changes where you can.
- Edit sources, not generated files: `content/editions/`, not `content/datasets/`, `FlavourCopy.kt`,
  `editions.json` or `store/`.

## Before merging
- `.\tools\gradle.ps1 :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest`
- For data changes: `python -m pytest tests/pipeline -q`, and rebuild; the diff must show only what
  you meant to change.
- For visible changes: screenshots (the tests write to `docs/screenshots/`) and a look at one
  right-to-left app (Urdu) and one long-script app (Tamil).

## Code
- Kotlin, Jetpack Compose, Material 3.
- No new permission without a feature the user can see that needs it.
- Announcements send nothing about the user. Keep it that way.
- No control that does nothing.
- Keep the release APK small.
- No `if (region == ...)` in shared code; add a field to `AppCopy`.

## Data
1. Never invent a date to fill a grid. Mark it `review-needed` or leave it out.
2. Keep a source for every date.
3. Where sources disagree, keep the other date in `altDate`.
4. Native-language text needs a native reviewer before a public release.
5. Do not hard-code a computed value to make a test pass.
