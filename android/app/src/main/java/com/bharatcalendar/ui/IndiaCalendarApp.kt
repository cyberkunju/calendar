package com.bharatcalendar.ui

import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.bharatcalendar.model.AppLanguageMode
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.bharatcalendar.ui.components.MoonBirthdayDialog
import com.bharatcalendar.ui.components.EventEditor
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.model.EventOrder
import java.time.LocalDate
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bharatcalendar.model.RegionConfig
import com.bharatcalendar.ui.components.CalendarBottomBar
import com.bharatcalendar.ui.components.CalendarTopBar
import com.bharatcalendar.ui.components.GlobalErrorBanner
import com.bharatcalendar.ui.components.MonthMasthead
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.copy.appCopyFor
import com.bharatcalendar.ui.navigation.CalendarRoutes
import com.bharatcalendar.ui.screens.CalendarScreen
import com.bharatcalendar.ui.screens.DayDetailSheet
import com.bharatcalendar.ui.screens.FestivalsScreen
import com.bharatcalendar.ui.screens.HoroscopeScreen
import com.bharatcalendar.ui.screens.SettingsScreen
import com.bharatcalendar.ui.screens.TodayScreen
import com.bharatcalendar.ui.theme.CalendarPalette
import com.bharatcalendar.ui.theme.CalendarTheme
import java.time.YearMonth

/**
 * Root of the India Calendar 2027 UI.
 *
 * Owns the theme, the localized copy, the four-tab navigation (Calendar · Today ·
 * Festivals · Horoscope) plus the Settings route reached from the top bar, and the
 * single day detail sheet that can be opened from either the grid or the festival list.
 *
 * [HoroscopeViewModel] is created only inside the Horoscope destination so opening
 * the offline calendar never fires network requests.
 *
 * MainActivity owns the view model and calls this composable; the UI never touches
 * Room, DataStore or assets directly.
 */
@Composable
fun IndiaCalendarApp(
    viewModel: CalendarViewModel,
    regionConfig: RegionConfig
) {
    val settingsLoaded by viewModel.settingsLoaded.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    if (!settingsLoaded) {
        val bg = if (isSystemInDarkTheme()) CalendarPalette.Night else CalendarPalette.Paper
        Box(modifier = Modifier.fillMaxSize().background(bg))
        return
    }

    val monthState by viewModel.monthState.collectAsStateWithLifecycle()
    val today by viewModel.today.collectAsStateWithLifecycle()
    val todayState by viewModel.todayState.collectAsStateWithLifecycle()
    val festivalsState by viewModel.festivalsState.collectAsStateWithLifecycle()
    val dayDetail by viewModel.dayDetail.collectAsStateWithLifecycle()
    val datasetInfo by viewModel.datasetInfo.collectAsStateWithLifecycle()
    val datasetInfoError by viewModel.datasetInfoError.collectAsStateWithLifecycle()
    val sources by viewModel.sources.collectAsStateWithLifecycle()
    val globalError by viewModel.globalError.collectAsStateWithLifecycle()

    val copy = remember(regionConfig.id, regionConfig.uiLocale) {
        appCopyFor(regionConfig.id, regionConfig.uiLocale)
    }
    val strings = remember(copy, settings.languageMode) {
        AppStrings(copy = copy, mode = settings.languageMode)
    }

    CalendarTheme(
        regionConfig = regionConfig,
        themeMode = settings.themeMode,
        textSize = settings.textSize
    ) {
        // Urdu and Sindhi read right to left, whatever the phone language is.
        val direction = if (copy.rightToLeft && settings.languageMode != AppLanguageMode.ENGLISH) {
            LayoutDirection.Rtl
        } else {
            LocalLayoutDirection.current
        }
        CompositionLocalProvider(LocalAppStrings provides strings, LocalLayoutDirection provides direction) {
            val navController = rememberNavController()
            // "epochDay|eventId" of the event being written; kept across rotation.
            var editing by rememberSaveable { mutableStateOf<String?>(null) }
            var addingBirthday by rememberSaveable { mutableStateOf(false) }
            fun eventsOn(date: LocalDate) =
                settings.events.filter { it.epochDay == date.toEpochDay() }.sortedWith(EventOrder)
            val addEvent: (LocalDate) -> Unit = { editing = "${it.toEpochDay()}|" }
            val editEvent: (UserEvent) -> Unit = { editing = "${it.epochDay}|${it.id}" }
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: CalendarRoutes.CALENDAR
            val isSettingsRoute = currentRoute == CalendarRoutes.SETTINGS

            val navigateToPrimary: (String) -> Unit = { route ->
                if (route != currentRoute) {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    if (currentRoute == CalendarRoutes.CALENDAR) {
                        MonthMasthead(
                            month = monthState.month,
                            days = monthState.days,
                            today = today,
                            onPrevious = viewModel::previousMonth,
                            onNext = viewModel::nextMonth,
                            onShowMonth = viewModel::showMonth,
                            onGoToToday = viewModel::goToToday,
                            onOpenSettings = {
                                navController.navigate(CalendarRoutes.SETTINGS) { launchSingleTop = true }
                            }
                        )
                    } else CalendarTopBar(
                        currentRoute = currentRoute,
                        onOpenSettings = {
                            if (!isSettingsRoute) {
                                navController.navigate(CalendarRoutes.SETTINGS) { launchSingleTop = true }
                            }
                        },
                        onBack = {
                            // Idempotent: a rapid double tap must pop only Settings.
                            if (isSettingsRoute) {
                                navController.popBackStack(CalendarRoutes.SETTINGS, inclusive = true)
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isSettingsRoute) {
                        CalendarBottomBar(
                            currentRoute = currentRoute,
                            onSelect = navigateToPrimary
                        )
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    GlobalErrorBanner(
                        // The only global failure is a settings/favourite write.
                        message = globalError?.let { strings.text(strings.copy.saveError) },
                        onDismiss = viewModel::clearError
                    )
                    NavHost(
                        navController = navController,
                        startDestination = CalendarRoutes.CALENDAR,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(CalendarRoutes.CALENDAR) {
                            CalendarScreen(
                                month = monthState.month,
                                monthState = monthState,
                                today = today,
                                selectedDate = dayDetail?.date,
                                datasetInfo = datasetInfo,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onShowMonth = viewModel::showMonth,
                                onGoToToday = viewModel::goToToday,
                                onOpenDay = viewModel::openDay,
                                onRetry = viewModel::retry,
                                favoriteDays = settings.favoriteDays,
                                events = settings.events
                            )
                        }
                        composable(CalendarRoutes.TODAY) {
                            TodayScreen(
                                todayState = todayState,
                                datasetInfo = datasetInfo,
                                onOpenDay = viewModel::openDay,
                                onViewMonth = {
                                    viewModel.showMonth(
                                        CalendarCoverage.clampMonth(YearMonth.from(todayState.date))
                                    )
                                    navigateToPrimary(CalendarRoutes.CALENDAR)
                                },
                                onRetry = viewModel::retry,
                                events = eventsOn(todayState.date),
                                onAddEvent = if (CalendarCoverage.contains(todayState.date)) {
                                    { addEvent(todayState.date) }
                                } else {
                                    null
                                },
                                onEditEvent = editEvent
                            )
                        }
                        composable(CalendarRoutes.FESTIVALS) {
                            FestivalsScreen(
                                state = festivalsState,
                                onQueryChange = viewModel::setFestivalQuery,
                                onFilterChange = viewModel::setFestivalFilter,
                                onOpenFestival = { festival ->
                                    viewModel.openDay(LocalDate.ofEpochDay(festival.epochDay))
                                },
                                onOpenMonth = { targetMonth ->
                                    viewModel.showMonth(targetMonth)
                                    navigateToPrimary(CalendarRoutes.CALENDAR)
                                },
                                onRetry = viewModel::retry,
                                today = today,
                                events = settings.events,
                                onOpenEvent = { viewModel.openDay(LocalDate.ofEpochDay(it.epochDay)) },
                                onAddBirthday = { addingBirthday = true }
                            )
                        }
                        composable(CalendarRoutes.HOROSCOPE) {
                            // Scoped to this destination so cold launch never calls the network.
                            val horoscopeViewModel: HoroscopeViewModel = viewModel(
                                factory = HoroscopeViewModel.Factory
                            )
                            val horoscopeState by horoscopeViewModel.uiState.collectAsStateWithLifecycle()
                            HoroscopeScreen(
                                state = horoscopeState,
                                regionId = regionConfig.id,
                                onSelectSign = horoscopeViewModel::selectSign,
                                onSelectPeriod = horoscopeViewModel::selectPeriod,
                                onRetry = horoscopeViewModel::retry
                            )
                        }
                        composable(CalendarRoutes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                datasetInfo = datasetInfo,
                                datasetInfoError = datasetInfoError,
                                sources = sources,
                                onLanguageModeChange = viewModel::setLanguageMode,
                                onThemeModeChange = viewModel::setThemeMode,
                                onTextSizeChange = viewModel::setTextSize,
                                onRetry = viewModel::retry,
                                onFestivalRemindersChange = viewModel::setFestivalReminders
                            )
                        }
                    }
                }
            }

            dayDetail?.let { detail ->
                DayDetailSheet(
                    state = detail,
                    datasetInfo = datasetInfo,
                    onDismiss = viewModel::closeDay,
                    onToggleFavourite = viewModel::toggleFavorite,
                    onViewMonth = { targetMonth ->
                        viewModel.showMonth(targetMonth)
                        viewModel.closeDay()
                        navigateToPrimary(CalendarRoutes.CALENDAR)
                    },
                    onRetry = viewModel::retry,
                    events = eventsOn(detail.date),
                    onAddEvent = { addEvent(detail.date) },
                    onEditEvent = editEvent
                )
            }

            editing?.let { key ->
                val date = LocalDate.ofEpochDay(key.substringBefore('|').toLong())
                val id = key.substringAfter('|')
                EventEditor(
                    date = date,
                    existing = settings.events.firstOrNull { it.id == id },
                    onSave = {
                        viewModel.saveEvent(it)
                        editing = null
                    },
                    onDelete = {
                        viewModel.deleteEvent(it)
                        editing = null
                    },
                    onAddBirthday = {
                        editing = null
                        addingBirthday = true
                    },
                    onDismiss = { editing = null }
                )
            }

            if (addingBirthday) {
                MoonBirthdayDialog(
                    loadDays = viewModel::moonCalendar,
                    onSave = { events ->
                        events.forEach(viewModel::saveEvent)
                        addingBirthday = false
                    },
                    onDismiss = { addingBirthday = false }
                )
            }
        }
    }
}
