package com.bharatcalendar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bharatcalendar.BharatCalendarApplication
import com.bharatcalendar.data.SettingsRepository
import com.bharatcalendar.data.horoscope.HoroscopeContent
import com.bharatcalendar.data.horoscope.HoroscopeError
import com.bharatcalendar.data.horoscope.HoroscopeException
import com.bharatcalendar.data.horoscope.HoroscopePeriod
import com.bharatcalendar.data.horoscope.HoroscopeRepository
import com.bharatcalendar.data.horoscope.RashiSign
import com.bharatcalendar.data.horoscope.toContent
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

data class HoroscopeUiState(
    val sign: RashiSign = RashiSign.ARIES,
    val period: HoroscopePeriod = HoroscopePeriod.DAILY,
    val loading: Boolean = true,
    /** True while the English reading is being machine-translated into the app language. */
    val translating: Boolean = false,
    val error: HoroscopeError? = null,
    val content: HoroscopeContent? = null,
    val language: AppLanguageMode = AppLanguageMode.NATIVE
)

/**
 * Drives the Horoscope destination: selected rashi + period, fetch from the public
 * API (cached), and translation into the app language. The reading follows the app
 * language automatically — switching language in Settings re-renders it translated.
 *
 * Retry forces a single network refresh via [pendingForceRefresh] so subsequent
 * sign/period/language switches keep benefiting from the cache.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HoroscopeViewModel internal constructor(
    private val repository: HoroscopeRepository,
    settingsFlow: Flow<AppSettings>,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    constructor(
        repository: HoroscopeRepository,
        settingsRepository: SettingsRepository,
        savedStateHandle: SavedStateHandle = SavedStateHandle()
    ) : this(repository, settingsRepository.settings, savedStateHandle)

    private val _sign = MutableStateFlow(
        RashiSign.fromApi(savedStateHandle.get<String>(KEY_SIGN)) ?: RashiSign.ARIES
    )
    private val _period = MutableStateFlow(
        HoroscopePeriod.fromApi(savedStateHandle.get<String>(KEY_PERIOD)) ?: HoroscopePeriod.DAILY
    )
    private val _reloadTick = MutableStateFlow(0)
    private val pendingForceRefresh = AtomicBoolean(false)

    init {
        viewModelScope.launch { _sign.collect { savedStateHandle[KEY_SIGN] = it.apiKey } }
        viewModelScope.launch { _period.collect { savedStateHandle[KEY_PERIOD] = it.apiKey } }
    }

    private data class Request(
        val sign: RashiSign,
        val period: HoroscopePeriod,
        val tick: Int,
        val language: AppLanguageMode
    )

    // Observe settingsFlow directly (no default NATIVE initial value)
    // so English-mode users never trigger an unwanted Google Translate call before
    // DataStore emits their saved preference.
    val uiState: StateFlow<HoroscopeUiState> = combine(
        _sign, _period, _reloadTick, settingsFlow
    ) { sign, period, tick, currentSettings ->
        Request(sign, period, tick, currentSettings.languageMode)
    }.flatMapLatest { request ->
        flow {
            val forceRefresh = pendingForceRefresh.getAndSet(false)
            emit(
                HoroscopeUiState(
                    sign = request.sign,
                    period = request.period,
                    loading = true,
                    language = request.language
                )
            )
            val result = repository.fetch(request.sign, request.period, forceRefresh = forceRefresh)
            val fetch = result.getOrElse { throwable ->
                emit(
                    HoroscopeUiState(
                        sign = request.sign,
                        period = request.period,
                        loading = false,
                        error = (throwable as? HoroscopeException)?.kind ?: HoroscopeError.NETWORK,
                        language = request.language
                    )
                )
                return@flow
            }
            val english = fetch.raw.toContent(
                translated = false,
                partialTranslation = false,
                fromCache = fetch.fromCache,
                offline = fetch.offline
            )
            if (request.language == AppLanguageMode.ENGLISH) {
                emit(
                    HoroscopeUiState(
                        sign = request.sign,
                        period = request.period,
                        loading = false,
                        content = english.copy(translated = true, partialTranslation = false),
                        language = request.language
                    )
                )
                return@flow
            }
            // Native / bilingual: show the reading immediately, then swap in the
            // machine translation once it arrives (cached after the first time).
            emit(
                HoroscopeUiState(
                    sign = request.sign,
                    period = request.period,
                    loading = false,
                    translating = true,
                    content = repository.localizeFixedText(english),
                    language = request.language
                )
            )
            val translated = repository.translateContent(english, languageIsEnglish = false)
            emit(
                HoroscopeUiState(
                    sign = request.sign,
                    period = request.period,
                    loading = false,
                    content = translated,
                    language = request.language
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HoroscopeUiState()
    )

    fun selectSign(sign: RashiSign) {
        _sign.value = sign
    }

    fun selectPeriod(period: HoroscopePeriod) {
        _period.value = period
    }

    fun retry() {
        pendingForceRefresh.set(true)
        _reloadTick.update { it + 1 }
    }

    companion object {
        private const val KEY_SIGN = "horoscope.sign"
        private const val KEY_PERIOD = "horoscope.period"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as BharatCalendarApplication
                HoroscopeViewModel(
                    repository = application.container.horoscopeRepository,
                    settingsRepository = application.container.settingsRepository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
