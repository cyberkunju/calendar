package com.bharatcalendar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.test.core.app.ApplicationProvider
import com.bharatcalendar.data.seed.CalendarSeedDto
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.appCopyFor
import com.bharatcalendar.widget.CalendarWidgets
import kotlinx.serialization.json.Json
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.YearMonth

/** Draws both widgets to /docs/screenshots; the picker previews are cut from these. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
class WidgetScreenshotTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val seed: CalendarSeedDto by lazy {
        val text = context.assets.open("calendar-2027.json").bufferedReader().use { it.readText() }
        Json { ignoreUnknownKeys = true }.decodeFromString(CalendarSeedDto.serializer(), text)
    }
    private val strings by lazy {
        AppStrings(appCopyFor(BuildConfig.REGION_ID, BuildConfig.UI_LOCALE), AppLanguageMode.NATIVE)
    }
    private val today = LocalDate.of(2027, 4, 15)

    @Test
    fun todayWidget() {
        val views = CalendarWidgets.todayViews(
            context, strings, today,
            seed.days.first { it.date == today.toString() },
            seed.festivals.filter { it.date == today.toString() },
            emptyList()
        )
        capture(views, 220, 140, "${BuildConfig.REGION_ID}-widget-today.png")
    }

    @Test
    fun monthWidget() {
        val month = YearMonth.from(today)
        val views = CalendarWidgets.monthViews(
            context, strings, month, today,
            seed.days.filter { YearMonth.from(LocalDate.parse(it.date)) == month },
            seed.festivals.filter { YearMonth.from(LocalDate.parse(it.date)) == month }
                .groupBy { it.epochDay },
            emptySet(),
            widthDp = 360,
            heightDp = 440
        )
        capture(views, 360, 440, "${BuildConfig.REGION_ID}-widget-month.png")
    }

    private fun capture(views: RemoteViews, widthDp: Int, heightDp: Int, name: String) {
        val density = context.resources.displayMetrics.density
        val width = (widthDp * density).toInt()
        val height = (heightDp * density).toInt()
        val root = views.apply(context, FrameLayout(context))
        root.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
        )
        root.layout(0, 0, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        val dir = File(System.getProperty("screenshot.dir") ?: "docs/screenshots")
        dir.mkdirs()
        FileOutputStream(File(dir, name)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}