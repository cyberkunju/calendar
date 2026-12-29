package com.bharatcalendar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.bharatcalendar.data.horoscope.HoroscopeContent
import com.bharatcalendar.data.horoscope.HoroscopePeriod
import com.bharatcalendar.data.horoscope.HoroscopeSection
import com.bharatcalendar.data.horoscope.RashiSign
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.data.seed.CalendarSeedDto
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.model.RegionConfig
import com.bharatcalendar.model.TextSizeOption
import com.bharatcalendar.model.ThemeMode
import com.bharatcalendar.ui.FestivalFilter
import com.bharatcalendar.ui.HoroscopeUiState
import com.bharatcalendar.ui.FestivalsUiState
import com.bharatcalendar.ui.MonthUiState
import com.bharatcalendar.ui.TodayUiState
import com.bharatcalendar.ui.components.CalendarBottomBar
import com.bharatcalendar.ui.components.CalendarTopBar
import com.bharatcalendar.ui.components.MonthMasthead
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.copy.appCopyFor
import com.bharatcalendar.ui.navigation.CalendarRoutes
import com.bharatcalendar.ui.screens.CalendarScreen
import com.bharatcalendar.ui.screens.FestivalsScreen
import com.bharatcalendar.ui.screens.HoroscopeScreen
import com.bharatcalendar.ui.screens.SettingsScreen
import com.bharatcalendar.ui.screens.TodayScreen
import com.bharatcalendar.ui.theme.CalendarTheme
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.YearMonth

/**
 * Renders each primary screen with real 2027-04 data from the bundled seed and
 * writes PNGs to /screenshots. Runs headlessly through Robolectric's native graphics
 * pipeline, so it also verifies that the Compose tree can actually draw.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val seedJson = Json { ignoreUnknownKeys = true }
    private val seed: CalendarSeedDto by lazy { loadSeed() }
    private val region: RegionConfig by lazy { regionConfig() }
    private val copy by lazy { appCopyFor(region.id, region.uiLocale) }
    private val strings by lazy { AppStrings(copy, AppLanguageMode.NATIVE) }
    private val datasetInfo: DatasetInfo by lazy { datasetInfo() }
    private val month: YearMonth = YearMonth.of(2027, 4)
    private val today: LocalDate = LocalDate.of(2027, 4, 15)

    @Test
    fun calendarScreen() {
        val days = monthDays()
        val festivals = monthFestivals()
        render(route = CalendarRoutes.CALENDAR) {
            CalendarScreen(
                month = month,
                monthState = MonthUiState(
                    month = month,
                    days = days,
                    festivalsByDay = festivals.groupBy { it.epochDay },
                    loading = false,
                    error = null
                ),
                today = today,
                selectedDate = today,
                datasetInfo = datasetInfo,
                onPreviousMonth = {},
                onNextMonth = {},
                onShowMonth = {},
                onGoToToday = {},
                onOpenDay = {},
                onRetry = {}
            )
        }
        capture("${region.id}-calendar-light.png")
    }

    @Test
    fun todayScreen() {
        render(route = CalendarRoutes.TODAY) {
            TodayScreen(
                todayState = todayState(),
                datasetInfo = datasetInfo,
                onOpenDay = {},
                onViewMonth = {},
                onRetry = {}
            )
        }
        capture("${region.id}-today-light.png")
    }

    @Test
    fun festivalsScreen() {
        val festivals = seed.festivals
            .filter { it.date.startsWith("2027-") }
            .sortedBy { it.epochDay }
        render(route = CalendarRoutes.FESTIVALS) {
            FestivalsScreen(
                state = FestivalsUiState(
                    allFestivals = festivals,
                    visibleFestivals = festivals,
                    query = "",
                    filter = FestivalFilter.ALL,
                    loading = false,
                    error = null
                ),
                onQueryChange = {},
                onFilterChange = {},
                onOpenFestival = {},
                onOpenMonth = {},
                onRetry = {}
            )
        }
        capture("${region.id}-festivals-light.png")
    }

    @Test
    fun settingsScreen() {
        render(route = CalendarRoutes.SETTINGS) {
            SettingsScreen(
                settings = AppSettings(),
                datasetInfo = datasetInfo,
                onLanguageModeChange = {},
                onThemeModeChange = {},
                onTextSizeChange = {}
            )
        }
        capture("${region.id}-settings-light.png")
    }

    @Test
    fun horoscopeScreen() {
        val ml = region.id == "malayalam"
        val sample = HoroscopeContent(
            sign = RashiSign.ARIES,
            period = HoroscopePeriod.DAILY,
            dateLabel = if (ml) "26 ഡിസംബർ 2026" else "26 ડિસેમ્બર 2026",
            rashiLine = if (ml) "മേടം രാശി · ചൊവ്വ ഭരിക്കുന്നത്" else "મેષ રાશિ · મંગળ શાસક",
            sections = listOf(
                HoroscopeSection(
                    "positive",
                    if (ml) "പുതിയ പദ്ധതികൾ രൂപപ്പെടുകയും നിങ്ങൾക്ക് പ്രയോജനകരമാകുകയും ചെയ്യും. നിങ്ങളുടെ ജീവിതശൈലിയും സംസാരരീതിയും മറ്റുള്ളവരെ നിങ്ങളിലേക്ക് ആകർഷിക്കും."
                    else "નવી યોજનાઓ આકાર લેશે અને તમારા માટે ફાયદાકારક સાબિત થશે. તમારી જીવનશૈલી અને બોલવાની રીત અન્યને તમારી તરફ આકર્ષશે."
                ),
                HoroscopeSection(
                    "negative",
                    if (ml) "ചെലവുകൾ കൂടുന്നത് ആശങ്കയുണ്ടാക്കാം; സമതുലിതമായ ബജറ്റ് പാലിക്കുക. കുടുംബകാര്യങ്ങളിൽ പുറത്തുനിന്നുള്ള ഇടപെടൽ ഒഴിവാക്കുക."
                    else "ખર્ચ વધવાથી ચિંતા થઈ શકે છે; સંતુલિત બજેટ રાખો. પારિવારિક બાબતોમાં બહારની દખલ ટાળો."
                ),
                HoroscopeSection(
                    "career",
                    if (ml) "നിശ്ചലമായിരുന്ന ജോലികൾ വീണ്ടും ചലനാത്മകമാകും. സ്വാധീനമുള്ള ഒരാളുടെ മാർഗനിർദേശം നിങ്ങൾക്ക് വലിയ നേട്ടമുണ്ടാക്കും."
                    else "અટકેલી કામગીરી ફરી ગતિ પકડશે. પ્રભાવશાળી વ્યક્તિનું માર્ગદર્શન તમને મોટી સિદ્ધિ અપાવશે."
                )
            ),
            tarotCard = if (ml) "വാൻഡുകളുടെ രാജാവ്" else "વાન્ડ્સનો રાજા",
            tarotBody = if (ml) "കുടുംബത്തിലെ മുതിർന്നവരുമായി ഒരു പ്രധാന കാര്യത്തെക്കുറിച്ചുള്ള അന്തിമ ചർച്ചകൾ നടക്കും."
            else "પરિવારના વડીલો સાથે એક મહત્વપૂર્ણ બાબતની અંતિમ ચર્ચા થશે.",
            luckyColour = if (ml) "മഞ്ഞ" else "પીળો",
            luckyNumber = 9,
            translated = true
        )
        render(route = CalendarRoutes.HOROSCOPE) {
            HoroscopeScreen(
                state = HoroscopeUiState(
                    sign = RashiSign.ARIES,
                    period = HoroscopePeriod.DAILY,
                    loading = false,
                    content = sample,
                    language = AppLanguageMode.NATIVE
                ),
                regionId = region.id,
                onSelectSign = {},
                onSelectPeriod = {},
                onRetry = {}
            )
        }
        capture("${region.id}-horoscope-light.png")
    }

    @Test
    fun calendarScreenDark() {
        render(route = CalendarRoutes.CALENDAR, themeMode = ThemeMode.DARK) {
            CalendarScreen(
                month = month,
                monthState = MonthUiState(
                    month = month,
                    days = monthDays(),
                    festivalsByDay = monthFestivals().groupBy { it.epochDay },
                    loading = false,
                    error = null
                ),
                today = today,
                selectedDate = today,
                datasetInfo = datasetInfo,
                onPreviousMonth = {},
                onNextMonth = {},
                onShowMonth = {},
                onGoToToday = {},
                onOpenDay = {},
                onRetry = {}
            )
        }
        capture("${region.id}-calendar-dark.png")
    }

    @Test
    fun calendarScreenExtraLargeText() {
        render(
            route = CalendarRoutes.CALENDAR,
            textSize = TextSizeOption.EXTRA_LARGE
        ) {
            CalendarScreen(
                month = month,
                monthState = MonthUiState(
                    month = month,
                    days = monthDays(),
                    festivalsByDay = monthFestivals().groupBy { it.epochDay },
                    loading = false,
                    error = null
                ),
                today = today,
                selectedDate = today,
                datasetInfo = datasetInfo,
                onPreviousMonth = {},
                onNextMonth = {},
                onShowMonth = {},
                onGoToToday = {},
                onOpenDay = {},
                onRetry = {}
            )
        }
        capture("${region.id}-calendar-large-text.png")
    }

    private fun render(
        route: String = CalendarRoutes.CALENDAR,
        themeMode: ThemeMode = ThemeMode.LIGHT,
        textSize: TextSizeOption = TextSizeOption.NORMAL,
        content: @androidx.compose.runtime.Composable () -> Unit
    ) {
        composeRule.setContent {
            CalendarTheme(
                regionConfig = region,
                themeMode = themeMode,
                textSize = textSize
            ) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        topBar = {
                            if (route == CalendarRoutes.CALENDAR) {
                                MonthMasthead(
                                    month = month,
                                    days = monthDays(),
                                    today = today,
                                    onPrevious = {},
                                    onNext = {},
                                    onShowMonth = {},
                                    onGoToToday = {},
                                    onOpenSettings = {}
                                )
                            } else CalendarTopBar(
                                currentRoute = route,
                                onOpenSettings = {},
                                onBack = {}
                            )
                        },
                        bottomBar = {
                            if (route != CalendarRoutes.SETTINGS) {
                                CalendarBottomBar(currentRoute = route, onSelect = {})
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            content()
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun capture(name: String) {
        composeRule.waitForIdle()
        // Compose's captureToImage() waits for a hardware redraw that Robolectric
        // never performs. Drawing the decor view ourselves goes through the native
        // software canvas and produces real pixels.
        val view = composeRule.activity.window.decorView
        check(view.width > 300 && view.height > 600) {
            "Window not laid out: ${view.width}x${view.height}"
        }
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val dir = File(System.getProperty("screenshot.dir") ?: "screenshots")
        dir.mkdirs()
        val file = File(dir, name)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        check(file.length() > 10_000) { "Screenshot looks empty: ${file.length()} bytes" }
        // Stronger than a byte-count check: the frame must be a real rendered page
        // with the brand masthead, not a blank or single-colour bitmap.
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val distinctColours = pixels.toHashSet().size
        check(distinctColours > 200) {
            "Screenshot $name looks blank: only $distinctColours distinct colours"
        }
        // The corner is plain masthead; the centre is where the title text sits.
        val masthead = bitmap.getPixel(6, 6)
        val red = android.graphics.Color.red(masthead)
        val green = android.graphics.Color.green(masthead)
        val blue = android.graphics.Color.blue(masthead)
        check(red > green && red > blue) {
            "Screenshot $name: masthead pixel is not vermilion/maroon (r=$red g=$green b=$blue)"
        }
        // A quarter-width sample sits between tab labels, on the bottom-bar paper.
        val bottomBar = bitmap.getPixel(bitmap.width / 4, bitmap.height - 120)
        check(bottomBar != masthead) {
            "Screenshot $name: bottom bar is missing or same colour as the masthead"
        }
    }

    private fun monthDays(): List<DayEntity> = seed.days.filter {
        val date = LocalDate.parse(it.date)
        YearMonth.from(date) == month
    }

    private fun monthFestivals(): List<FestivalEntity> = seed.festivals.filter {
        val date = LocalDate.parse(it.date)
        YearMonth.from(date) == month
    }

    private fun todayState(): TodayUiState {
        val day = seed.days.first { it.date == today.toString() }
        return TodayUiState(
            date = today,
            day = day,
            festivals = seed.festivals.filter { it.date == today.toString() },
            loading = false,
            error = null
        )
    }

    private fun loadSeed(): CalendarSeedDto {
        val text = context.assets.open("calendar-2027.json").bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        return seedJson.decodeFromString(CalendarSeedDto.serializer(), text)
    }

    private fun datasetInfo(): DatasetInfo = DatasetInfo(
        datasetId = seed.datasetId,
        region = seed.region,
        calendarNameNative = seed.calendarNameNative,
        calendarNameEnglish = seed.calendarNameEnglish,
        verification = seed.verification,
        coverageStart = seed.coverage.start,
        coverageEnd = seed.coverage.end,
        generatedAt = seed.generatedAt,
        referenceLocationName = seed.referenceLocation.name,
        referenceLocationLat = seed.referenceLocation.lat,
        referenceLocationLon = seed.referenceLocation.lon,
        dayCount = seed.days.size,
        festivalCount = seed.festivals.size
    )

    private fun regionConfig(): RegionConfig = RegionConfig(
        id = BuildConfig.REGION_ID,
        uiLocale = BuildConfig.UI_LOCALE,
        accentArgb = 0xFF000000L or BuildConfig.ACCENT_HEX.removePrefix("#").toLong(16),
        accentSecondaryArgb = 0xFF000000L or
            BuildConfig.ACCENT_SECONDARY_HEX.removePrefix("#").toLong(16)
    )
}

