package com.bharatcalendar.ui.copy

import androidx.compose.ui.text.font.FontFamily
import com.bharatcalendar.ui.theme.NativeSerif
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.DatasetInfo
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Resolves [AppCopy] for the active language mode and formats dataset values.
 *
 * Rules:
 *  - NATIVE: native script only (the default, native-language-first experience).
 *  - ENGLISH: English only.
 *  - BILINGUAL: native primary, English as a secondary line for labels and dates.
 *
 * Dataset-provided strings (traditional dates, tithi, nakshatra, festival names) are
 * used verbatim in their native form; this class only chooses which of the two
 * pre-authored strings to show.
 */
@Immutable
class AppStrings(
    val copy: AppCopy,
    val mode: AppLanguageMode
) {
    // ---------------------------------------------------------------- resolution

    /**
     * Native headings use the bundled regional face. It has no Latin letters, so
     * English headings stay in the same sans as the rest of the screen.
     */
    val headingFont: FontFamily
        get() = if (mode == AppLanguageMode.ENGLISH) FontFamily.Default else NativeSerif

    fun text(value: Copy): String = when (mode) {
        AppLanguageMode.ENGLISH -> value.english
        AppLanguageMode.NATIVE, AppLanguageMode.BILINGUAL -> value.native
    }

    /** English secondary line in bilingual mode, or null when it would duplicate. */
    fun secondary(value: Copy): String? =
        if (mode == AppLanguageMode.BILINGUAL && value.english != value.native) {
            value.english
        } else {
            null
        }

    fun format(value: Copy, vararg arguments: Any): String =
        String.format(Locale.ROOT, text(value), *arguments)

    /** Formats one side of a [Copy] regardless of the active mode (bilingual pairs). */
    fun formatIn(value: Copy, english: Boolean, vararg arguments: Any): String =
        String.format(Locale.ROOT, if (english) value.english else value.native, *arguments)

    /**
     * Single-line label for tight controls (chips, buttons): native primary with the
     * English secondary after a dot separator in bilingual mode, so a chip never grows
     * to two lines.
     */
    fun compact(value: Copy): String = when (mode) {
        AppLanguageMode.ENGLISH -> value.english
        AppLanguageMode.NATIVE -> value.native
        AppLanguageMode.BILINGUAL ->
            if (value.english == value.native) value.native else "${value.native} (${value.english})"
    }

    // -------------------------------------------------------------------- names

    /**
     * Traditional day under the numeral. Malayalam cells show the solar day of the
     * month; Gujarati panchang cells show paksha + tithi, in Gujarati digits to
     * match the dates everywhere else, or "Sud/Vad 8" in English mode.
     */
    fun cellDayLabel(day: DayEntity?): String {
        if (day == null) return ""
        val tithi = day.tithiIndex
        if (copy.regionId != "gujarati" || tithi == null) return day.traditionalDay.toString()
        // The calendar's own day number, not the sunrise tithi: when Sud 1 has no
        // sunrise, the day opening the month is still written "Sud 1".
        val number = day.traditionalDay
        val pakshaDay = if (number <= 15) number else number - 15
        return if (mode == AppLanguageMode.ENGLISH) {
            "${if (number <= 15) "Sud" else "Vad"} $pakshaDay"
        } else {
            val digits = pakshaDay.toString().map { '\u0AE6' + (it - '0') }.joinToString("")
            "${if (number <= 15) "સુદ" else "વદ"} $digits"
        }
    }

    /** Native city name for the dataset's reference location. */
    fun locationCopy(name: String): Copy =
        if (name == copy.referenceCity.english) copy.referenceCity else Copy(name, name)

    fun monthName(month: Int): String = when (mode) {
        AppLanguageMode.ENGLISH -> copy.names.monthsEnglish[month - 1]
        else -> copy.names.monthsNative[month - 1]
    }

    fun weekdayShort(isoWeekday: Int): String = when (mode) {
        AppLanguageMode.ENGLISH -> copy.names.weekdaysEnglishShort[isoWeekday - 1]
        else -> copy.names.weekdaysNativeShort[isoWeekday - 1]
    }

    /** Sunday-first weekday heading used by the month grid. */
    fun weekdayHeading(sundayIndex: Int): Copy {
        val iso = if (sundayIndex == 0) 7 else sundayIndex
        return Copy(
            native = copy.names.weekdaysNativeShort[iso - 1],
            english = copy.names.weekdaysEnglishShort[iso - 1]
        )
    }

    /**
     * One- or two-character weekday mark used at 130 % text scale, where full
     * labels cannot physically fit a 7-column grid. It is a real abbreviation, not
     * a clipped word; the full heading stays in the accessibility description.
     */
    fun weekdayTiny(sundayIndex: Int): String {
        val index = sundayIndex.coerceIn(0, 6)
        if (mode == AppLanguageMode.ENGLISH) {
            return listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")[index]
        }
        val marks = when (copy.regionId) {
            "malayalam" -> listOf("ഞാ", "തി", "ചൊ", "ബു", "വ്യ", "വെ", "ശ")
            "gujarati" -> listOf("ર", "સો", "મં", "બુ", "ગુ", "શુ", "શ")
            else -> listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
        }
        return marks[index]
    }

    // ------------------------------------------------------------------- dates

    fun monthYearCopy(month: YearMonth): Copy = Copy(
        native = "${copy.names.monthsNative[month.monthValue - 1]} ${month.year}",
        english = "${copy.names.monthsEnglish[month.monthValue - 1]} ${month.year}"
    )

    fun gregorianDateCopy(date: LocalDate): Copy = Copy(
        native = buildString {
            append(copy.names.weekdaysNativeFull[date.dayOfWeek.value - 1])
            append(", ")
            append(date.dayOfMonth)
            append(' ')
            append(copy.names.monthsNative[date.monthValue - 1])
            append(' ')
            append(date.year)
        },
        english = buildString {
            append(copy.names.weekdaysEnglishFull[date.dayOfWeek.value - 1])
            append(", ")
            append(date.dayOfMonth)
            append(' ')
            append(copy.names.monthsEnglish[date.monthValue - 1])
            append(' ')
            append(date.year)
        }
    )

    fun monthDayCopy(date: LocalDate): Copy = Copy(
        native = "${date.dayOfMonth} ${copy.names.monthsNative[date.monthValue - 1]}",
        english = "${date.dayOfMonth} ${copy.names.monthsEnglish[date.monthValue - 1]}"
    )

    fun englishMonth(month: Int): String = copy.names.monthsEnglish[month - 1]

    /**
     * Singular/plural-aware count label. [english] forces one side (used when
     * building a bilingual pair); null follows the active language mode.
     */
    fun festivalCountLabel(count: Int, english: Boolean? = null): String =
        formatIn(
            if (count == 1) copy.festivalsCountOne else copy.festivalsCount,
            english ?: (mode == AppLanguageMode.ENGLISH),
            count
        )

    fun holidayCountLabel(count: Int, english: Boolean? = null): String =
        formatIn(
            if (count == 1) copy.holidaysCountOne else copy.holidaysCount,
            english ?: (mode == AppLanguageMode.ENGLISH),
            count
        )

    fun dayCountLabel(count: Int, english: Boolean? = null): String =
        formatIn(
            if (count == 1) copy.daysCountOne else copy.daysCount,
            english ?: (mode == AppLanguageMode.ENGLISH),
            count
        )

    fun sourceCountLabel(count: Int, english: Boolean? = null): String =
        formatIn(
            if (count == 1) copy.sourcesCountOne else copy.sourcesCount,
            english ?: (mode == AppLanguageMode.ENGLISH),
            count
        )

    /** Nakshatra name in the active language (English mode must not leak native script). */
    fun nakshatraCopy(day: DayEntity?): Copy? = pairCopy(day?.nakshatraNative, day?.nakshatraEnglish)

    /**
     * Whether month cells carry a nakshatra line. Malayalam readers look it up
     * daily (birthdays follow it). The Gujarati date in the cell is already the tithi.
     */
    val cellsShowNakshatra: Boolean get() = copy.regionId == "malayalam"

    fun timeRange(start: String?, end: String?): String? {
        val first = sunTime(start) ?: return null
        val second = sunTime(end) ?: return null
        return "$first – $second"
    }

    /** "മീനം – മേടം 1202": the traditional months and year a set of days spans. */
    fun traditionalSpan(days: List<DayEntity>): String? {
        if (days.isEmpty()) return null
        val months = days.map { text(traditionalMonthCopy(it)) }.distinct()
        val years = days.map { day ->
            if (mode == AppLanguageMode.ENGLISH) {
                day.traditionalYear.toString()
            } else {
                day.traditionalYearLabelNative.substringAfterLast(' ')
            }
        }.distinct()
        return "${months.joinToString(" – ")} ${years.joinToString("–")}"
    }

    fun weekdayCopy(date: LocalDate): Copy = Copy(
        native = copy.names.weekdaysNativeFull[date.dayOfWeek.value - 1],
        english = copy.names.weekdaysEnglishFull[date.dayOfWeek.value - 1]
    )

    fun traditionalDateCopy(day: DayEntity?): Copy? {
        if (day == null) return null
        return Copy(native = day.traditionalDateNative, english = day.traditionalDateEnglish)
    }

    fun traditionalMonthCopy(day: DayEntity): Copy =
        Copy(native = day.traditionalMonthNative, english = day.traditionalMonthEnglish)

    fun panchangCopy(day: DayEntity?): PanchangCopy? {
        if (day == null) return null
        return PanchangCopy(
            tithi = pairCopy(day.tithiNative, day.tithiEnglish),
            paksha = pairCopy(day.pakshaNative, day.pakshaEnglish),
            nakshatra = pairCopy(day.nakshatraNative, day.nakshatraEnglish),
            isHoliday = day.isHoliday,
            dataStatus = day.dataStatus
        )
    }

    fun pairCopy(native: String?, english: String?): Copy? {
        val nativeValue = native?.takeIf { it.isNotBlank() }
        val englishValue = english?.takeIf { it.isNotBlank() }
        return when {
            nativeValue == null && englishValue == null -> null
            nativeValue == null -> Copy(englishValue!!, englishValue)
            englishValue == null -> Copy(nativeValue, nativeValue)
            else -> Copy(nativeValue, englishValue)
        }
    }

    // ---------------------------------------------------------------- festivals

    fun festivalName(festival: FestivalEntity): Copy =
        Copy(native = festival.nameNative, english = festival.nameEnglish)

    /** Null rather than an English paragraph on a native-language screen. */
    fun festivalDescription(festival: FestivalEntity): Copy? {
        if (mode != AppLanguageMode.ENGLISH && festival.descriptionNative.isNullOrBlank()) return null
        return pairCopy(festival.descriptionNative, festival.descriptionEnglish)
    }

    /**
     * Plain-language note for a date that sources disagree on. The dataset's own
     * `notes` field holds research codes and is not shown to readers.
     */
    fun reviewNote(festival: FestivalEntity): Copy {
        val alternate = festival.altDate?.let(::parseIsoDate) ?: return copy.confirmLocallyNote
        val date = monthDayCopy(alternate)
        return Copy(
            native = formatIn(copy.alternateDateNote, english = false, date.native),
            english = formatIn(copy.alternateDateNote, english = true, date.english)
        )
    }

    fun festivalDateCopy(festival: FestivalEntity): Copy =
        gregorianDateCopy(LocalDate.ofEpochDay(festival.epochDay))

    // ------------------------------------------------------------------- status

    fun dataStatusCopy(status: String?): Copy = when (status?.trim()?.lowercase(Locale.ROOT)) {
        "verified" -> copy.dataStatusVerified
        "review-needed", "review_needed", "reviewneeded" -> copy.dataStatusReview
        "calculated" -> copy.dataStatusCalculated
        else -> copy.verificationUnknown
    }

    fun verificationCopy(status: String?): Copy = when (status?.trim()?.lowercase(Locale.ROOT)) {
        "reference-verified", "reference_verified", "verified" -> copy.verificationReference
        "review-needed", "review_needed", "reviewneeded" -> copy.verificationReview
        "calculated", "calculated-and-cross-checked" -> copy.verificationCalculated
        else -> copy.verificationUnknown
    }

    fun coverageCopy(info: DatasetInfo?): Copy? {
        if (info == null) return null
        val start = parseIsoDate(info.coverageStart)
        val end = parseIsoDate(info.coverageEnd)
        return if (start != null && end != null) {
            Copy(
                native = "${copy.names.monthsNative[start.monthValue - 1]} ${start.dayOfMonth}, ${start.year} – " +
                    "${copy.names.monthsNative[end.monthValue - 1]} ${end.dayOfMonth}, ${end.year}",
                english = "${copy.names.monthsEnglish[start.monthValue - 1]} ${start.dayOfMonth}, ${start.year} – " +
                    "${copy.names.monthsEnglish[end.monthValue - 1]} ${end.dayOfMonth}, ${end.year}"
            )
        } else {
            Copy("${info.coverageStart} – ${info.coverageEnd}", "${info.coverageStart} – ${info.coverageEnd}")
        }
    }

    fun generatedCopy(info: DatasetInfo?): Copy? {
        if (info == null) return null
        val parsed = runCatching { OffsetDateTime.parse(info.generatedAt).toLocalDate() }
            .recoverCatching { LocalDate.parse(info.generatedAt.take(10)) }
            .getOrNull()
        return parsed?.let(::gregorianDateCopy) ?: Copy(info.generatedAt, info.generatedAt)
    }

    // -------------------------------------------------------------- a11y texts

    /** Full spoken description of a calendar cell; never a colour or a dot alone. */
    fun dayCellDescription(
        date: LocalDate,
        day: DayEntity?,
        festivals: List<FestivalEntity>,
        isToday: Boolean,
        isFavorite: Boolean = false
    ): String = buildString {
        append(text(gregorianDateCopy(date)))
        traditionalDateCopy(day)?.let {
            append(", ")
            append(text(it))
        }
        // gregorianDateCopy already starts with the weekday; do not repeat it.
        if (isToday) {
            append(", ")
            append(text(copy.navToday))
        }
        if (cellsShowNakshatra) {
            nakshatraCopy(day)?.let {
                append(", ")
                append(text(it))
            }
        }
        if (day?.tithiIndex == 15 || day?.tithiIndex == 30) {
            pairCopy(day.tithiNative, day.tithiEnglish)?.let {
                append(", ")
                append(text(it))
            }
        }
        if (day?.isHoliday == true) {
            append(", ")
            append(text(copy.publicHoliday))
        }
        if (isFavorite) {
            append(", ")
            append(text(copy.legendFavourite))
        }
        if (festivals.isNotEmpty()) {
            append(", ")
            append(festivals.joinToString(separator = ", ") { text(festivalName(it)) })
        }
    }

    // ------------------------------------------------------------------- share

    fun shareText(date: LocalDate, day: DayEntity?, festivals: List<FestivalEntity>): String =
        buildString {
            append(text(gregorianDateCopy(date)))
            traditionalDateCopy(day)?.let {
                append('\n')
                append(text(copy.traditionalDate))
                append(": ")
                append(text(it))
            }
            if (festivals.isNotEmpty()) {
                append('\n')
                append(text(copy.navFestivals))
                append(": ")
                append(festivals.joinToString(separator = ", ") { text(festivalName(it)) })
            }
            if (day?.isHoliday == true || festivals.any { it.isPublicHoliday }) {
                append('\n')
                append(text(copy.publicHoliday))
            }
            append('\n')
            append(text(copy.appTitle))
        }

    companion object {
        fun parseIsoDate(value: String): LocalDate? =
            runCatching { LocalDate.parse(value) }.getOrNull()

        private val sunTimeFormatter: DateTimeFormatter =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)

        /**
         * Formats a dataset sunrise/sunset ISO-8601 value (offset included) as a short
         * clock time. Returns null if the value is absent and the raw value if it is
         * unrecognised, so the UI never invents a time.
         */
        /** An event's time, written like sunrise and sunset. */
        fun clockTime(minuteOfDay: Int): String =
            java.time.LocalTime.of(minuteOfDay / 60, minuteOfDay % 60).format(sunTimeFormatter)

        fun sunTime(raw: String?): String? {
            val value = raw?.takeIf { it.isNotBlank() } ?: return null
            val time = runCatching { OffsetDateTime.parse(value).toLocalTime() }
                .recoverCatching { java.time.LocalTime.parse(value) }
                .getOrNull()
            return time?.format(sunTimeFormatter) ?: value
        }
    }
}

/** Panchang values for one day, already paired into bilingual copies. */
@Immutable
data class PanchangCopy(
    val tithi: Copy?,
    val paksha: Copy?,
    val nakshatra: Copy?,
    val isHoliday: Boolean,
    val dataStatus: String
) {
    val isEmpty: Boolean get() = tithi == null && paksha == null && nakshatra == null
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> {
    error("AppStrings is not provided; wrap the UI in IndiaCalendarApp()")
}
