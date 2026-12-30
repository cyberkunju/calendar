# UI and view model

Screens never touch Room, DataStore or assets. They collect state from
`com.bharatcalendar.ui.CalendarViewModel` and call its actions. `MainActivity` owns the view model
and calls:

```kotlin
IndiaCalendarApp(viewModel: CalendarViewModel, regionConfig: RegionConfig)
```

## State
```kotlin
settings, settingsLoaded        // language, theme, text size, saved days, events, festival reminders
today, month                    // the device date and the month on screen
monthState, todayState          // days and festivals
festivalsState, festivalQuery, festivalFilter
detailDate, dayDetail           // the open day panel
datasetInfo, datasetInfoError, sources
globalError
```

## Actions
```kotlin
previousMonth(); nextMonth(); showMonth(month); goToToday(); refreshToday()
openDay(date); openFromOutside(date); closeDay(); toggleFavorite()
saveEvent(event); deleteEvent(id); setFestivalReminders(enabled)
setFestivalQuery(text); setFestivalFilter(filter)
setLanguageMode(mode); setThemeMode(mode); setTextSize(option)
retry(); clearError()
```

`openFromOutside` is used by widgets and reminder notifications.

## Text
No label is hard-coded in a screen. Each is a `Copy(native, english)` in the flavour's `AppCopy`,
rendered through `AppStrings`. Traditional dates and festival names come from the dataset as they
are; the UI does not transliterate them.

## Coverage
`CalendarCoverage.YEAR` is 2027. Navigation is clamped to it.
