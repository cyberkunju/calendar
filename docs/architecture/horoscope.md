# Horoscope (ഭാവിഫലം / ભવિષ્યફળ)

The Malayalam and Gujarati apps have a Horoscope tab (added in v2.1.0). The other 30 apps have
no horoscope and no internet permission. It is the **only** feature that uses
the network; the calendar, panchang, festivals and settings remain fully offline.

## Source

Public API: `https://kexhost.com/api/astro/` (JSON, no auth, CORS open, refreshed
nightly 12–3 am IST).

| Period | Endpoint | Sections |
|---|---|---|
| Daily | `?period=daily&sign=<sign>` | positive, negative, career, love, health · tarot (card, body, career, love, health) · today at a glance (lucky colour, lucky number) |
| Monthly | `?period=monthly&sign=<sign>` | general, career, finance, love, family, health, advice |
| Yearly | `?period=yearly&sign=<sign>` | career, finance, business, property, education, love, marriage, family, health, remedies |

Signs: `aries taurus gemini cancer leo virgo libra scorpio sagittarius capricorn aquarius pisces`.

## Language — adaptive translation

The API returns **English only**. The app language decides what is shown:

- **English mode** → the API text is shown as-is.
- **Malayalam app** → the reading is machine-translated to Malayalam (`ml`).
- **Gujarati app** → machine-translated to Gujarati (`gu`).
- **Bilingual** → native primary (translated), English secondary where the layout
  supports it (the horoscope body is shown in the native language).

Translation uses the public Google Translate endpoint
(`translate.googleapis.com/translate_a/single`, `client=gtx`), with MyMemory as a
fallback for short strings. Each text is translated once and cached on disk
(`filesDir/horoscope-translations.json`, keyed by language + SHA-256 of the source),
so re-opening a reading or switching back is instant. If translation fails the
English text is shown with a note ("Translation unavailable — showing English").

Switching the app language in Settings re-renders the horoscope in the new language
automatically.

## Caching & offline

- Raw responses are cached in `filesDir/horoscope-cache.json` (max 36 entries).
- Daily cache is valid for 3 hours **and** only on the same IST date; monthly/yearly
  for 6 hours.
- If the network fails but a cached reading exists, it is shown with an
  "Offline copy" note.
- If there is no cache and the network fails, an error card with **Retry** is shown.
- The selected rashi and period are kept in `SavedStateHandle` (survive process
  death); the selected rashi is restored when returning to the tab.

## UI

- Bottom navigation gains a fourth tab **ഫലം / ફળ / Horoscope** with a custom
  sparkle icon.
- Rashi picker: horizontally scrollable chips of the 12 rashis in the app language
  (മേടം … മീനം / મેષ … મીન / Aries … Pisces).
- Period tabs: ദിവസം · മാസം · വർഷം (Daily · Monthly · Yearly), 48 dp, selectable.
- Reading: the selected rashi's own zodiac glyph (46 sp, vermilion) in the 54 dp
  slot beside the rashi name and date label, rashi line, red section bands with
  body text,
  tarot card block (daily), lucky colour / lucky number chips (daily), and a source
  note (`kexhost.com · machine translated`, plus `Offline copy` when applicable).
- Loading skeleton, translating indicator, error card with retry.

## Privacy note

Those two manifests declare `android.permission.INTERNET` — required for the horoscope
fetch and its translation. No account, no analytics, no location; the calendar data
is still bundled and works in airplane mode. Horoscope requests go to
`kexhost.com`; translation requests go to `translate.googleapis.com` (or
`api.mymemory.translated.net` as fallback) only when the app language is not
English.

## Verification

- Emulator (Android 16): daily / monthly / yearly fetched and translated to
  Malayalam; rashi switch (Leo); English mode shows the API text; airplane-mode
  error card for an uncached sign; cached reading shown offline for a cached sign.
- Robolectric: `horoscopeScreen` rendered for both flavours (sample translated
  content) — 7 screenshots per flavour.
