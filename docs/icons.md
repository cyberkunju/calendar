# Icons and logos

## In-app icons

One family, so every screen matches: [Tabler Icons](https://tabler.io/icons)
3.64.0 (MIT, `licenses/MIT-TablerIcons.txt`, also shipped in the APK).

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

The open tab has a soft pill behind its icon and a bold red label.

## Launcher logos

Each app uses its supplied artwork. The adaptive-icon canvas is 432 px and only
the middle 288 px is visible, so the artwork is drawn at 264 px on the regional
red. Launchers with square or rounded-square icons show all of it; circular
launchers trim the artwork's corners.

The Android 13 themed icon is the calendar glyph in one colour.
