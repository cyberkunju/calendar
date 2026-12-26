# Illustrated icon set (v2.1.0)

The app no longer uses generic Material glyphs for its main chrome. Every primary
icon is a hand-drawn, multi-colour vector illustration in the red / gold / cream
palette of the printed calendar — shaded with gradients, highlights and a soft
shadow so it reads as a small "real" object rather than a flat symbol.

All icons are Android vector drawables (`res/drawable/*.xml`, 32×32 viewport
unless noted) and ship in both flavours.

## Bottom navigation (27 dp, full colour, no tint)

| Tab | File | Illustration |
|---|---|---|
| Calendar | `ic_nav_calendar_art.xml` | Tear-off calendar page: red gradient header, gold binding rings, cream page with a red "1", gold sparkle, soft drop shadow |
| Today | `ic_nav_today_art.xml` | Golden sun: eight rounded rays, radial-gradient disc with a red rim and a white highlight |
| Festivals | `ic_nav_festivals_art.xml` | Brass diya: teardrop flame (yellow → orange → red) with an inner flame, wick, gradient bowl, rim ellipse and highlight |
| Horoscope | `ic_nav_horoscope_art.xml` | Zodiac wheel: gold outer and inner rings, twelve spokes, red eight-point star centre with gold outline, sparkle |

Selection is carried by the red top marker, the bold red label and full opacity
(unselected icons sit at 82 % opacity) — the art itself is never tinted.

## Masthead

| Element | File | Illustration |
|---|---|---|
| Brand mark | `ic_topbar_logo.xml` | Cream calendar page with a deep-maroon header band, gold rings and rule, red "1", gold sparkle — the app's small emblem on the vermilion masthead |
| Settings | `ic_topbar_settings.xml` | Ornate eight-tooth gear: gold gradient with a cream hub and red centre |

## Horoscope emblem

`ic_horoscope_emblem.xml` (64×64 viewport, shown at 54 dp) — a golden zodiac wheel
with twelve spokes, rim dots, a red eight-point star with a cream gem at its heart,
and two sparkles. It sits beside the rashi name at the top of every reading.

## Rashi glyphs (horoscope)

Each of the twelve rashis carries its classical zodiac glyph — ♈ Aries, ♉ Taurus,
♊ Gemini, ♋ Cancer, ♌ Leo, ♍ Virgo, ♎ Libra, ♏ Scorpio, ♐ Sagittarius, ♑ Capricorn,
♒ Aquarius, ♓ Pisces — rendered in text presentation (U+FE0E) so it takes the app
palette instead of the colour-emoji style:

- **Rashi chips** show the glyph before the name (red on paper, cream on the
  selected red chip).
- **Reading heading** shows the glyph large in red before the rashi name, next to
  the golden zodiac emblem.

The glyph strings live on `RashiSign.glyph` in `data/horoscope/HoroscopeModels.kt`.

## Day sheet & lists

| Element | File | Illustration |
|---|---|---|
| Favourite (on) | `ic_star_filled_art.xml` | Gold gradient five-point star with cream outline and highlight |
| Favourite (off) | `ic_star_outline_art.xml` | Cream outline star |
| Share | `ic_share_art.xml` | Three cream nodes linked by two strokes |
| Search | `ic_search_art.xml` | Magnifier with a lens glint (tintable) |
| Info | `ic_info_art.xml` | Double-ring info mark with a serif "i" (tintable) |
| Month arrows | `ic_chevron_left_art.xml`, `ic_chevron_right_art.xml` | Tapered hand-drawn chevrons (tintable) |

## Launcher icon

Unchanged: the user-supplied regional artwork (Malayalam backwaters / Gujarati
heritage collage) is still the adaptive launcher icon and the About mark.

## Verification

- Rendered on the Android 16 emulator in light and dark themes (Malayalam) and in
  the Gujarati flavour; all icons read on both paper and night backgrounds.
- Robolectric screenshot suite regenerated (7 per flavour, 14 PNGs) with the new
  icons.
