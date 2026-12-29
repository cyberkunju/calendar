# Branding and launcher artwork

## Source artwork

The repository includes the supplied regional logo concepts in
[`branding/regional-logo-concepts/`](../branding/regional-logo-concepts/). The Malayalam and Gujarati
artworks are now used for the two reference apps:

- **Malayalam Calendar 2027** — `Malayalam.png`
- **Gujarati Calendar 2027** — `Gujarati.png`

## What was generated

The original 1254 × 1254 RGB artwork is not copied raw into the app. From each
source we produced:

| Asset | Use |
|---|---|
| `branding/generated-icons/<region>-ic_launcher_artwork.png` | source crop for the adaptive icon; the shipped foreground draws the artwork at 264 px inside the visible area (see [icons.md](icons.md)) |
| `branding/generated-icons/<region>-brand-logo.png` | in-app colophon/About mark |
| `branding/generated-icons/<region>-play-store-icon-512.png` | Play Store listing candidate |
| `android/app/src/<region>/res/drawable/ic_launcher_artwork.png` | shipped adaptive foreground |
| `android/app/src/<region>/res/drawable-nodpi/brand_logo.png` | shipped About mark |

The background layer uses the regional vermilion (`#B3261E` Malayalam,
`#A63A1B` Gujarati); Android masks the foreground into the launcher shape.
Android 13 monochrome icons use the clean calendar-page vector rather than the
full illustration, because a detailed multicolour mark becomes illegible when
forced to a single tint.

## Why this treatment

- Full-bleed 2 MB artwork would blow the APK budget and be clipped unpredictably.
- The rounded crop keeps the recognisable wordmark and calendar cover while
  removing the black/white canvas corners.
- The icon is intentionally a miniature calendar cover — a real regional
  identity, not a generic Material glyph.
- No Mathrubhumi name, oval wordmark, or trade dress is used. The artwork is the
  team's supplied concept, not a scan from the reference calendar.

## Store assets

Use `*-play-store-icon-512.png` as the 512 × 512 Play listing base. Produce
separate 1024 × 500 feature graphics from the same source artwork; do not upload
the 2 MB source PNG directly.
