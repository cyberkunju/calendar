# Android UI API (v1)

The UI must not touch Room, DataStore, or assets directly. It collects state from
`com.bharatcalendar.ui.CalendarViewModel` and calls its actions.

## Root entry point

```kotlin
@Composable
fun IndiaCalendarApp(
    viewModel: CalendarViewModel,
    regionConfig: RegionConfig
)
```

`MainActivity` owns the view model and calls this composable. `RegionConfig` comes
from `AppContainer.regionConfig` (accent colour is an ARGB `Long`).

## State exposed by CalendarViewModel

```kotlin
val settings: StateFlow<AppSettings>              // language, theme, text size, favorites
val today: StateFlow<LocalDate>
val month: StateFlow<YearMonth>
val monthState: StateFlow<MonthUiState>            // days + festivals grouped by epochDay
val todayState: StateFlow<TodayUiState>            // today's DayEntity + festivals
val festivalsState: StateFlow<FestivalsUiState>    // all festivals + query/filter results
val festivalQuery: StateFlow<String>
val festivalFilter: StateFlow<FestivalFilter>
val dayDetail: StateFlow<DayDetailUiState?>        // open bottom sheet when non-null
val datasetInfo: StateFlow<DatasetInfo?>           // for Settings/About
val globalError: StateFlow<String?>
```

## Actions

```kotlin
previousMonth(); nextMonth(); showMonth(YearMonth); goToToday(); refreshToday()
openDay(LocalDate); closeDay(); toggleFavorite()
setFestivalQuery(String); setFestivalFilter(FestivalFilter)
setLanguageMode(AppLanguageMode); setThemeMode(ThemeMode); setTextSize(TextSizeOption)
clearError()
```

## Required UX

- Bottom destinations exactly: Calendar · Today · Festivals. Settings is an icon in
  the top app bar.
- Calendar opens on the current month and immediately shows today's civil and
  traditional date. Month grid starts Sunday. Each cell: Gregorian day, traditional
  day/month label, festival dot. Today has a clear ring. Selected day is obvious.
- Tapping a day opens a detail sheet with traditional date, weekday, tithi/nakshatra
  when present, festivals, favourite toggle, and Share.
- Today screen: very large Gregorian day, full date, traditional date, festivals,
  panchang fields (when present), sunrise/sunset labelled with reference location,
  and a "View month" action.
- Festivals screen: search field, filter chips All/Holidays/Cultural, grouped by
  month, each row shows native name + English secondary, date, public-holiday marker.
- Settings: language (native/English/bilingual), theme (system/light/dark), text
  (normal/large/extra-large), dataset ID and verification status, reference location,
  about, no fake controls.
- Handle `loading` with a calm skeleton, never a blocking spinner. Handle `error`
  with a readable retry/explanation, never a crash.
- Native-language UI by default. `BILINGUAL` means native primary + English secondary
  for labels and dates, not 50/50 visual noise.
- Use `DayEntity` fields directly for traditional strings; do not re-transliterate.
- 48dp minimum touch targets, content descriptions on icon-only buttons, no
  colour-only meaning, text contrast >= 4.5:1.
- Motion <= 200ms. No infinite pulses.

## File ownership

UI teammate owns `android/app/src/main/java/com/bharatcalendar/ui/**` (including
`IndiaCalendarApp.kt`, theme, screens, components, strings helper) but **not**
`CalendarViewModel.kt` and not `MainActivity.kt`. Message the Lead if the view-model
API needs a change.
