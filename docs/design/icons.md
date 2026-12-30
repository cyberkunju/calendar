# Icons and logos

## In-app icons

One family, so every screen matches: [Tabler Icons](https://tabler.io/icons)
3.64.0 (MIT; the licence ships in the app, `android/app/src/main/assets/licenses/`).

- 24-unit grid, round caps and joins, no fills or gradients.
- Line width 1.9; zodiac signs 1.7 because they are shown larger; chevrons 2.2.
- Colour comes from the screen (`Icon(tint = ...)`), never from the drawable.
- The only filled icon is the saved-day star.
- `ic_nav_festivals.xml` is an oil lamp drawn for this app on the same grid.

| Where | Drawables |
|---|---|
| Bottom bar | `ic_nav_calendar`, `ic_nav_today`, `ic_nav_festivals`, `ic_nav_horoscope` |
| Headers | `ic_back`, `ic_settings`, `ic_chevron_left`, `ic_chevron_right`, `ic_chevron_down` |
| Actions and states | `ic_share`, `ic_star`, `ic_star_filled`, `ic_search`, `ic_close`, `ic_alert` |
| Horoscope | `ic_zodiac_<sign>` for the twelve signs |

The open tab has a red icon and a bold red label.

## Launcher logos

Apps with supplied artwork use it. Assamese, Bodo, Garo, Gaudiya, Jaintia, Khasi, Kodava,
Kutchi, Lepcha, Parsi and Tripuri had none and use a drawn calendar page with their name. The adaptive-icon canvas is 432 px and only
the middle 288 px is visible, so the artwork is drawn at 264 px on the app's red. Launchers with square or rounded-square icons show all of it; circular
launchers trim the artwork's corners.

The Android 13 themed icon is the calendar glyph in one colour.
