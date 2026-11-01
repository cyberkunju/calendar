"""Native-script calendars: month, nakshatra, tithi and paksha names.

Sources for the name tables (recorded in the dataset source registry):

* Malayalam month and nakshatra names: Malayalam calendar tradition as listed in
  ``drik-malayalam-calendar-2027`` and ``wikipedia-malayalam-calendar``.
* Gujarati month, paksha and tithi names: Gujarati panchang usage as printed in
  ``drik-gujarati-calendar-2027`` / ``prokerala-gu-2027-10`` (Gujarati calendars
  print ``Aso Sud Padvo`` / ``Kartak Vad Amas`` style dates, which is why the
  tithi table below uses the colloquial Gujarati names rather than the Sanskrit
  ordinals).
* Lunar month names are the classical amanta names (Chaitra ... Phalguna); the
  Gujarati calendar starts its year at Kartak.

Native orthography is believed correct but has **not** been signed off by a native
reviewer (see ``content/reference/research-summary.md`` §6.6); this is recorded in
each dataset's ``sources`` / manifest notes rather than silently assumed.
"""

from __future__ import annotations

from dataclasses import dataclass

# --------------------------------------------------------------------------- #
# Zodiac signs (0 = Mesha / Aries)
# --------------------------------------------------------------------------- #

SIGN_ENGLISH = (
    "Mesha",
    "Vrishabha",
    "Mithuna",
    "Karkata",
    "Simha",
    "Kanya",
    "Tula",
    "Vrischika",
    "Dhanu",
    "Makara",
    "Kumbha",
    "Meena",
)


# --------------------------------------------------------------------------- #
# Malayalam (Kollavarsham) solar calendar
# --------------------------------------------------------------------------- #


@dataclass(frozen=True)
class MonthName:
    native: str
    english: str
    sign_index: int  # sidereal zodiac sign that defines the month


#: Malayalam months in regional order: Chingam (1) ... Karkidakam (12).
MALAYALAM_MONTHS: tuple[MonthName, ...] = (
    MonthName("ചിങ്ങം", "Chingam", 4),  # Simha
    MonthName("കന്നി", "Kanni", 5),  # Kanya
    MonthName("തുലാം", "Thulam", 6),  # Tula
    MonthName("വൃശ്ചികം", "Vrischikam", 7),  # Vrischika
    MonthName("ധനു", "Dhanu", 8),  # Dhanu
    MonthName("മകരം", "Makaram", 9),  # Makara
    MonthName("കുംഭം", "Kumbham", 10),  # Kumbha
    MonthName("മീനം", "Meenam", 11),  # Meena
    MonthName("മേടം", "Medam", 0),  # Mesha
    MonthName("ഇടവം", "Itavam (Edavam)", 1),  # Vrishabha
    MonthName("മിഥുനം", "Mithunam", 2),  # Mithuna
    MonthName("കർക്കിടകം", "Karkidakam", 3),  # Karkata
)

#: sign index -> Malayalam month index (1-based)
MALAYALAM_MONTH_BY_SIGN = {m.sign_index: i + 1 for i, m in enumerate(MALAYALAM_MONTHS)}


MALAYALAM_NAKSHATRAS: tuple[tuple[str, str], ...] = (
    ("അശ്വതി", "Aswathi"),
    ("ഭരണി", "Bharani"),
    ("കാർത്തിക", "Karthika"),
    ("രോഹിണി", "Rohini"),
    ("മകയിരം", "Makayiram"),
    ("തിരുവാതിര", "Thiruvathira"),
    ("പുനർതം", "Punartham"),
    ("പൂയം", "Pooyam"),
    ("ആയില്യം", "Ayilyam"),
    ("മകം", "Makam"),
    ("പൂരം", "Pooram"),
    ("ഉത്രം", "Uthram"),
    ("അത്തം", "Atham"),
    ("ചിത്തിര", "Chithira"),
    ("ചോതി", "Chodhi"),
    ("വിശാഖം", "Vishakam"),
    ("അനിഴം", "Anizham"),
    ("തൃക്കേട്ട", "Thrikketta"),
    ("മൂലം", "Moolam"),
    ("പൂരാടം", "Pooradam"),
    ("ഉത്രാടം", "Uthradam"),
    ("തിരുവോണം", "Thiruvonam"),
    ("അവിട്ടം", "Avittam"),
    ("ചതയം", "Chathayam"),
    ("പൂരുരുട്ടാതി", "Pooruruttathi"),
    ("ഉത്തൃട്ടാതി", "Uthrittathi"),
    ("രേവതി", "Revathi"),
)

MALAYALAM_TITHIS: tuple[str, ...] = (
    "പ്രതിപദം",
    "ദ്വിതീയ",
    "തൃതീയ",
    "ചതുർത്ഥി",
    "പഞ്ചമി",
    "ഷഷ്ഠി",
    "സപ്തമി",
    "അഷ്ടമി",
    "നവമി",
    "ദശമി",
    "ഏകാദശി",
    "ദ്വാദശി",
    "ത്രയോദശി",
    "ചതുർദശി",
    "പൗർണ്ണമി",
)
MALAYALAM_TITHI_AMAVASYA = "അമാവാസി"
MALAYALAM_PAKSHA_SHAKULA = "ശുക്ലപക്ഷം"
MALAYALAM_PAKSHA_KRISHNA = "കൃഷ്ണപക്ഷം"

MALAYALAM_NUMBERS = "൦൧൨൩൪൫൬൭൮൯"


# --------------------------------------------------------------------------- #
# Gujarati (Vikram Samvat, amanta) calendar
# --------------------------------------------------------------------------- #


@dataclass(frozen=True)
class LunarMonthName:
    native: str
    english: str
    classical: str  # amanta (Chaitra-first) name


#: Gujarati months in Gujarati regional order: Kartak (1) ... Aso (12).
GUJARATI_MONTHS: tuple[LunarMonthName, ...] = (
    LunarMonthName("કારતક", "Kartak", "Kartika"),
    LunarMonthName("માગશર", "Magshar", "Margashirsha"),
    LunarMonthName("પોષ", "Posh", "Pausha"),
    LunarMonthName("મહા", "Maha", "Magha"),
    LunarMonthName("ફાગણ", "Fagan", "Phalguna"),
    LunarMonthName("ચૈત્ર", "Chaitra", "Chaitra"),
    LunarMonthName("વૈશાખ", "Vaishakh", "Vaishakha"),
    LunarMonthName("જેઠ", "Jeth", "Jyeshtha"),
    LunarMonthName("અષાઢ", "Ashadh", "Ashadha"),
    LunarMonthName("શ્રાવણ", "Shravan", "Shravana"),
    LunarMonthName("ભાદરવો", "Bhadarvo", "Bhadrapada"),
    LunarMonthName("આસો", "Aso", "Ashwina"),
)

#: Classical amanta month order (Chaitra = 0 ... Phalguna = 11).  The amanta
#: month name is fixed by the sidereal solar sign occupied by the Sun at the
#: new moon that opens the month.
CLASSICAL_MONTHS: tuple[str, ...] = (
    "Chaitra",
    "Vaishakha",
    "Jyeshtha",
    "Ashadha",
    "Shravana",
    "Bhadrapada",
    "Ashwina",
    "Kartika",
    "Margashirsha",
    "Pausha",
    "Magha",
    "Phalguna",
)

#: Sidereal sign index that the Sun occupies when a classical amanta month
#: begins: Chaitra starts at the new moon with the Sun in Meena (11), and each
#: following month advances one sign.
CLASSICAL_MONTH_SIGN = {i: (11 + i) % 12 for i in range(12)}

#: classical amanta name -> Gujarati regional month index (1-based)
GUJARATI_MONTH_INDEX_BY_CLASSICAL = {
    name.classical: i + 1 for i, name in enumerate(GUJARATI_MONTHS)
}

GUJARATI_NAKSHATRAS: tuple[tuple[str, str], ...] = (
    ("અશ્વિની", "Ashwini"),
    ("ભરણી", "Bharani"),
    ("કૃત્તિકા", "Krittika"),
    ("રોહિણી", "Rohini"),
    ("મૃગશીર્ષ", "Mrigashira"),
    ("આર્દ્રા", "Ardra"),
    ("પુનર્વસુ", "Punarvasu"),
    ("પુષ્ય", "Pushya"),
    ("આશ્લેષા", "Ashlesha"),
    ("મઘા", "Magha"),
    ("પૂર્વા ફાલ્ગુની", "Purva Phalguni"),
    ("ઉત્તરા ફાલ્ગુની", "Uttara Phalguni"),
    ("હસ્ત", "Hasta"),
    ("ચિત્રા", "Chitra"),
    ("સ્વાતિ", "Swati"),
    ("વિશાખા", "Vishakha"),
    ("અનુરાધા", "Anuradha"),
    ("જ્યેષ્ઠા", "Jyeshtha"),
    ("મૂળ", "Mula"),
    ("પૂર્વાષાઢા", "Purva Ashadha"),
    ("ઉત્તરાષાઢા", "Uttara Ashadha"),
    ("શ્રવણ", "Shravana"),
    ("ધનિષ્ઠા", "Dhanishta"),
    ("શતભિષા", "Shatabhisha"),
    ("પૂર્વા ભાદ્રપદા", "Purva Bhadrapada"),
    ("ઉત્તરા ભાદ્રપદા", "Uttara Bhadrapada"),
    ("રેવતી", "Revati"),
)

#: Gujarati tithi display names, Shukla paksha (Sud), 1..15.
GUJARATI_TITHIS_SUD: tuple[tuple[str, str], ...] = (
    ("પડવો", "Padvo"),
    ("બીજ", "Bij"),
    ("ત્રીજ", "Trij"),
    ("ચોથ", "Choth"),
    ("પાંચમ", "Pancham"),
    ("છઠ", "Chhath"),
    ("સાતમ", "Satam"),
    ("આઠમ", "Aatham"),
    ("નોમ", "Nom"),
    ("દશમ", "Dasham"),
    ("અગિયારસ", "Agiyaras"),
    ("બારસ", "Baras"),
    ("તેરસ", "Teras"),
    ("ચૌદસ", "Chaudas"),
    ("પૂનમ", "Punam"),
)

#: Gujarati tithi display names, Krishna paksha (Vad), 1..15 (15 = Amas).
GUJARATI_TITHIS_VAD: tuple[tuple[str, str], ...] = (
    ("પડવો", "Padvo"),
    ("બીજ", "Bij"),
    ("ત્રીજ", "Trij"),
    ("ચોથ", "Choth"),
    ("પાંચમ", "Pancham"),
    ("છઠ", "Chhath"),
    ("સાતમ", "Satam"),
    ("આઠમ", "Aatham"),
    ("નોમ", "Nom"),
    ("દશમ", "Dasham"),
    ("અગિયારસ", "Agiyaras"),
    ("બારસ", "Baras"),
    ("તેરસ", "Teras"),
    ("ચૌદસ", "Chaudas"),
    ("અમાસ", "Amas"),
)

GUJARATI_PAKSHA_SUD = "સુદ"
GUJARATI_PAKSHA_VAD = "વદ"

GUJARATI_DIGITS = "૦૧૨૩૪૫૬૭૮૯"


def gujarati_number(value: int) -> str:
    """Render an integer with Gujarati digits (used in native date labels)."""
    return "".join(GUJARATI_DIGITS[int(ch)] for ch in str(value))


def malayalam_number(value: int) -> str:
    """Kerala calendars print years and day numbers in ASCII digits."""
    return str(value)


def tithi_display_names(region: str, tithi_index: int) -> tuple[str, str, str, str]:
    """Return ``(paksha_native, paksha_english, tithi_native, tithi_english)``.

    ``tithi_index`` is 1..30 (1..15 Shukla, 16..30 Krishna).
    """
    if not 1 <= tithi_index <= 30:  # pragma: no cover - defensive
        raise ValueError(f"tithi index out of range: {tithi_index}")
    shukla = tithi_index <= 15
    within = tithi_index if shukla else tithi_index - 15
    if region == "malayalam":
        paksha_native = MALAYALAM_PAKSHA_SHAKULA if shukla else MALAYALAM_PAKSHA_KRISHNA
        paksha_english = "Shukla" if shukla else "Krishna"
        if shukla:
            tithi_native = MALAYALAM_TITHIS[within - 1]
        elif within == 15:
            tithi_native = MALAYALAM_TITHI_AMAVASYA
        else:
            tithi_native = MALAYALAM_TITHIS[within - 1]
        tithi_english = (
            "Purnima"
            if shukla and within == 15
            else "Amavasya"
            if (not shukla) and within == 15
            else {
                1: "Pratipada",
                2: "Dwitiya",
                3: "Tritiya",
                4: "Chaturthi",
                5: "Panchami",
                6: "Shashthi",
                7: "Saptami",
                8: "Ashtami",
                9: "Navami",
                10: "Dashami",
                11: "Ekadashi",
                12: "Dwadashi",
                13: "Trayodashi",
                14: "Chaturdashi",
            }[within]
        )
        return paksha_native, paksha_english, tithi_native, tithi_english

    if region == "gujarati":
        paksha_native = GUJARATI_PAKSHA_SUD if shukla else GUJARATI_PAKSHA_VAD
        paksha_english = "Shukla" if shukla else "Krishna"
        table = GUJARATI_TITHIS_SUD if shukla else GUJARATI_TITHIS_VAD
        tithi_native, tithi_english = table[within - 1]
        return paksha_native, paksha_english, tithi_native, tithi_english

    raise ValueError(f"unknown region: {region}")  # pragma: no cover


def nakshatra_names(region: str, nakshatra_index: int) -> tuple[str, str]:
    if not 1 <= nakshatra_index <= 27:  # pragma: no cover - defensive
        raise ValueError(f"nakshatra index out of range: {nakshatra_index}")
    table = MALAYALAM_NAKSHATRAS if region == "malayalam" else GUJARATI_NAKSHATRAS
    return table[nakshatra_index - 1]
