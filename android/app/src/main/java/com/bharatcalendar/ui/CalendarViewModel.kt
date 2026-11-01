package com.bharatcalendar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class FestivalFilter(val labelKey: String) {
    ALL("all"),
    HOLIDAYS("holidays"),
    CULTURAL("cultural")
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
    val error: String? = null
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
    val isFavorite: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val repository: com.bharatcalendar.data.CalendarRepository,
    private val settingsRepository: com.bharatcalendar.data.SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    private val _today = MutableStateFlow(LocalDate.now())
    val today: StateFlow<LocalDate> = _today.asStateFlow()

    private val _month = MutableStateFlow(YearMonth.from(_today.value))
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    private val _festivalQuery = MutableStateFlow("")
    val festivalQuery: StateFlow<String> = _festivalQuery.asStateFlow()

    private val _festivalFilter = MutableStateFlow(FestivalFilter.ALL)
    val festivalFilter: StateFlow<FestivalFilter> = _festivalFilter.asStateFlow()

    private val _detailDate = MutableStateFlow<LocalDate?>(null)
    val detailDate: StateFlow<LocalDate?> = _detailDate.asStateFlow()

    private val _globalError = MutableStateFlow<String?>(null)
    private val _reloadTick = MutableStateFlow(0)

    private val monthData: kotlinx.coroutines.flow.Flow<MonthData> =
        combine(_month, _reloadTick) { month, _ -> month }
        .flatMapLatest { repository.observeMonth(it) }
        .catch { throwable ->
            _globalError.value = throwable.message ?: "Calendar data could not be loaded"
            emit(MonthData(emptyList(), emptyList()))
        }

    val monthState: StateFlow<MonthUiState> = combine(_month, monthData) { month, data ->
        MonthUiState(
            month = month,
            days = data.days,
            festivalsByDay = data.festivals.groupBy { it.epochDay },
            loading = false
        )
    }.catch { throwable ->
        _globalError.value = throwable.message ?: "Calendar data could not be loaded"
        emit(MonthUiState(_month.value, loading = false, error = _globalError.value))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MonthUiState(_month.value)
    )

    private val todayDetails: kotlinx.coroutines.flow.Flow<DayDetails> =
        combine(_today, _reloadTick) { date, _ -> date }
        .flatMapLatest { repository.observeDay(it) }
        .catch { throwable ->
            _globalError.value = throwable.message ?: "Today's calendar data could not be loaded"
            emit(DayDetails(null, emptyList()))
        }

    val todayState: StateFlow<TodayUiState> = combine(_today, todayDetails) { date, details ->
        TodayUiState(
            date = date,
            day = details.day,
            festivals = details.festivals,
            loading = false
        )
    }.catch { throwable ->
        _globalError.value = throwable.message ?: "Today's calendar data could not be loaded"
        emit(TodayUiState(_today.value, loading = false, error = _globalError.value))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(_today.value)
    )

    private val allFestivals: kotlinx.coroutines.flow.Flow<List<FestivalEntity>> =
        _reloadTick.flatMapLatest { repository.observeAllFestivals() }
            // This product is the 2027 edition. The Festivals destination is the
            // curated 2027 list; 2026/2028 observances still appear in day details
            // when the user browses those months.
            .map { festivals -> festivals.filter { it.date.startsWith("2027-") } }
            .catch { throwable ->
                _globalError.value = throwable.message ?: "Festivals could not be loaded"
                emit(emptyList())
            }

    val festivalsState: StateFlow<FestivalsUiState> = combine(
        allFestivals,
        _festivalQuery,
        _festivalFilter
    ) { festivals, query, filter ->
        val normalized = query.trim()
        val filtered = festivals
            .asSequence()
            .filter { festival ->
                normalized.isEmpty() ||
                    festival.nameNative.contains(normalized, ignoreCase = true) ||
                    festival.nameEnglish.contains(normalized, ignoreCase = true)
            }
            .filter { festival ->
                when (filter) {
                    FestivalFilter.ALL -> true
                    FestivalFilter.HOLIDAYS -> festival.isPublicHoliday
                    FestivalFilter.CULTURAL -> !festival.isPublicHoliday
                }
            }
            .toList()
        FestivalsUiState(
            allFestivals = festivals,
            visibleFestivals = filtered,
            query = query,
            filter = filter,
            loading = false
        )
    }.catch { throwable ->
        _globalError.value = throwable.message ?: "Festivals could not be loaded"
        emit(FestivalsUiState(loading = false, error = _globalError.value))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FestivalsUiState()
    )

    val dayDetail: StateFlow<DayDetailUiState?> = combine(
        _detailDate.flatMapLatest { date ->
            if (date == null) flowOf(null) else repository.observeDay(date)
        },
        settings
    ) { details, currentSettings ->
        val date = _detailDate.value ?: return@combine null
        if (details == null) return@combine null
        DayDetailUiState(
            date = date,
            day = details.day,
            festivals = details.festivals,
            isFavorite = date.toEpochDay() in currentSettings.favoriteDays
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val datasetInfo: StateFlow<DatasetInfo?> = _reloadTick.flatMapLatest {
        kotlinx.coroutines.flow.flow<DatasetInfo?> { emit(repository.datasetInfo()) }
    }.catch { throwable ->
        _globalError.value = throwable.message ?: "Dataset information is unavailable"
        emit(null)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    val globalError: StateFlow<String?> = _globalError.asStateFlow()

    fun previousMonth() = _month.update { it.minusMonths(1) }

    fun nextMonth() = _month.update { it.plusMonths(1) }

    fun showMonth(target: YearMonth) {
        _month.value = target
    }

    fun goToToday() {
        _today.value = LocalDate.now()
        _month.value = YearMonth.from(_today.value)
    }

    fun refreshToday() {
        _today.value = LocalDate.now()
        if (_month.value == _today.value.minusDays(1).let(YearMonth::from)) {
            _month.value = YearMonth.from(_today.value)
        }
    }

    fun openDay(date: LocalDate) {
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

    fun toggleFavorite() {
        val date = _detailDate.value ?: return
        viewModelScope.launch { settingsRepository.toggleFavorite(date.toEpochDay()) }
    }

    fun setLanguageMode(mode: AppLanguageMode) {
        viewModelScope.launch { settingsRepository.setLanguageMode(mode) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setTextSize(option: TextSizeOption) {
        viewModelScope.launch { settingsRepository.setTextSize(option) }
    }

    fun clearError() {
        _globalError.value = null
    }

    /** Restarts all data flows after an import/read failure. */
    fun retry() {
        _globalError.value = null
        _reloadTick.update { it + 1 }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as BharatCalendarApplication
                CalendarViewModel(
                    repository = application.container.calendarRepository,
                    settingsRepository = application.container.settingsRepository
                )
            }
        }
    }
}
