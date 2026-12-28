package com.bharatcalendar.data.horoscope

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Ruling planet of a rashi. */
private enum class Graha(val malayalam: String, val gujarati: String) {
    SUN("സൂര്യൻ", "સૂર્ય"),
    MOON("ചന്ദ്രൻ", "ચંદ્ર"),
    MARS("ചൊവ്വ", "મંગળ"),
    MERCURY("ബുധൻ", "બુધ"),
    JUPITER("വ്യാഴം", "ગુરુ"),
    VENUS("ശുക്രൻ", "શુક્ર"),
    SATURN("ശനി", "શનિ")
}

/** The twelve rashis, in the order the API lists them. */
enum class RashiSign(
    val apiKey: String,
    val englishName: String,
    val malayalamName: String,
    val gujaratiName: String,
    /** The classical zodiac glyph for this rashi (♈ … ♓). */
    val glyph: String
) {
    ARIES("aries", "Aries", "മേടം", "મેષ", "♈\uFE0E"),
    TAURUS("taurus", "Taurus", "ഇടവം", "વૃષભ", "♉\uFE0E"),
    GEMINI("gemini", "Gemini", "മിഥുനം", "મિથુન", "♊\uFE0E"),
    CANCER("cancer", "Cancer", "കർക്കിടകം", "કર્ક", "♋\uFE0E"),
    LEO("leo", "Leo", "ചിങ്ങം", "સિંહ", "♌\uFE0E"),
    VIRGO("virgo", "Virgo", "കന്നി", "કન્યા", "♍\uFE0E"),
    LIBRA("libra", "Libra", "തുലാം", "તુલા", "♎\uFE0E"),
    SCORPIO("scorpio", "Scorpio", "വൃശ്ചികം", "વૃશ્ચિક", "♏\uFE0E"),
    SAGITTARIUS("sagittarius", "Sagittarius", "ധനു", "ધન", "♐\uFE0E"),
    CAPRICORN("capricorn", "Capricorn", "മകരം", "મકર", "♑\uFE0E"),
    AQUARIUS("aquarius", "Aquarius", "കുംഭം", "કુંભ", "♒\uFE0E"),
    PISCES("pisces", "Pisces", "മീനം", "મીન", "♓\uFE0E");

    fun nativeName(regionId: String): String =
        if (regionId == "gujarati") gujaratiName else malayalamName

    /** Heading line under the rashi name, e.g. "മേടം രാശി · അധിപൻ: ചൊവ്വ". */
    fun nativeRashiLine(language: String): String =
        if (language == "gu") {
            "$gujaratiName રાશિ · સ્વામી: ${lord.gujarati}"
        } else {
            "$malayalamName രാശി · അധിപൻ: ${lord.malayalam}"
        }

    private val lord: Graha
        get() = when (apiKey) {
            "aries", "scorpio" -> Graha.MARS
            "taurus", "libra" -> Graha.VENUS
            "gemini", "virgo" -> Graha.MERCURY
            "cancer" -> Graha.MOON
            "leo" -> Graha.SUN
            "sagittarius", "pisces" -> Graha.JUPITER
            else -> Graha.SATURN
        }

    companion object {
        fun fromApi(key: String?): RashiSign? = entries.firstOrNull { it.apiKey == key }
    }
}

enum class HoroscopePeriod(val apiKey: String) {
    DAILY("daily"),
    MONTHLY("monthly"),
    YEARLY("yearly");

    companion object {
        fun fromApi(key: String?): HoroscopePeriod? = entries.firstOrNull { it.apiKey == key }
    }
}

/** Why a horoscope could not be shown. Mapped to localized copy by the UI. */
enum class HoroscopeError {
    NETWORK,
    SERVER,
    NOT_READY,
    PARSE
}

/** Raw JSON shapes from https://kexhost.com/api/astro/ (English). */
@Serializable
data class HoroscopeRaw(
    val sign: String = "",
    val period: String = "",
    @SerialName("fetched_at_ist") val fetchedAtIst: String? = null,
    @SerialName("date_label") val dateLabel: String? = null,
    val rashi: String? = null,
    // daily
    val positive: String? = null,
    val negative: String? = null,
    val career: String? = null,
    val love: String? = null,
    val health: String? = null,
    val tarot: TarotRaw? = null,
    @SerialName("today_at_a_glance") val glance: GlanceRaw? = null,
    // monthly / yearly
    val sections: Map<String, String>? = null,
    val general: String? = null,
    val finance: String? = null,
    val family: String? = null,
    val advice: String? = null,
    val business: String? = null,
    val property: String? = null,
    val education: String? = null,
    val marriage: String? = null,
    val remedies: String? = null
)

@Serializable
data class TarotRaw(
    val card: String? = null,
    val body: String? = null,
    val career: String? = null,
    val love: String? = null,
    val health: String? = null
)

@Serializable
data class GlanceRaw(
    @SerialName("lucky_colour") val luckyColour: String? = null,
    @SerialName("lucky_number") val luckyNumber: Int? = null
)

/** One titled paragraph of the reading. [key] maps to a localized title in the UI. */
data class HoroscopeSection(val key: String, val body: String)

/** Normalized, display-ready content (English, or translated into the app language). */
data class HoroscopeContent(
    val sign: RashiSign,
    val period: HoroscopePeriod,
    val dateLabel: String,
    val rashiLine: String,
    val sections: List<HoroscopeSection>,
    val tarotCard: String? = null,
    val tarotBody: String? = null,
    val tarotCareer: String? = null,
    val tarotLove: String? = null,
    val tarotHealth: String? = null,
    val luckyColour: String? = null,
    val luckyNumber: Int? = null,
    val fetchedAtIst: String? = null,
    /** True when every translatable field is in the app language (or mode is English). */
    val translated: Boolean = false,
    /** True when some fields translated and at least one stayed in English. */
    val partialTranslation: Boolean = false,
    val fromCache: Boolean = false,
    /** True when the network failed and a previously cached reading is shown instead. */
    val offline: Boolean = false
)

/** Result of a fetch: the raw English payload plus whether it came from the local cache. */
data class HoroscopeFetch(
    val raw: HoroscopeRaw,
    val fromCache: Boolean,
    val offline: Boolean = false
)

/** Section keys in the order the API documents them. */
val DAILY_SECTION_KEYS = listOf("positive", "negative", "career", "love", "health")
val MONTHLY_SECTION_KEYS = listOf("general", "career", "finance", "love", "family", "health", "advice")
val YEARLY_SECTION_KEYS = listOf(
    "career", "finance", "business", "property", "education", "love", "marriage", "family", "health", "remedies"
)

fun HoroscopeRaw.toContent(
    translated: Boolean,
    fromCache: Boolean,
    offline: Boolean = false,
    partialTranslation: Boolean = false
): HoroscopeContent {
    val sign = RashiSign.fromApi(sign) ?: RashiSign.ARIES
    val period = HoroscopePeriod.fromApi(period) ?: HoroscopePeriod.DAILY
    val keys = when (period) {
        HoroscopePeriod.DAILY -> DAILY_SECTION_KEYS
        HoroscopePeriod.MONTHLY -> MONTHLY_SECTION_KEYS
        HoroscopePeriod.YEARLY -> YEARLY_SECTION_KEYS
    }
    val bodies: Map<String, String?> = when (period) {
        HoroscopePeriod.DAILY -> mapOf(
            "positive" to positive,
            "negative" to negative,
            "career" to career,
            "love" to love,
            "health" to health
        )
        else -> {
            val map = sections.orEmpty()
            keys.associateWith { key ->
                map[key] ?: when (key) {
                    "general" -> general
                    "career" -> career
                    "finance" -> finance
                    "love" -> love
                    "family" -> family
                    "health" -> health
                    "advice" -> advice
                    "business" -> business
                    "property" -> property
                    "education" -> education
                    "marriage" -> marriage
                    "remedies" -> remedies
                    else -> null
                }
            }
        }
    }
    return HoroscopeContent(
        sign = sign,
        period = period,
        dateLabel = dateLabel.orEmpty(),
        // The provider title-cases the preposition ("Ruled By Mars").
        rashiLine = rashi.orEmpty().replace("Ruled By", "Ruled by"),
        sections = keys.mapNotNull { key -> bodies[key]?.takeIf { it.isNotBlank() }?.let { HoroscopeSection(key, it) } },
        tarotCard = tarot?.card,
        tarotBody = tarot?.body,
        tarotCareer = tarot?.career,
        tarotLove = tarot?.love,
        tarotHealth = tarot?.health,
        luckyColour = glance?.luckyColour,
        luckyNumber = glance?.luckyNumber,
        fetchedAtIst = fetchedAtIst,
        translated = translated,
        partialTranslation = partialTranslation,
        fromCache = fromCache,
        offline = offline
    )
}
