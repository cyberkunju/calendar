# Contributing

This repository is a shared Android platform, not 32 independent codebases.
Please preserve that rule.

## Branches

- `main` — the shared foundation, both reference flavours (`malayalam`,
  `gujarati`), the data pipeline and all documentation. All feature work lands here.
- `app/<region>` — long-lived release branches for one product. They carry a
  `.release/app.env` manifest and release-only workflow; the code itself remains
  shared history with `main`. Merge `main` forward before cutting a release.
- Tags — `malayalam-vX.Y.Z`, `gujarati-vX.Y.Z` identify shipped release commits.
- Do **not** create one unrelated code branch per calendar. A branch that forks the
  whole Android app per region is how 32 products become unmaintainable. Use a
  product flavour + a regional dataset + a release branch.

See [docs/branching.md](docs/branching.md).

## What belongs in a pull request

- One concern; keep data generation changes separate from UI changes where possible.
- `./gradlew :app:testMalayalamDebugUnitTest :app:testGujaratiDebugUnitTest`
  must pass.
- `python -m pytest tests/pipeline -q` must pass for data changes.
- `python tools/validate_seed.py --full content/malayalam/calendar-2027.json
  content/gujarati/calendar-2027.json` must pass for data changes.
- Screenshots for visible UI changes (the screenshot test writes to
  `screenshots/`).

## Code rules

- Kotlin only in the Android module; Jetpack Compose + Material 3.
- No new permissions without a user-facing feature that justifies them. Calendar,
  panchang and festival features remain fully offline (`INTERNET` is used only by
  the Horoscope tab and its translation cache).
- Resource strings/copy live in the typed regional copy catalogues until a
  proper translation pipeline exists.
- Do not ship a fake control. If a feature is not implemented, omit it.
- Keep the release APK small: no bundled video, no duplicate fonts, no unused
  drawables. Use R8 and resource shrinking in release builds.

## Accuracy rules for data changes

1. A date is never invented to fill a grid. Mark it `calculated` or
   `review-needed` instead.
2. Every festival row must reference a source record.
3. Resolve conflicts by evidence, never by silently picking one publisher.
4. 2027 is future data. Official IMD coverage ends 2027-04-20; anything later is
   `calculated-and-cross-checked` unless two independent references agree.
5. Native-language names and cultural conventions require a native reviewer before
   a public release.
6. Never “fix” a computed value by hardcoding the output without updating the rule
   and adding a regression test.

## Adding a new regional app

1. Add an explicit regional calendar profile and source registry entry under
   `content/reference/`.
2. Generate and validate the regional dataset with the Python pipeline.
3. Add a Gradle product flavour with its application ID, native name, accent and
   seed asset; do not fork shared UI.
4. Add a native-speaker review record and a data provenance note.
5. Add a dedicated release branch and tag when — and only when — the app has
   distinct regional value. Review Play's minimum-functionality policy first.
