# Device testing

## Emulator

AVD `IndiaCalendar_API36` (Android 16, 1080x2400). The apps are a 2027 edition, so set the date
when you test "today":

```powershell
adb root
adb shell settings put global auto_time 0
adb shell date 041510002027.00    # 15 April 2027
```

## Latest run (2026-12-30)

| Check | Result |
|---|---|
| Install, launch and crash log, each of the 32 release apps | OK |
| Month and Today screens, each of the 32 | Looked at; Urdu and Sindhi time order fixed |
| Widgets, events, reminders | Tried in Malayalam; Gujarati widgets drawn by tests |
| Notifications from the admin page | Tried in Tamil, debug and release builds |
| Widgets, events, reminders in the 30 generated editions | **Not tried** (shared code) |
| Physical phone, landscape, Android 8 to 12 | **Not tried** |

Older runs: [history](../history/device-testing-v2.md).
