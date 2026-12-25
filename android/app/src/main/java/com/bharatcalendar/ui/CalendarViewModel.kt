package com.bharatcalendar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bharatcalendar.AppContainer
import com.bharatcalendar.BharatCalendarApplication
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.model.DayDetails
import com.bharatcalendar.model.MonthData
import com.bharatcalendar.model.TextSizeOption
import com.bharatcalendar.model.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

enum class FestivalFilter(val labelKey: String) {
    ALL("all"),
    HOLIDAYS("holidays"),
    CULTURAL("cultural")
}

/**
 * Coverage of the bundled edition. Mirrors the dataset contract
 * (2026-01-01..2028-12-31, 1,096 days) so navigation can be clamped before the
 * asynchronous dataset metadata has loaded. `CalendarDataRobolectricTest` asserts
 * that the seeded metadata matches these bounds.
 */
object CalendarCoverage {
    val start: LocalDate = LocalDate.of(2026, 1, 1)
    val end: LocalDate = LocalDate.of(2028, 12, 31)
    val minMonth: YearMonth = YearMonth.from(start)
    val maxMonth: YearMonth = YearMonth.from(end)

    fun clampMonth(month: YearMonth): YearMonth = month.coerceIn(minMonth, maxMonth)
    fun clampDate(date: LocalDate): LocalDate = date.coerceIn(start, end)
    fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)
}

data class MonthUiState(
    val month: YearMonth,
    val days: List<DayEntity> = emptyList(),
    val festivalsByDay: Map<Long, List<FestivalEntity>> = emptyMap(),
    val loading: Boolean = true,
    val error: String? = null
)

data class TodayUiState(
    val date: LocalDate,
    val day: DayEntity? = null,
    val festivals: List<FestivalEntity> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    /** True when the device date is outside the bundled 2026–2028 coverage. */
    val outOfRange: Boolean = false
)

data class FestivalsUiState(
    val allFestivals: List<FestivalEntity> = emptyList(),
    val visibleFestivals: List<FestivalEntity> = emptyList(),
    val query: String = "",
    val filter: FestivalFilter = FestivalFilter.ALL,
    val loading: Boolean = true,
    val error: String? = null
)

data class DayDetailUiState(
    val date: LocalDate,
    val day: DayEntity?,
    val festivals: List<FestivalEntity>,
    val isFavorite: Boolean,
    val error: String? = null
)

/** A failed request carries the key it was for, so stale data can never be shown. */
private data class MonthPayload(
    val month: YearMonth,
    val data: MonthData? = null,
    val error: String? = null
)

private data class TodayPayload(
    val date: LocalDate,
    val details: DayDetails? = null,
    val error: String? = null
)

private data class FestivalsPayload(
    val festivals: List<FestivalEntity>? = null,
    val error: String? = null
)

private data class DayPayload(
    val date: LocalDate,
    val details: DayDetails? = null,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val repository: com.bharatcalendar.data.CalendarRepository,
    private val settingsRepository: com.bharatcalendar.data.SettingsRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    private val _today = MutableStateFlow(LocalDate.now())
    val today: StateFlow<LocalDate> = _today.asStateFlow()

    private val _month = MutableStateFlow(
        savedStateHandle.get<String>(KEY_MONTH)
            ?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
            ?.let(CalendarCoverage::clampMonth)
            ?: CalendarCoverage.clampMonth(YearMonth.from(_today.value))
    )
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    private val _festivalQuery = MutableStateFlow(savedStateHandle.get<String>(KEY_QUERY) ?: "")
    val festivalQuery: StateFlow<String> = _festivalQuery.asStateFlow()

    private val _festivalFilter = MutableStateFlow(
        savedStateHandle.get<String>(KEY_FILTER)
            ?.let { runCatching { FestivalFilter.valueOf(it) }.getOrNull() }
            ?: FestivalFilter.ALL
    )
    val festivalFilter: StateFlow<FestivalFilter> = _festivalFilter.asStateFlow()

    private val _detailDate = MutableStateFlow(
        savedStateHandle.get<Long>(KEY_DETAIL)
            ?.takeIf { it >= 0 }
            ?.let { LocalDate.ofEpochDay(it) }
            ?.takeIf(CalendarCoverage::contains)
    )
    val detailDate: StateFlow<LocalDate?> = _detailDate.asStateFlow()

    /** True while the user is "following today" (initial state or after Go to today). */
    private var followingToday = true

    private val _globalError = MutableStateFlow<String?>(null)
    private val _reloadTick = MutableStateFlow(0)

    init {
        // Persist browsing state so process death / "Don't keep activities" restores it.
        viewModelScope.launch { _month.collect { savedStateHandle[KEY_MONTH] = it.toString() } }
        viewModelScope.launch { _festivalQuery.collect { savedStateHandle[KEY_QUERY] = it } }
        viewModelScope.launch { _festivalFilter.collect { savedStateHandle[KEY_FILTER] = it.name } }
        viewModelScope.launch {
            _detailDate.collect { savedStateHandle[KEY_DETAIL] = it?.toEpochDay() ?: -1L }
        }
    }

    // ------------------------------------------------------------------ month

    private val monthPayload: Flow<MonthPayload> =
        combine(_month, _reloadTick) { month, _ -> month }
            .flatMapLatest { month ->
                repository.observeMonth(month)
                    .map { MonthPayload(month, data = it) }
                    .catch { throwable ->
                        emit(MonthPayload(month, error = throwable.userMessage("Calendar data could not be loaded")))
                    }
            }

    val monthState: StateFlow<MonthUiState> = monthPayload
        .map { payload ->
            MonthUiState(
                month = payload.month,
                days = payload.data?.days.orEmpty(),
                festivalsByDay = payload.data?.festivals.orEmpty().groupBy { it.epochDay },
                loading = false,
                error = payload.error
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MonthUiState(_month.value)
        )

    // ------------------------------------------------------------------ today

    private val todayPayload: Flow<TodayPayload> =
        combine(_today, _reloadTick) { date, _ -> date }
            .flatMapLatest { date ->
                repository.observeDay(date)
                    .map { TodayPayload(date, details = it) }
                    .catch { throwable ->
                        emit(TodayPayload(date, error = throwable.userMessage("Today's calendar data could not be loaded")))
                    }
            }

    val todayState: StateFlow<TodayUiState> = todayPayload
        .map { payload ->
            TodayUiState(
                date = payload.date,
                day = payload.details?.day,
                festivals = payload.details?.festivals.orEmpty(),
                loading = false,
                error = payload.error,
                outOfRange = !CalendarCoverage.contains(payload.date)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayUiState(_today.value, outOfRange = !CalendarCoverage.contains(_today.value))
        )

    // --------------------------------------------------------------- festivals

    private val allFestivals: Flow<FestivalsPayload> =
        _reloadTick.flatMapLatest {
            repository.observeAllFestivals()
                // This product is the 2027 edition. The Festivals destination is the
                // curated 2027 list; 2026/2028 observances still appear in day details
                // when the user browses those months.
                .map { festivals ->
                    FestivalsPayload(festivals.filter { it.date.startsWith("2027-") })
                }
                .catch { throwable ->
                    emit(FestivalsPayload(error = throwable.userMessage("Festivals could not be loaded")))
                }
        }

    val festivalsState: StateFlow<FestivalsUiState> = combine(
        allFestivals,
        _festivalQuery,
        _festivalFilter
    ) { payload, query, filter ->
        val normalized = normalizeForSearch(query)
        val festivals = payload.festivals.orEmpty()
        val filtered = festivals
            .asSequence()
            .filter { festival ->
                normalized.isEmpty() ||
                    normalizeForSearch(festival.nameNative).contains(normalized) ||
                    normalizeForSearch(festival.nameEnglish).contains(normalized)
            }
            .filter { festival ->
                when (filter) {
                    FestivalFilter.ALL -> true
                    FestivalFilter.HOLIDAYS -> festival.isPublicHoliday
                    // "Cultural" means the dataset's cultural category (Onam, Vishu,
                    // Uttarayan, Holi, Bestu Varas ...), not "everything that is not
                    // a public holiday".
                    FestivalFilter.CULTURAL -> festival.category == "cultural"
                }
            }
            .toList()
        FestivalsUiState(
            allFestivals = festivals,
            visibleFestivals = filtered,
            query = query,
            filter = filter,
            loading = payload.festivals == null && payload.error == null,
            error = payload.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FestivalsUiState()
    )

    // -------------------------------------------------------------- day detail

    val dayDetail: StateFlow<DayDetailUiState?> = combine(
        _detailDate.flatMapLatest { date ->
            if (date == null) {
                flowOf(null)
            } else {
                repository.observeDay(date)
                    .map { DayPayload(date, details = it) }
                    .catch { throwable ->
                        emit(DayPayload(date, error = throwable.userMessage("Day details could not be loaded")))
                    }
            }
        },
        settings
    ) { payload, currentSettings ->
        if (payload == null) return@combine null
        DayDetailUiState(
            date = payload.date,
            day = payload.details?.day,
            festivals = payload.details?.festivals.orEmpty(),
            isFavorite = payload.date.toEpochDay() in currentSettings.favoriteDays,
            error = payload.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    // ------------------------------------------------------------- dataset info

    private val datasetInfoPayload: Flow<Pair<DatasetInfo?, String?>> =
        _reloadTick.flatMapLatest {
            flow<DatasetInfo?> { emit(repository.datasetInfo()) }
                .map { info -> Pair<DatasetInfo?, String?>(info, null) }
                .catch { throwable ->
                    emit(null to throwable.userMessage("Dataset information is unavailable"))
                }
        }

    val datasetInfo: StateFlow<DatasetInfo?> = datasetInfoPayload
        .map { it.first }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val datasetInfoError: StateFlow<String?> = datasetInfoPayload
        .map { it.second }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val globalError: StateFlow<String?> = _globalError.asStateFlow()

    // ------------------------------------------------------------- navigation

    fun previousMonth() {
        followingToday = false
        _month.update { CalendarCoverage.clampMonth(it.minusMonths(1)) }
    }

    fun nextMonth() {
        followingToday = false
        _month.update { CalendarCoverage.clampMonth(it.plusMonths(1)) }
    }

    fun showMonth(target: YearMonth) {
        followingToday = false
        _month.value = CalendarCoverage.clampMonth(target)
    }

    fun goToToday() {
        val now = LocalDate.now()
        _today.value = now
        _month.value = CalendarCoverage.clampMonth(YearMonth.from(now))
        followingToday = true
    }

    /**
     * Called on ON_RESUME. Only advances the displayed month when the user was
     * following today and the month they were looking at was the previous "today"
     * month. Never hijacks deliberate browsing of an earlier month.
     */
    fun refreshToday() {
        val now = LocalDate.now()
        val previousToday = _today.value
        if (now == previousToday) return
        _today.value = now
        if (followingToday && _month.value == YearMonth.from(previousToday)) {
            _month.value = CalendarCoverage.clampMonth(YearMonth.from(now))
        }
    }

    fun openDay(date: LocalDate) {
        if (!CalendarCoverage.contains(date)) return
        _detailDate.value = date
    }

    fun closeDay() {
        _detailDate.value = null
    }

    fun setFestivalQuery(query: String) {
        _festivalQuery.value = query
    }

    fun setFestivalFilter(filter: FestivalFilter) {
        _festivalFilter.value = filter
    }

    // ---------------------------------------------------------------- actions

    fun toggleFavorite() {
        val date = _detailDate.value ?: return
        if (dayDetail.value?.day == null) return
        viewModelScope.launch {
            settingsRepository.toggleFavorite(date.toEpochDay()).onFailure {
                _globalError.value = SAVE_ERROR
            }
        }
    }

    fun setLanguageMode(mode: AppLanguageMode) {
        viewModelScope.launch {
            settingsRepository.setLanguageMode(mode).onFailure { _globalError.value = SAVE_ERROR }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode).onFailure { _globalError.value = SAVE_ERROR }
        }
    }

    fun setTextSize(option: TextSizeOption) {
        viewModelScope.launch {
            settingsRepository.setTextSize(option).onFailure { _globalError.value = SAVE_ERROR }
        }
    }

    fun clearError() {
        _globalError.value = null
    }

    /** Restarts all data flows after an import/read failure. */
    fun retry() {
        _globalError.value = null
        _reloadTick.update { it + 1 }
    }

    private fun Throwable.userMessage(fallback: String): String =
        message?.takeIf { it.isNotBlank() } ?: fallback

    companion object {
        private const val KEY_MONTH = "calendar.month"
        private const val KEY_QUERY = "festivals.query"
        private const val KEY_FILTER = "festivals.filter"
        private const val KEY_DETAIL = "day.detail"
        private const val SAVE_ERROR = "Could not save your change. Please try again."

        /** NFC, joiner-insensitive, whitespace-collapsed, case-folded search key. */
        fun normalizeForSearch(text: String): String =
            Normalizer.normalize(text, Normalizer.Form.NFC)
                .replace("\u200C", "")
                .replace("\u200D", "")
                .replace(Regex("\\s+"), " ")
                .trim()
                .lowercase(Locale.ROOT)

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as BharatCalendarApplication
                CalendarViewModel(
                    repository = application.container.calendarRepository,
                    settingsRepository = application.container.settingsRepository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
