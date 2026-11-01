# Branding / logo review

The repository contains `branding/regional-logo-concepts/` with 17 large
(≈1254 × 1254, ~2 MB each) PNG artworks for the core regional apps, including
`Malayalam.png` and `Gujarati.png`.

## Decision for milestone 1

They are **not shipped as launcher icons or in-app artwork**. Reasons:

1. At launcher size (48–108 dp) the dense calendar illustration, ornamental
   borders and embedded text become illegible; the text cannot be localised or
   scaled.
2. The artwork contains multiple culturally specific motifs and religious objects
   (oil lamp, temple, diya). The design contract deliberately avoids making a
   single religious visual the brand for every user.
3. Each PNG is ~2 MB; adding them would multiply the APK size for no core utility.
4. The current vector adaptive icon is legible at every density, monochrome-ready
   on Android 13+, and consistent with the calm paper/ink UI.

The supplied images are well suited to **store listing feature graphics** after a
crop and a fresh text-free export, or to an optional “About this calendar” card in
a later release once a native reviewer has checked the script. They remain in
`branding/regional-logo-concepts/` as source material and are excluded from the app
APKs.

## Recommended next step

Produce a simple icon family per region: one strong regional glyph or numeral,
paper background, accent-colour calendar frame, no more than two colours plus
paper. Keep the store feature graphic separate from the launcher icon.

