package com.bharatcalendar

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.bharatcalendar.data.horoscope.HoroscopePeriod
import com.bharatcalendar.data.horoscope.HoroscopeRepository
import com.bharatcalendar.data.horoscope.RashiSign
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import com.bharatcalendar.ui.HoroscopeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicInteger

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class HoroscopeViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun retryForcesRefreshOnlyOnce() = runTest(testDispatcher) {
        val settingsFlow = MutableStateFlow(AppSettings(languageMode = AppLanguageMode.ENGLISH))
        val calls = AtomicInteger(0)
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = { url ->
                val count = calls.incrementAndGet()
                val sign = url.substringAfter("sign=").substringBefore("&")
                """{"sign":"$sign","period":"daily","date_label":"28 Dec 2026","rashi":"$sign","positive":"call-$count"}"""
            },
            retryDelayMs = 0L,
            ioDispatcher = testDispatcher
        )
        val vm = HoroscopeViewModel(repo, settingsFlow, SavedStateHandle())
        val collector = launch { vm.uiState.collect {} }

        advanceUntilIdle()
        assertEquals(1, calls.get())
        assertEquals("call-1", vm.uiState.value.content?.sections?.firstOrNull()?.body)
        assertFalse(vm.uiState.value.content!!.offline)

        // Retry forces exactly one refresh (call 2).
        vm.retry()
        advanceUntilIdle()
        assertEquals(2, calls.get())
        assertEquals("call-2", vm.uiState.value.content?.sections?.firstOrNull()?.body)

        // Switching to Taurus fetches Taurus once (call 3).
        vm.selectSign(RashiSign.TAURUS)
        advanceUntilIdle()
        assertEquals(3, calls.get())

        // Switching back to Aries must hit the fresh cache (still 3 calls) and stay online.
        vm.selectSign(RashiSign.ARIES)
        advanceUntilIdle()
        assertEquals(3, calls.get())
        assertEquals(RashiSign.ARIES, vm.uiState.value.sign)
        assertEquals(HoroscopePeriod.DAILY, vm.uiState.value.period)
        assertEquals("call-2", vm.uiState.value.content?.sections?.firstOrNull()?.body)
        assertFalse(vm.uiState.value.content!!.offline)

        collector.cancel()
    }

    @Test
    fun savedStateRestoresSignAndPeriodWithoutPrematureTranslation() = runTest(testDispatcher) {
        // Like DataStore, the saved settings arrive only after collection has started.
        val settingsFlow = MutableSharedFlow<AppSettings>(replay = 1)
        val urls = mutableListOf<String>()
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "gu",
            httpGetFn = { url ->
                urls.add(url)
                """{"sign":"leo","period":"monthly","date_label":"Dec 2026","rashi":"Leo","general":"Steady"}"""
            },
            retryDelayMs = 0L,
            ioDispatcher = testDispatcher
        )
        val saved = SavedStateHandle(mapOf("horoscope.sign" to "leo", "horoscope.period" to "monthly"))
        val vm = HoroscopeViewModel(repo, settingsFlow, saved)
        val collector = launch { vm.uiState.collect {} }
        advanceUntilIdle()
        assertEquals("nothing is requested before settings load", 0, urls.size)

        settingsFlow.emit(AppSettings(languageMode = AppLanguageMode.ENGLISH))
        advanceUntilIdle()
        assertEquals(RashiSign.LEO, vm.uiState.value.sign)
        assertEquals(HoroscopePeriod.MONTHLY, vm.uiState.value.period)
        assertEquals(1, urls.size)
        assertEquals(true, urls.single().contains("period=monthly&sign=leo"))
        collector.cancel()
    }
}
