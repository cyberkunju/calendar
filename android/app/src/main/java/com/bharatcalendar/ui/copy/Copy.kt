package com.bharatcalendar.ui.copy

import androidx.compose.runtime.Immutable

/**
 * One piece of interface copy in both languages.
 *
 * The UI never shows a hard-coded string: every label goes through an [AppCopy]
 * entry, which keeps Malayalam and Gujarati copy in one reviewable place without
 * splitting the app into resource files. Dynamic content (traditional month names,
 * festival names, tithi/nakshatra values) comes from the dataset and is never
 * translated or transliterated here.
 */
@Immutable
data class Copy(val native: String, val english: String)

/** Gregorian month and weekday names for the current script, plus English fallbacks. */
@Immutable
data class CalendarNames(
    val monthsNative: List<String>,
    val weekdaysNativeFull: List<String>,
    val weekdaysNativeShort: List<String>,
    val monthsEnglish: List<String> = englishMonths,
    val weekdaysEnglishFull: List<String> = englishWeekdaysFull,
    val weekdaysEnglishShort: List<String> = englishWeekdaysShort
) {
    init {
        require(monthsNative.size == 12) { "monthsNative must have 12 entries" }
        require(weekdaysNativeFull.size == 7) { "weekdaysNativeFull must have 7 entries" }
        require(weekdaysNativeShort.size == 7) { "weekdaysNativeShort must have 7 entries" }
    }

    companion object {
        val englishMonths = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val englishWeekdaysFull = listOf(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
        )
        val englishWeekdaysShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
}

/**
 * Typed catalogue of every string the interface can show.
 *
 * Two instances exist ([MalayalamCopy] and [GujaratiCopy]); the active language mode
 * decides whether the native text, the English text, or both are rendered.
 */
@Immutable
data class AppCopy(
    val regionId: String,
    val appTitle: Copy,
    val navCalendar: Copy,
    val navToday: Copy,
    val navFestivals: Copy,
    val settings: Copy,
    val back: Copy,
    val close: Copy,
    val previousMonth: Copy,
    val nextMonth: Copy,
    val previousYear: Copy,
    val nextYear: Copy,
    val chooseMonthYear: Copy,
    val monthPickerTitle: Copy,
    val yearLabel: Copy,
    val select: Copy,
    val cancel: Copy,
    val goToToday: Copy,
    val loadingCalendar: Copy,
    val retry: Copy,
    val dismiss: Copy,
    val dataUnavailable: Copy,
    val errorCalendarTitle: Copy,
    val errorCalendarBody: Copy,
    val errorTodayTitle: Copy,
    val errorFestivalsTitle: Copy,
    val noDataForMonth: Copy,
    val traditionalDate: Copy,
    val panchang: Copy,
    val tithi: Copy,
    val paksha: Copy,
    val nakshatra: Copy,
    val sunrise: Copy,
    val sunset: Copy,
    val sunriseSunsetSection: Copy,
    val rahukalam: Copy,
    val gulikakalam: Copy,
    val yamagandam: Copy,
    val atSunrise: Copy,
    val purnima: Copy,
    val amavasya: Copy,
    val specialObservances: Copy,
    val holidaysCount: Copy,
    val holidaysCountOne: Copy,
    val referenceLocation: Copy,
    val sunriseSunsetReference: Copy,
    val todayFestivals: Copy,
    val noFestivalToday: Copy,
    val noFestivalOnDay: Copy,
    val publicHoliday: Copy,
    val filterAll: Copy,
    val filterHolidays: Copy,
    val filterCultural: Copy,
    val filterNoResults: Copy,
    val searchFestivals: Copy,
    val clearSearch: Copy,
    val noSearchResults: Copy,
    val festivalsCount: Copy,
    val festivalsCountOne: Copy,
    val allYears: Copy,
    val monthInfoTitle: Copy,
    val monthInfoMarks: Copy,
    val monthInfoHowTo: Copy,
    val monthInfoData: Copy,
    val reviewNeededMonthNote: Copy,
    val tipTapDay: Copy,
    val tipSwipe: Copy,
    val tipMonthTitle: Copy,
    val noSpecialDays: Copy,
    val navHoroscope: Copy,
    val horoscopeTitle: Copy,
    val horoscopeDaily: Copy,
    val horoscopeMonthly: Copy,
    val horoscopeYearly: Copy,
    val horoscopeChooseSign: Copy,
    val horoscopeLoading: Copy,
    val horoscopeTranslating: Copy,
    val horoscopeErrorTitle: Copy,
    val horoscopeErrorBody: Copy,
    val horoscopeErrorServer: Copy,
    val horoscopeErrorNotReady: Copy,
    val horoscopeErrorParse: Copy,
    val horoscopeSource: Copy,
    val horoscopeSourceEnglish: Copy,
    val horoscopeOffline: Copy,
    val horoscopeLuckyColour: Copy,
    val horoscopeLuckyNumber: Copy,
    val horoscopeTarot: Copy,
    val horoscopeTarotCareer: Copy,
    val horoscopeTarotLove: Copy,
    val horoscopeTarotHealth: Copy,
    val horoscopePositive: Copy,
    val horoscopeNegative: Copy,
    val horoscopeCareer: Copy,
    val horoscopeLove: Copy,
    val horoscopeHealth: Copy,
    val horoscopeGeneral: Copy,
    val horoscopeFinance: Copy,
    val horoscopeFamily: Copy,
    val horoscopeAdvice: Copy,
    val horoscopeBusiness: Copy,
    val horoscopeProperty: Copy,
    val horoscopeEducation: Copy,
    val horoscopeMarriage: Copy,
    val horoscopeRemedies: Copy,
    val horoscopePartialTranslation: Copy,
    val horoscopeEnglishFallback: Copy,
    val openMonth: Copy,
    val openDayDetails: Copy,
    val viewMonth: Copy,
    val dayDetails: Copy,
    val addFavourite: Copy,
    val removeFavourite: Copy,
    val share: Copy,
    val shareWith: Copy,
    val legendFestival: Copy,
    val legendToday: Copy,
    val legendFestivalShort: Copy,
    val legendTodayShort: Copy,
    val legendHolidayShort: Copy,
    val languageSection: Copy,
    val languageNativeOption: Copy,
    val languageEnglishOption: Copy,
    val languageBilingualOption: Copy,
    val themeSection: Copy,
    val themeSystem: Copy,
    val themeLight: Copy,
    val themeDark: Copy,
    val textSizeSection: Copy,
    val textNormal: Copy,
    val textLarge: Copy,
    val textExtraLarge: Copy,
    val datasetSection: Copy,
    val datasetIdLabel: Copy,
    val verificationLabel: Copy,
    val coverageDatesLabel: Copy,
    val generatedLabel: Copy,
    val daysCount: Copy,
    val daysCountOne: Copy,
    val datasetContents: Copy,
    val unavailable: Copy,
    val loadingDataset: Copy,
    val aboutSection: Copy,
    val aboutCalculated: Copy,
    val aboutOffline: Copy,
    val aboutCoverage: Copy,
    val sourcesSection: Copy,
    val sourcesCount: Copy,
    val sourcesCountOne: Copy,
    val showSources: Copy,
    val hideSources: Copy,
    val editionLabel: Copy,
    val verificationCalculated: Copy,
    val verificationReference: Copy,
    val verificationReview: Copy,
    val verificationUnknown: Copy,
    val dataStatusVerified: Copy,
    val dataStatusCalculated: Copy,
    val dataStatusReview: Copy,
    val dayDataStatus: Copy,
    val panchangFootnote: Copy,
    val legendFavourite: Copy,
    val referenceCity: Copy,
    val saveError: Copy,
    val alternateDateNote: Copy,
    val confirmLocallyNote: Copy,
    val thisMonth: Copy,
    val fullDetails: Copy,
    val saveDay: Copy,
    val savedDay: Copy,
    val beginsInDays: Copy,
    val beginsTomorrow: Copy,
    val editionEnded: Copy,
    val openJanuary: Copy,
    val changeSign: Copy,
    val names: CalendarNames
)

/** Malayalam-first copy for the Malayalam flavour. */
val MalayalamCopy: AppCopy = AppCopy(
    regionId = "malayalam",
    appTitle = Copy("മലയാളം കലണ്ടർ 2027", "Malayalam Calendar 2027"),
    navCalendar = Copy("കലണ്ടർ", "Calendar"),
    navToday = Copy("ഇന്ന്", "Today"),
    navFestivals = Copy("ഉത്സവങ്ങൾ", "Festivals"),
    settings = Copy("ക്രമീകരണങ്ങൾ", "Settings"),
    back = Copy("തിരികെ", "Back"),
    close = Copy("അടയ്ക്കുക", "Close"),
    previousMonth = Copy("മുൻ മാസം", "Previous month"),
    nextMonth = Copy("അടുത്ത മാസം", "Next month"),
    previousYear = Copy("മുൻ വർഷം", "Previous year"),
    nextYear = Copy("അടുത്ത വർഷം", "Next year"),
    chooseMonthYear = Copy("മാസവും വർഷവും തിരഞ്ഞെടുക്കുക", "Choose month and year"),
    monthPickerTitle = Copy("മാസം തിരഞ്ഞെടുക്കുക", "Choose a month"),
    yearLabel = Copy("വർഷം", "Year"),
    select = Copy("തിരഞ്ഞെടുക്കുക", "Select"),
    cancel = Copy("റദ്ദാക്കുക", "Cancel"),
    goToToday = Copy("ഇന്നത്തേക്ക് പോകുക", "Go to today"),
    loadingCalendar = Copy("കലണ്ടർ ലോഡ് ചെയ്യുന്നു…", "Loading calendar…"),
    retry = Copy("വീണ്ടും ശ്രമിക്കുക", "Retry"),
    dismiss = Copy("അവഗണിക്കുക", "Dismiss"),
    dataUnavailable = Copy("ഡാറ്റ ലഭ്യമല്ല", "Data unavailable"),
    errorCalendarTitle = Copy("കലണ്ടർ ഡാറ്റ ലഭ്യമല്ല", "Calendar data unavailable"),
    errorCalendarBody = Copy(
        "ബണ്ടിൽ ചെയ്ത കലണ്ടർ ഡാറ്റ വായിക്കാനായില്ല. ആപ്പ് വീണ്ടും തുറക്കുമ്പോൾ വീണ്ടും ശ്രമിക്കും.",
        "The bundled calendar data could not be read. Reopening the app will try again."
    ),
    errorTodayTitle = Copy("ഇന്നത്തെ വിവരങ്ങൾ ലഭ്യമല്ല", "Today's details are unavailable"),
    errorFestivalsTitle = Copy("ഉത്സവങ്ങൾ ലഭ്യമല്ല", "Festivals are unavailable"),
    noDataForMonth = Copy(
        "ഈ മാസം ഉൾപ്പെടുത്തിയ ഡാറ്റയുടെ പരിധിക്ക് പുറത്താണ്",
        "This month is outside the bundled data range"
    ),
    traditionalDate = Copy("പരമ്പരാഗത തീയതി", "Traditional date"),
    panchang = Copy("പഞ്ചാംഗം", "Panchang"),
    tithi = Copy("തിഥി", "Tithi"),
    paksha = Copy("പക്ഷം", "Paksha"),
    nakshatra = Copy("നക്ഷത്രം", "Nakshatra"),
    sunrise = Copy("സൂര്യോദയം", "Sunrise"),
    sunset = Copy("സൂര്യാസ്തമയം", "Sunset"),
    sunriseSunsetSection = Copy("ഉദയാസ്തമയ സമയം", "Sunrise and sunset"),
    rahukalam = Copy("രാഹുകാലം", "Rahu Kalam"),
    gulikakalam = Copy("ഗുലികാകാലം", "Gulika Kalam"),
    yamagandam = Copy("യമഗണ്ഡകാലം", "Yamagandam"),
    atSunrise = Copy("തിഥി, പക്ഷം, നക്ഷത്രം — സൂര്യോദയ സമയത്ത്", "Tithi, paksha and nakshatra at sunrise"),
    purnima = Copy("പൗർണ്ണമി", "Purnima"),
    amavasya = Copy("അമാവാസി", "Amavasya"),
    specialObservances = Copy("പ്രധാന വിശേഷങ്ങൾ", "Special observances"),
    holidaysCount = Copy("%1\$d അവധികൾ", "%1\$d holidays"),
    holidaysCountOne = Copy("%1\$d അവധി", "%1\$d holiday"),
    referenceLocation = Copy("കണക്കാക്കിയ സ്ഥലം", "Reference location"),
    sunriseSunsetReference = Copy(
        "സൂര്യോദയവും സൂര്യാസ്തമയവും %1\$s അടിസ്ഥാനമാക്കി കണക്കാക്കിയതാണ് (IST)",
        "Sunrise and sunset are calculated for %1\$s (IST)"
    ),
    todayFestivals = Copy("ഇന്നത്തെ ഉത്സവങ്ങൾ", "Today's festivals"),
    noFestivalToday = Copy("ഇന്ന് പ്രത്യേക ഉത്സവമില്ല", "No festival today"),
    noFestivalOnDay = Copy("ഈ ദിവസം ഉത്സവമില്ല", "No festivals on this day"),
    publicHoliday = Copy("പൊതു അവധി", "Public holiday"),
    filterAll = Copy("എല്ലാം", "All"),
    filterHolidays = Copy("അവധികൾ", "Holidays"),
    filterCultural = Copy("സാംസ്കാരികം", "Cultural"),
    filterNoResults = Copy("ഈ വിഭാഗത്തിൽ ഉത്സവങ്ങളില്ല", "No festivals in this filter"),
    searchFestivals = Copy("ഉത്സവം തിരയുക", "Search festivals"),
    clearSearch = Copy("തിരയൽ മായ്ക്കുക", "Clear search"),
    noSearchResults = Copy("ഈ തിരയലിന് ഉത്സവങ്ങളില്ല", "No festivals match this search"),
    festivalsCount = Copy("%1\$d ഉത്സവങ്ങൾ", "%1\$d festivals"),
    festivalsCountOne = Copy("%1\$d ഉത്സവം", "%1\$d festival"),
    allYears = Copy("എല്ലാം", "All"),
    monthInfoTitle = Copy("ഈ മാസത്തെക്കുറിച്ച്", "About this month"),
    monthInfoMarks = Copy("അടയാളങ്ങൾ", "Marks"),
    monthInfoHowTo = Copy("ഉപയോഗിക്കുന്നത് എങ്ങനെ", "How to use"),
    monthInfoData = Copy("ഡാറ്റ", "Data"),
    reviewNeededMonthNote = Copy("ഈ മാസത്തിലെ %1\$d തീയതി(കൾ) ചില പഞ്ചാംഗങ്ങളിൽ വ്യത്യസ്തമാകാം", "%1\$d date(s) this month may differ in some calendars"),
    tipTapDay = Copy(
        "ദിവസത്തിൽ ടാപ്പ് ചെയ്താൽ പഞ്ചാംഗവും സമയങ്ങളും കാണാം.",
        "Tap a day to see its panchang and timings."
    ),
    tipSwipe = Copy(
        "മാസം മാറ്റാൻ ഇടത്തോട്ടോ വലത്തോട്ടോ സ്വൈപ്പ് ചെയ്യുക.",
        "Swipe left or right to change the month."
    ),
    tipMonthTitle = Copy(
        "ഏത് മാസത്തിലും പോകാൻ മാസത്തിന്റെ പേരിൽ ടാപ്പ് ചെയ്യുക.",
        "Tap the month title to jump to any month."
    ),
    noSpecialDays = Copy("ഈ മാസം പ്രത്യേക ദിവസങ്ങളില്ല", "No special days this month"),
    navHoroscope = Copy("ഭാവിഫലം", "Horoscope"),
    horoscopeTitle = Copy("ഭാവിഫലം", "Horoscope"),
    horoscopeDaily = Copy("ദിവസം", "Daily"),
    horoscopeMonthly = Copy("മാസം", "Monthly"),
    horoscopeYearly = Copy("വർഷം", "Yearly"),
    horoscopeChooseSign = Copy("രാശി തിരഞ്ഞെടുക്കുക", "Choose your rashi"),
    horoscopeLoading = Copy("ഫലം ലോഡ് ചെയ്യുന്നു…", "Loading horoscope…"),
    horoscopeTranslating = Copy("വിവർത്തനം ചെയ്യുന്നു…", "Translating…"),
    horoscopeErrorTitle = Copy("ഫലം ലഭ്യമല്ല", "Horoscope unavailable"),
    horoscopeErrorBody = Copy(
        "ഇന്റർനെറ്റ് കണക്ഷൻ പരിശോധിച്ച് വീണ്ടും ശ്രമിക്കുക.",
        "Check your internet connection and try again."
    ),
    horoscopeErrorServer = Copy(
        "ഭാവിഫല സേവനം താൽക്കാലികമായി ലഭ്യമല്ല. അൽപ്പസമയം കഴിഞ്ഞ് വീണ്ടും ശ്രമിക്കുക.",
        "The horoscope service is temporarily unavailable. Please try again shortly."
    ),
    horoscopeErrorNotReady = Copy(
        "ഇന്നത്തെ ഭാവിഫലം തയ്യാറായിക്കൊണ്ടിരിക്കുകയാണ്. അൽപ്പസമയം കഴിഞ്ഞ് വീണ്ടും ശ്രമിക്കുക.",
        "Today's horoscope is still being prepared. Please try again in a little while."
    ),
    horoscopeErrorParse = Copy(
        "ലഭിച്ച ഭാവിഫല വിവരം വായിക്കാനായില്ല. ദയവായി വീണ്ടും ശ്രമിക്കുക.",
        "The horoscope response could not be read. Please try again."
    ),
    horoscopeSource = Copy("kexhost.com · യന്ത്രവിവർത്തനം", "kexhost.com · machine translated"),
    horoscopeSourceEnglish = Copy("kexhost.com", "kexhost.com"),
    horoscopeOffline = Copy("ഓഫ്ലൈൻ പകർപ്പ്", "Offline copy"),
    horoscopeLuckyColour = Copy("ഭാഗ്യ നിറം", "Lucky colour"),
    horoscopeLuckyNumber = Copy("ഭാഗ്യ സംഖ്യ", "Lucky number"),
    horoscopeTarot = Copy("ടാരറ്റ് കാർഡ്", "Tarot card"),
    horoscopeTarotCareer = Copy("ജോലി", "Career"),
    horoscopeTarotLove = Copy("പ്രണയം", "Love"),
    horoscopeTarotHealth = Copy("ആരോഗ്യം", "Health"),
    horoscopePositive = Copy("ശുഭം", "Positive"),
    horoscopeNegative = Copy("അശുഭം", "Negative"),
    horoscopeCareer = Copy("ജോലിയും വ്യാപാരവും", "Career"),
    horoscopeLove = Copy("പ്രണയം", "Love"),
    horoscopeHealth = Copy("ആരോഗ്യം", "Health"),
    horoscopeGeneral = Copy("പൊതുവിവരം", "General"),
    horoscopeFinance = Copy("ധനകാര്യം", "Finance"),
    horoscopeFamily = Copy("കുടുംബം", "Family"),
    horoscopeAdvice = Copy("ഉപദേശം", "Advice"),
    horoscopeBusiness = Copy("വ്യാപാരം", "Business"),
    horoscopeProperty = Copy("വസ്തു", "Property"),
    horoscopeEducation = Copy("വിദ്യാഭ്യാസം", "Education"),
    horoscopeMarriage = Copy("വിവാഹം", "Marriage"),
    horoscopeRemedies = Copy("പരിഹാരങ്ങൾ", "Remedies"),
    horoscopePartialTranslation = Copy(
        "ചില ഭാഗങ്ങൾ വിവർത്തനം ചെയ്യാനായില്ല — അവ ഇംഗ്ലീഷിൽ കാണിക്കുന്നു",
        "Some sections could not be translated — shown in English"
    ),
    horoscopeEnglishFallback = Copy(
        "വിവർത്തനം ലഭ്യമല്ല — ഇംഗ്ലീഷിൽ കാണിക്കുന്നു",
        "Translation unavailable — showing English"
    ),
    openMonth = Copy("%1\$s കലണ്ടറിൽ തുറക്കുക", "Open %1\$s in the calendar"),
    openDayDetails = Copy("ദിവസ വിവരങ്ങൾ തുറക്കുക", "Open day details"),
    viewMonth = Copy("മാസം കാണുക", "View month"),
    dayDetails = Copy("ദിവസ വിവരങ്ങൾ", "Day details"),
    addFavourite = Copy("പ്രിയപ്പെട്ടതാക്കുക", "Add to favourites"),
    removeFavourite = Copy("പ്രിയപ്പെട്ടതിൽ നിന്ന് നീക്കുക", "Remove from favourites"),
    share = Copy("പങ്കിടുക", "Share"),
    shareWith = Copy("പങ്കിടാൻ തിരഞ്ഞെടുക്കുക", "Share with"),
    legendFestival = Copy("ഉത്സവമുള്ള ദിവസം", "Festival day"),
    legendToday = Copy("ഇന്നത്തെ ദിവസം", "Today"),
    legendFestivalShort = Copy("ഉത്സവം", "Festival"),
    legendTodayShort = Copy("ഇന്ന്", "Today"),
    legendHolidayShort = Copy("അവധി", "Holiday"),
    languageSection = Copy("ഭാഷ", "Language"),
    languageNativeOption = Copy("മലയാളം", "Malayalam"),
    languageEnglishOption = Copy("English", "English"),
    languageBilingualOption = Copy("മലയാളം + English", "Malayalam + English"),
    themeSection = Copy("രൂപം", "Theme"),
    themeSystem = Copy("സിസ്റ്റം അനുസരിച്ച്", "System default"),
    themeLight = Copy("വെളുത്ത രൂപം", "Light"),
    themeDark = Copy("ഇരുണ്ട രൂപം", "Dark"),
    textSizeSection = Copy("അക്ഷര വലുപ്പം", "Text size"),
    textNormal = Copy("സാധാരണ", "Normal"),
    textLarge = Copy("വലുത്", "Large"),
    textExtraLarge = Copy("വളരെ വലുത്", "Extra large"),
    datasetSection = Copy("കലണ്ടർ വിവരങ്ങൾ", "Calendar details"),
    datasetIdLabel = Copy("ഡാറ്റാസെറ്റ് ഐഡി", "Dataset ID"),
    verificationLabel = Copy("പരിശോധന", "Verification"),
    coverageDatesLabel = Copy("ലഭ്യമായ തീയതികൾ", "Available dates"),
    generatedLabel = Copy("തയ്യാറാക്കിയത്", "Generated"),
    daysCount = Copy("%1\$d ദിവസങ്ങൾ", "%1\$d days"),
    daysCountOne = Copy("%1\$d ദിവസം", "%1\$d day"),
    datasetContents = Copy("ഉള്ളടക്കം", "Contents"),
    unavailable = Copy("ലഭ്യമല്ല", "Unavailable"),
    loadingDataset = Copy("ഡാറ്റാസെറ്റ് വിവരങ്ങൾ ലോഡ് ചെയ്യുന്നു…", "Loading dataset information…"),
    aboutSection = Copy("ഈ കലണ്ടറിനെക്കുറിച്ച്", "About this calendar"),
    aboutCalculated = Copy(
        "തിഥി, പഞ്ചാംഗം, നക്ഷത്രം, സൂര്യോദയം, സൂര്യാസ്തമയം തുടങ്ങിയ മൂല്യങ്ങൾ ജ്യോതിശാസ്ത്ര കണക്കുകൂട്ടലുകളുടെ അടിസ്ഥാനത്തിൽ തയ്യാറാക്കിയതാണ്. പ്രാദേശിക പാരമ്പര്യങ്ങൾക്കനുസരിച്ച് ചെറിയ വ്യത്യാസങ്ങൾ ഉണ്ടായേക്കാം.",
        "Tithi, panchang, nakshatra, sunrise and sunset values are calculated from astronomical rules. Small differences from local tradition are possible."
    ),
    aboutOffline = Copy(
        "കലണ്ടർ, പഞ്ചാംഗം, ഉത്സവങ്ങൾ എന്നിവ പൂർണ്ണമായും ഓഫ്ലൈനായി പ്രവർത്തിക്കുന്നു; ലൊക്കേഷൻ അനുമതി ആവശ്യമില്ല. ഭാവിഫല വിഭാഗത്തിന് മാത്രമാണ് ഇന്റർനെറ്റ് ഉപയോഗിക്കുന്നത്.",
        "The calendar, panchang and festivals work fully offline with no location permission. Only the Horoscope tab uses the internet."
    ),
    aboutCoverage = Copy(
        "ഡാറ്റ 2026 മുതൽ 2028 വരെയുള്ള എല്ലാ ദിവസങ്ങളെയും ഉൾക്കൊള്ളുന്നു.",
        "The dataset covers every day from 2026 through 2028."
    ),
    sourcesSection = Copy("അവലംബങ്ങൾ", "Sources"),
    sourcesCount = Copy("%1\$d അവലംബങ്ങൾ", "%1\$d sources"),
    sourcesCountOne = Copy("%1\$d അവലംബം", "%1\$d source"),
    showSources = Copy("കാണിക്കുക", "Show"),
    hideSources = Copy("മറയ്ക്കുക", "Hide"),
    editionLabel = Copy(
        "ഓഫ്ലൈൻ കലണ്ടർ · ഭാവിഫലം ഓൺലൈനിൽ",
        "Offline calendar · Online horoscope"
    ),
    verificationCalculated = Copy("കണക്കാക്കിയതും പരിശോധിച്ചതും", "Calculated and cross-checked"),
    verificationReference = Copy("അവലംബങ്ങളുമായി പരിശോധിച്ചത്", "Reference verified"),
    verificationReview = Copy("തീയതി വ്യത്യാസപ്പെടാം", "Date may differ"),
    verificationUnknown = Copy("വിവരമില്ല", "Unknown"),
    dataStatusVerified = Copy("പരിശോധിച്ചത്", "Verified"),
    dataStatusCalculated = Copy("കണക്കാക്കിയത്", "Calculated"),
    dataStatusReview = Copy("തീയതി വ്യത്യാസപ്പെടാം", "Date may differ"),
    dayDataStatus = Copy("ഡാറ്റ നില: %1\$s", "Data status: %1\$s"),
    panchangFootnote = Copy(
        "പഞ്ചാംഗ മൂല്യങ്ങൾ ജ്യോതിശാസ്ത്ര കണക്കുകൂട്ടലുകളുടെ അടിസ്ഥാനത്തിൽ തയ്യാറാക്കിയതാണ്; സൂര്യോദയവും സൂര്യാസ്തമയവും %1\$s അടിസ്ഥാനമാക്കിയതാണ്.",
        "Panchang values are calculated from astronomical rules; sunrise and sunset are computed for %1\$s."
    ),
    legendFavourite = Copy("പ്രിയപ്പെട്ടത്", "Favourite"),
    referenceCity = Copy("തിരുവനന്തപുരം", "Thiruvananthapuram"),
    saveError = Copy(
        "മാറ്റം സേവ് ചെയ്യാനായില്ല. വീണ്ടും ശ്രമിക്കുക.",
        "Could not save your change. Please try again."
    ),
    alternateDateNote = Copy("ചില പഞ്ചാംഗങ്ങളിൽ തീയതി %1\$s ആണ്.", "Some calendars give %1\$s."),
    confirmLocallyNote = Copy(
        "പ്രാദേശികമായി തീയതി ഉറപ്പാക്കുക.",
        "Please confirm the date locally."
    ),
    thisMonth = Copy("ഈ മാസത്തെ വിശേഷങ്ങൾ", "This month"),
    fullDetails = Copy("വിവരങ്ങൾ", "Details"),
    saveDay = Copy("സേവ് ചെയ്യുക", "Save day"),
    savedDay = Copy("സേവ് ചെയ്തു", "Saved"),
    beginsInDays = Copy("2027 കലണ്ടർ തുടങ്ങാൻ %d ദിവസം", "The 2027 calendar begins in %d days"),
    beginsTomorrow = Copy("2027 കലണ്ടർ നാളെ തുടങ്ങും", "The 2027 calendar begins tomorrow"),
    editionEnded = Copy("2027 കലണ്ടർ അവസാനിച്ചു", "The 2027 calendar has ended"),
    openJanuary = Copy("ജനുവരി 2027 കാണുക", "See January 2027"),
    changeSign = Copy("രാശി മാറ്റുക", "Change sign"),
    names = CalendarNames(
        monthsNative = listOf(
            "ജനുവരി", "ഫെബ്രുവരി", "മാർച്ച്", "ഏപ്രിൽ", "മേയ്", "ജൂൺ",
            "ജൂലൈ", "ഓഗസ്റ്റ്", "സെപ്റ്റംബർ", "ഒക്ടോബർ", "നവംബർ", "ഡിസംബർ"
        ),
        weekdaysNativeFull = listOf(
            "തിങ്കളാഴ്ച", "ചൊവ്വാഴ്ച", "ബുധനാഴ്ച", "വ്യാഴാഴ്ച", "വെള്ളിയാഴ്ച", "ശനിയാഴ്ച", "ഞായറാഴ്ച"
        ),
        weekdaysNativeShort = listOf("തിങ്കൾ", "ചൊവ്വ", "ബുധൻ", "വ്യാഴം", "വെള്ളി", "ശനി", "ഞായർ")
    )
)

/** Gujarati-first copy for the Gujarati flavour. */
val GujaratiCopy: AppCopy = AppCopy(
    regionId = "gujarati",
    appTitle = Copy("ગુજરાતી કેલેન્ડર 2027", "Gujarati Calendar 2027"),
    navCalendar = Copy("કેલેન્ડર", "Calendar"),
    navToday = Copy("આજે", "Today"),
    navFestivals = Copy("તહેવારો", "Festivals"),
    settings = Copy("સેટિંગ્સ", "Settings"),
    back = Copy("પાછળ", "Back"),
    close = Copy("બંધ કરો", "Close"),
    previousMonth = Copy("પાછલો મહિનો", "Previous month"),
    nextMonth = Copy("આગલો મહિનો", "Next month"),
    previousYear = Copy("પાછલું વર્ષ", "Previous year"),
    nextYear = Copy("આગલું વર્ષ", "Next year"),
    chooseMonthYear = Copy("મહિનો અને વર્ષ પસંદ કરો", "Choose month and year"),
    monthPickerTitle = Copy("મહિનો પસંદ કરો", "Choose a month"),
    yearLabel = Copy("વર્ષ", "Year"),
    select = Copy("પસંદ કરો", "Select"),
    cancel = Copy("રદ કરો", "Cancel"),
    goToToday = Copy("આજ પર જાઓ", "Go to today"),
    loadingCalendar = Copy("કેલેન્ડર લોડ થઈ રહ્યું છે…", "Loading calendar…"),
    retry = Copy("ફરી પ્રયાસ કરો", "Retry"),
    dismiss = Copy("કાઢી નાખો", "Dismiss"),
    dataUnavailable = Copy("ડેટા ઉપલબ્ધ નથી", "Data unavailable"),
    errorCalendarTitle = Copy("કેલેન્ડર ડેટા ઉપલબ્ધ નથી", "Calendar data unavailable"),
    errorCalendarBody = Copy(
        "બંડલ કરેલો કેલેન્ડર ડેટા વાંચી શકાયો નથી. એપ ફરી ખોલવાથી ફરી પ્રયાસ થશે.",
        "The bundled calendar data could not be read. Reopening the app will try again."
    ),
    errorTodayTitle = Copy("આજની વિગતો ઉપલબ્ધ નથી", "Today's details are unavailable"),
    errorFestivalsTitle = Copy("તહેવારો ઉપલબ્ધ નથી", "Festivals are unavailable"),
    noDataForMonth = Copy(
        "આ મહિનો ઉપલબ્ધ ડેટાની શ્રેણીની બહાર છે",
        "This month is outside the bundled data range"
    ),
    traditionalDate = Copy("પરંપરાગત તારીખ", "Traditional date"),
    panchang = Copy("પંચાંગ", "Panchang"),
    tithi = Copy("તિથિ", "Tithi"),
    paksha = Copy("પક્ષ", "Paksha"),
    nakshatra = Copy("નક્ષત્ર", "Nakshatra"),
    sunrise = Copy("સૂર્યોદય", "Sunrise"),
    sunset = Copy("સૂર્યાસ્ત", "Sunset"),
    sunriseSunsetSection = Copy("સૂર્યોદય અને સૂર્યાસ્ત", "Sunrise and sunset"),
    rahukalam = Copy("રાહુકાળ", "Rahu Kalam"),
    gulikakalam = Copy("ગુલિક કાળ", "Gulika Kalam"),
    yamagandam = Copy("યમગંડ", "Yamagandam"),
    atSunrise = Copy("તિથિ, પક્ષ, નક્ષત્ર — સૂર્યોદય સમયે", "Tithi, paksha and nakshatra at sunrise"),
    purnima = Copy("પૂર્ણિમા", "Purnima"),
    amavasya = Copy("અમાસ", "Amavasya"),
    specialObservances = Copy("મુખ્ય વિશેષો", "Special observances"),
    holidaysCount = Copy("%1\$d રજાઓ", "%1\$d holidays"),
    holidaysCountOne = Copy("%1\$d રજા", "%1\$d holiday"),
    referenceLocation = Copy("ગણતરીનું સ્થળ", "Reference location"),
    sunriseSunsetReference = Copy(
        "સૂર્યોદય અને સૂર્યાસ્ત %1\$s ના આધારે ગણતરી કરેલા છે (IST)",
        "Sunrise and sunset are calculated for %1\$s (IST)"
    ),
    todayFestivals = Copy("આજના તહેવારો", "Today's festivals"),
    noFestivalToday = Copy("આજે કોઈ તહેવાર નથી", "No festival today"),
    noFestivalOnDay = Copy("આ દિવસે કોઈ તહેવાર નથી", "No festivals on this day"),
    publicHoliday = Copy("જાહેર રજા", "Public holiday"),
    filterAll = Copy("બધા", "All"),
    filterHolidays = Copy("રજાઓ", "Holidays"),
    filterCultural = Copy("સાંસ્કૃતિક", "Cultural"),
    filterNoResults = Copy("આ ફિલ્ટરમાં કોઈ તહેવાર નથી", "No festivals in this filter"),
    searchFestivals = Copy("તહેવારો શોધો", "Search festivals"),
    clearSearch = Copy("શોધ ચોખ્ખી કરો", "Clear search"),
    noSearchResults = Copy("આ શોધ માટે કોઈ તહેવાર મળ્યો નથી", "No festivals match this search"),
    festivalsCount = Copy("%1\$d તહેવારો", "%1\$d festivals"),
    festivalsCountOne = Copy("%1\$d તહેવાર", "%1\$d festival"),
    allYears = Copy("બધા", "All"),
    monthInfoTitle = Copy("આ મહિના વિશે", "About this month"),
    monthInfoMarks = Copy("ચિહ્નો", "Marks"),
    monthInfoHowTo = Copy("કેવી રીતે વાપરવું", "How to use"),
    monthInfoData = Copy("ડેટા", "Data"),
    reviewNeededMonthNote = Copy("આ મહિનાની %1\$d તારીખ(ઓ) કેટલાક પંચાંગોમાં જુદી હોઈ શકે", "%1\$d date(s) this month may differ in some calendars"),
    tipTapDay = Copy(
        "દિવસ પર ટૅપ કરો તો પંચાંગ અને સમય જોવા મળે.",
        "Tap a day to see its panchang and timings."
    ),
    tipSwipe = Copy(
        "મહિનો બદલવા ડાબે કે જમણે સ્વાઇપ કરો.",
        "Swipe left or right to change the month."
    ),
    tipMonthTitle = Copy(
        "કોઈપણ મહિનામાં જવા મહિનાના નામ પર ટૅપ કરો.",
        "Tap the month title to jump to any month."
    ),
    noSpecialDays = Copy("આ મહિને કોઈ ખાસ દિવસ નથી", "No special days this month"),
    navHoroscope = Copy("ભવિષ્યફળ", "Horoscope"),
    horoscopeTitle = Copy("ભવિષ્યફળ", "Horoscope"),
    horoscopeDaily = Copy("દૈનિક", "Daily"),
    horoscopeMonthly = Copy("માસિક", "Monthly"),
    horoscopeYearly = Copy("વાર્ષિક", "Yearly"),
    horoscopeChooseSign = Copy("રાશિ પસંદ કરો", "Choose your rashi"),
    horoscopeLoading = Copy("ફળ લોડ થઈ રહ્યું છે…", "Loading horoscope…"),
    horoscopeTranslating = Copy("અનુવાદ થઈ રહ્યો છે…", "Translating…"),
    horoscopeErrorTitle = Copy("ફળ ઉપલબ્ધ નથી", "Horoscope unavailable"),
    horoscopeErrorBody = Copy(
        "ઇન્ટરનેટ કનેક્શન તપાસો અને ફરી પ્રયાસ કરો.",
        "Check your internet connection and try again."
    ),
    horoscopeErrorServer = Copy(
        "ભવિષ્યફળ સેવા અસ્થાયી રૂપે ઉપલબ્ધ નથી. થોડા સમય પછી ફરી પ્રયાસ કરો.",
        "The horoscope service is temporarily unavailable. Please try again shortly."
    ),
    horoscopeErrorNotReady = Copy(
        "આજનું ભવિષ્યફળ હજી તૈયાર થઈ રહ્યું છે. થોડી વાર પછી ફરી પ્રયાસ કરો.",
        "Today's horoscope is still being prepared. Please try again in a little while."
    ),
    horoscopeErrorParse = Copy(
        "મળેલી ભવિષ્યફળ માહિતી વાંચી શકાઈ નથી. કૃપા કરીને ફરી પ્રયાસ કરો.",
        "The horoscope response could not be read. Please try again."
    ),
    horoscopeSource = Copy("kexhost.com · મશીન અનુવાદ", "kexhost.com · machine translated"),
    horoscopeSourceEnglish = Copy("kexhost.com", "kexhost.com"),
    horoscopeOffline = Copy("ઑફલાઇન નકલ", "Offline copy"),
    horoscopeLuckyColour = Copy("ભાગ્યનો રંગ", "Lucky colour"),
    horoscopeLuckyNumber = Copy("ભાગ્યનો અંક", "Lucky number"),
    horoscopeTarot = Copy("ટેરોટ કાર્ડ", "Tarot card"),
    horoscopeTarotCareer = Copy("કારકિર્દી", "Career"),
    horoscopeTarotLove = Copy("પ્રેમ", "Love"),
    horoscopeTarotHealth = Copy("આરોગ્ય", "Health"),
    horoscopePositive = Copy("શુભ", "Positive"),
    horoscopeNegative = Copy("અશુભ", "Negative"),
    horoscopeCareer = Copy("કારકિર્દી", "Career"),
    horoscopeLove = Copy("પ્રેમ", "Love"),
    horoscopeHealth = Copy("આરોગ્ય", "Health"),
    horoscopeGeneral = Copy("સામાન્ય", "General"),
    horoscopeFinance = Copy("નાણાકીય", "Finance"),
    horoscopeFamily = Copy("પરિવાર", "Family"),
    horoscopeAdvice = Copy("સલાહ", "Advice"),
    horoscopeBusiness = Copy("વ્યવસાય", "Business"),
    horoscopeProperty = Copy("મિલકત", "Property"),
    horoscopeEducation = Copy("શિક્ષણ", "Education"),
    horoscopeMarriage = Copy("લગ્ન", "Marriage"),
    horoscopeRemedies = Copy("ઉપાય", "Remedies"),
    horoscopePartialTranslation = Copy(
        "કેટલાક વિભાગોનો અનુવાદ થઈ શક્યો નથી — અંગ્રેજીમાં બતાવ્યા છે",
        "Some sections could not be translated — shown in English"
    ),
    horoscopeEnglishFallback = Copy(
        "અનુવાદ ઉપલબ્ધ નથી — અંગ્રેજીમાં બતાવે છે",
        "Translation unavailable — showing English"
    ),
    openMonth = Copy("%1\$s મહિનો કેલેન્ડરમાં ખોલો", "Open %1\$s in the calendar"),
    openDayDetails = Copy("દિવસની વિગતો ખોલો", "Open day details"),
    viewMonth = Copy("મહિનો જુઓ", "View month"),
    dayDetails = Copy("દિવસની વિગતો", "Day details"),
    addFavourite = Copy("મનપસંદમાં ઉમેરો", "Add to favourites"),
    removeFavourite = Copy("મનપસંદમાંથી દૂર કરો", "Remove from favourites"),
    share = Copy("શેર કરો", "Share"),
    shareWith = Copy("શેર કરવા માટે પસંદ કરો", "Share with"),
    legendFestival = Copy("તહેવારવાળો દિવસ", "Festival day"),
    legendToday = Copy("આજનો દિવસ", "Today"),
    legendFestivalShort = Copy("તહેવાર", "Festival"),
    legendTodayShort = Copy("આજે", "Today"),
    legendHolidayShort = Copy("રજા", "Holiday"),
    languageSection = Copy("ભાષા", "Language"),
    languageNativeOption = Copy("ગુજરાતી", "Gujarati"),
    languageEnglishOption = Copy("English", "English"),
    languageBilingualOption = Copy("ગુજરાતી + English", "Gujarati + English"),
    themeSection = Copy("થીમ", "Theme"),
    themeSystem = Copy("સિસ્ટમ મુજબ", "System default"),
    themeLight = Copy("લાઇટ", "Light"),
    themeDark = Copy("ડાર્ક", "Dark"),
    textSizeSection = Copy("અક્ષરનું કદ", "Text size"),
    textNormal = Copy("સામાન્ય", "Normal"),
    textLarge = Copy("મોટું", "Large"),
    textExtraLarge = Copy("ખૂબ મોટું", "Extra large"),
    datasetSection = Copy("કેલેન્ડરની વિગતો", "Calendar details"),
    datasetIdLabel = Copy("ડેટાસેટ ID", "Dataset ID"),
    verificationLabel = Copy("ચકાસણી", "Verification"),
    coverageDatesLabel = Copy("ઉપલબ્ધ તારીખો", "Available dates"),
    generatedLabel = Copy("તૈયાર કર્યું", "Generated"),
    daysCount = Copy("%1\$d દિવસો", "%1\$d days"),
    daysCountOne = Copy("%1\$d દિવસ", "%1\$d day"),
    datasetContents = Copy("સામગ્રી", "Contents"),
    unavailable = Copy("ઉપલબ્ધ નથી", "Unavailable"),
    loadingDataset = Copy("ડેટાસેટ માહિતી લોડ થઈ રહી છે…", "Loading dataset information…"),
    aboutSection = Copy("આ કેલેન્ડર વિશે", "About this calendar"),
    aboutCalculated = Copy(
        "તિથિ, પંચાંગ, નક્ષત્ર, સૂર્યોદય અને સૂર્યાસ્તની ગણતરી ખગોળશાસ્ત્રીય નિયમોના આધારે કરવામાં આવી છે. સ્થાનિક પરંપરા મુજબ નાના ફરક જણાઈ શકે છે.",
        "Tithi, panchang, nakshatra, sunrise and sunset values are calculated from astronomical rules. Small differences from local tradition are possible."
    ),
    aboutOffline = Copy(
        "કેલેન્ડર, પંચાંગ અને તહેવારો સંપૂર્ણપણે ઑફલાઇન કામ કરે છે અને લોકેશન પરવાનગી જરૂરી નથી. માત્ર ભવિષ્યફળ વિભાગ ઇન્ટરનેટનો ઉપયોગ કરે છે.",
        "The calendar, panchang and festivals work fully offline with no location permission. Only the Horoscope tab uses the internet."
    ),
    aboutCoverage = Copy(
        "ડેટા 2026 થી 2028 સુધીના દરેક દિવસને આવરે છે.",
        "The dataset covers every day from 2026 through 2028."
    ),
    sourcesSection = Copy("સંદર્ભ સ્ત્રોતો", "Sources"),
    sourcesCount = Copy("%1\$d સ્ત્રોતો", "%1\$d sources"),
    sourcesCountOne = Copy("%1\$d સ્ત્રોત", "%1\$d source"),
    showSources = Copy("બતાવો", "Show"),
    hideSources = Copy("છુપાવો", "Hide"),
    editionLabel = Copy(
        "ઑફલાઇન કેલેન્ડર · ઑનલાઇન ભવિષ્યફળ",
        "Offline calendar · Online horoscope"
    ),
    verificationCalculated = Copy("ગણતરી કરેલ અને ચકાસાયેલ", "Calculated and cross-checked"),
    verificationReference = Copy("સંદર્ભ સાથે ચકાસાયેલ", "Reference verified"),
    verificationReview = Copy("તારીખમાં ફેર હોઈ શકે", "Date may differ"),
    verificationUnknown = Copy("અજ્ઞાત", "Unknown"),
    dataStatusVerified = Copy("ચકાસાયેલ", "Verified"),
    dataStatusCalculated = Copy("ગણતરી કરેલ", "Calculated"),
    dataStatusReview = Copy("તારીખમાં ફેર હોઈ શકે", "Date may differ"),
    dayDataStatus = Copy("ડેટા સ્થિતિ: %1\$s", "Data status: %1\$s"),
    panchangFootnote = Copy(
        "પંચાંગ મૂલ્યો ખગોળશાસ્ત્રીય ગણતરીના આધારે તૈયાર કરેલા છે; સૂર્યોદય અને સૂર્યાસ્ત %1\$s ના આધારે ગણતરી કરેલા છે.",
        "Panchang values are calculated from astronomical rules; sunrise and sunset are computed for %1\$s."
    ),
    legendFavourite = Copy("મનપસંદ", "Favourite"),
    referenceCity = Copy("અમદાવાદ", "Ahmedabad"),
    saveError = Copy(
        "ફેરફાર સાચવી શકાયો નથી. ફરી પ્રયાસ કરો.",
        "Could not save your change. Please try again."
    ),
    alternateDateNote = Copy("કેટલાક પંચાંગોમાં તારીખ %1\$s છે.", "Some calendars give %1\$s."),
    confirmLocallyNote = Copy(
        "સ્થાનિક રીતે તારીખની ખાતરી કરો.",
        "Please confirm the date locally."
    ),
    thisMonth = Copy("આ મહિનાના ખાસ દિવસો", "This month"),
    fullDetails = Copy("વિગતો", "Details"),
    saveDay = Copy("સાચવો", "Save day"),
    savedDay = Copy("સાચવ્યું", "Saved"),
    beginsInDays = Copy("2027 કેલેન્ડર શરૂ થવામાં %d દિવસ બાકી", "The 2027 calendar begins in %d days"),
    beginsTomorrow = Copy("2027 કેલેન્ડર આવતીકાલે શરૂ થશે", "The 2027 calendar begins tomorrow"),
    editionEnded = Copy("2027 કેલેન્ડર પૂરું થયું", "The 2027 calendar has ended"),
    openJanuary = Copy("જાન્યુઆરી 2027 જુઓ", "See January 2027"),
    changeSign = Copy("રાશિ બદલો", "Change sign"),
    names = CalendarNames(
        monthsNative = listOf(
            "જાન્યુઆરી", "ફેબ્રુઆરી", "માર્ચ", "એપ્રિલ", "મે", "જૂન",
            "જુલાઈ", "ઓગસ્ટ", "સપ્ટેમ્બર", "ઓક્ટોબર", "નવેમ્બર", "ડિસેમ્બર"
        ),
        weekdaysNativeFull = listOf(
            "સોમવાર", "મંગળવાર", "બુધવાર", "ગુરુવાર", "શુક્રવાર", "શનિવાર", "રવિવાર"
        ),
        weekdaysNativeShort = listOf("સોમ", "મંગળ", "બુધ", "ગુરુ", "શુક્ર", "શનિ", "રવિ")
    )
)

/** Picks the copy catalogue for a region id, falling back to the UI locale. */
fun appCopyFor(regionId: String, uiLocale: String = ""): AppCopy = when {
    regionId.equals("gujarati", ignoreCase = true) -> GujaratiCopy
    regionId.equals("malayalam", ignoreCase = true) -> MalayalamCopy
    uiLocale.equals("gu", ignoreCase = true) -> GujaratiCopy
    else -> MalayalamCopy
}
