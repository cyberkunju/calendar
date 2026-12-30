# Device testing report — Android 16 emulator

## All editions (2026-12-30)

Release builds of all 32 apps, signed with the local demo key, on the `IndiaCalendar_API36` AVD.

| Check | Result |
|---|---|
| Install, launch, crash log, for each of the 32 | OK |
| Month and Today screens, for each of the 32 | Looked at; Urdu and Sindhi time order fixed |
| Widgets, events, reminders | Tried in Malayalam; Gujarati widgets drawn by tests |
| Widgets, events, reminders in the 30 new editions | **Not tried** (shared code) |
| Physical phone, landscape, Android 8 to 12 | **Not tried** |

## v2.1.3 (2026-12-29)

Release builds of both flavours, signed with the local demo key, on the
`IndiaCalendar_API36` AVD (1080×2400 @ 420 dpi).

| Flow | Result |
|---|---|
| Upgrade from the published v2.1.2 | OK; calendar reseeds, favourite kept |
| Calendar, Today, Festivals, Horoscope tabs | OK in Malayalam, Gujarati and English |
| Day page, month info sheet, month picker, settings, sources list | OK |
| Review-needed day (Vishu, 15 April 2027) | OK; the note names 14 April |
| Font scale 130 % and 200 %, Extra large, landscape, short screen | OK; the month page scrolls |
| Dark mode | OK |
| Festival search, empty result, scroll restore | OK |
| Rapid rashi taps | OK |
| Offline with a cached horoscope | OK |
| Crash log | Empty |

## v1.1.3 (2026-12-25)

First real-device run of the India Calendar 2027 apps. Earlier milestones could
not boot the emulator under the sandbox; this session it booted with WHPX.

## Environment

| Item | Value |
|---|---|
| Host | Windows, WHPX hardware acceleration |
| Emulator | `D:\Calendar\.android-sdk\emulator\emulator.exe` |
| AVD | `IndiaCalendar_API36` (x86_64, Android 16 / API 36, 1080×2400 @ 420 dpi) |
| Flags | `-no-window -no-audio -no-boot-anim -gpu swiftshader_indirect -no-snapshot -no-metrics` |
| ADB | `D:\Calendar\.android-sdk\platform-tools\adb.exe` |
| Device date | 2026-12-25 (so "today" = Christmas, 1202 Dhanu 10) |

Launch recipe (from `D:\Calendar`):

```powershell
$env:ANDROID_HOME='D:\Calendar\.android-sdk'
$env:ANDROID_USER_HOME='D:\Calendar\.android-home'
$env:ANDROID_AVD_HOME='D:\Calendar\.android-avd'
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd IndiaCalendar_API36 -no-window -no-audio `
  -no-boot-anim -gpu swiftshader_indirect -no-snapshot -no-metrics
# wait for: adb shell getprop sys.boot_completed -> 1
adb install -r releases\v1.1.3\MalayalamCalendar-2027-v1.1.3-release.apk
adb install -r releases\v1.1.3\GujaratiCalendar-2027-v1.1.3-release.apk
```

If the emulator refuses to start, delete the stale
`.android-avd\IndiaCalendar_API36.avd\hardware-qemu.ini.lock` directory first.

## What was exercised (v1.1.3)

| Flow | Result |
|---|---|
| Cold launch, Malayalam + Gujarati | OK, no crash; correct today (25 Dec 2026, 1202 Dhanu 10 / 2083 Magshar vad 2) |
| Month grid render, both flavours | OK; bold numerals, nakshatra lines, festival wraps |
| Day page (tap 25 Dec) | OK; panchang, sunrise/sunset, Rahukalam/Gulikakalam/Yamagandam, provenance |
| Day page scroll to footer | OK; "View month" action reachable |
| Favourite star toggle | OK; star fills and state persists |
| Share | OK; Android Sharesheet opens with Malayalam day text |
| Month navigation (Dec 2026 → Jan 2027) | OK; "Go to today" appears on non-current month |
| Festivals tab + search ("Onam") | OK; 2 results (First Onam 11 Sep, Thiruvonam 12 Sep) |
| Settings: language → English | OK; all screens re-render in English |
| Settings: theme → Dark | OK after v1.1.3 fix (deep-maroon masthead) |
| Settings: text size → Extra large | OK; tertiary lines hidden, layout reflows |
| Launcher icon | OK; supplied artwork visible in app drawer for both apps |
| Logcat `AndroidRuntime:E` | Empty after every flow |

## Bugs found on device and fixed in v1.1.3

1. **Gujarati month-start banner duplicated.** A tithi that spans two sunrises
   gives two consecutive days with `traditionalDay == 1` (9 and 10 Dec 2026 both
   "Magshar sud 1"), so the banner printed the month start twice.
   *Fix:* only emit a month start when the traditional month index changes
   (`MonthGrid.kt`).
2. **Dark-mode masthead contrast.** In dark mode the masthead, section bands and
   selected cell used the light-salmon `primary`, while status-bar icons stayed
   white — poor contrast and a loss of the vermilion identity.
   *Fix:* new `masthead` / `onMasthead` / `mastheadRule` accent pair: deep maroon
   `#3B1E1A` with warm ink `#F1E7D7` in dark mode, vermilion + white in light
   (`CalendarTheme.kt`, `CalendarTopBar.kt`, `DayDetailSheet.kt`,
   `PrintAlmanac.kt`, `TodayStrip.kt`, `DayCell.kt`).
3. **Grid text truncated with ellipses.** Nakshatra and festival names were cut
   ("അമാ…", "തിരു…", "ക്രിസ്…") because fitting was guessed from grapheme counts.
   *Fix:* measure text against the real cell width with `TextMeasurer`; red
   observances use the 11 sp floor and may wrap to two lines; nakshatras are shown
   at 11 sp only when they measure as fitting; nothing is silently ellipsized
   except the longest festival names, which appear in full in the month key-date
   strip and on the day page (`DayCell.kt`).
4. **Selected-cell nakshatra contrast.** A non-red tertiary line on the selected
   cell used `onSurfaceVariant` on vermilion. *Fix:* selected cells use
   `onMasthead` for all tertiary text.

## Screenshots

Device captures live in `docs/device-screenshots/` (v1.1.3, 1080×2400):

- [Malayalam calendar](../screenshots/device/malayalam-calendar-light.png)
- [Malayalam day page](../screenshots/device/malayalam-day-page.png)
- [Malayalam share sheet](../screenshots/device/malayalam-share-sheet.png)
- [Malayalam January 2027](../screenshots/device/malayalam-january-2027.png)
- [Gujarati calendar](../screenshots/device/gujarati-calendar-light.png)
- [Gujarati dark mode](../screenshots/device/gujarati-calendar-dark.png)
- [Settings dark + extra large](../screenshots/device/settings-dark-xl.png)
- [Launcher app drawer](../screenshots/device/launcher-app-drawer.png)

The pre-fix captures (v1.1.2) are kept in `releases/v1.1.2/device-screenshots/`.

## Still not verified

- Physical phone (OEM launcher masks, low-end cold start, real touch latency).
- Share targets other than the system sheet opening.
- Android 8–12 (minSdk 26) — only API 36 was run.
- Native-speaker review of copy and festival names.
