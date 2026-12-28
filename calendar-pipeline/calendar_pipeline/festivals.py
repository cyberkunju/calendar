"""Festival rules for the Malayalam and Gujarati 2026-2028 datasets.

Two layers:

1. **Rule engine (all years).**  Each festival has a stable ``key``, a rule id and
   a generator that derives its date(s) from the astronomical/calendrical context
   (:class:`calendar_pipeline.context.CalendarContext`).  Muhurta criteria were
   calibrated against the 2027 cross-checked references (see
   ``calendar-pipeline/tools/calibrate_festival_rules.py`` for the audit table).
2. **Reference authority (2027 only).**  The researches reference CSVs in
   ``content/reference`` are authoritative for 2027: their dates, names,
   verification status and sources are copied verbatim into the 2027 festival
   records.  The rule engine still computes 2027 dates so that any disagreement
   is reported as a validation finding instead of being silently reconciled.

Outside 2027 every festival is ``calculated`` (or ``review-needed`` where the
underlying convention is itself disputed, e.g. Chingam 1 / Vishu / Kerala
Deepavali / Gujarat Dussehra), because no festival reference exists for 2026 or
2028.  Nothing is invented: festivals whose rule cannot be stated precisely are
omitted for those years and listed in the validation report (currently only
Kerala *Ashtami Rohini*).

3. **Official holiday lists (2026 and 2027).**  Where a Gujarat or Kerala
   government list differs from layers 1 and 2, the row in
   ``content/reference/official-holiday-overrides.csv`` is applied on top.  The
   same file records the other date for disputed rows.
"""

from __future__ import annotations

import re
from dataclasses import dataclass, replace
from datetime import date, timedelta
from typing import Callable

from .config import GUJARATI, MALAYALAM, RegionConfig
from .context import CalendarContext, ReferenceFestival
from .lunar import easter_sunday, islamic_observance

# --------------------------------------------------------------------------- #
# Data types
# --------------------------------------------------------------------------- #

Generator = Callable[[CalendarContext, int], "list[date]"]

#: Reference epoch for ``epochDay`` (java.time.LocalDate.toEpochDay()).
JAVA_EPOCH = date(1970, 1, 1)


def epoch_day(day: date) -> int:
    return (day - JAVA_EPOCH).days


def slugify(text: str) -> str:
    text = text.lower()
    text = text.replace("(", " ").replace(")", " ").replace("/", " ")
    text = re.sub(r"[^a-z0-9]+", "-", text)
    return text.strip("-")


@dataclass(frozen=True)
class FestivalRule:
    key: str
    name_native: str
    name_english: str
    category: str
    is_public_holiday: bool
    rule_id: str
    source_id: str
    generator: Generator
    #: status used for years without an external reference
    status_other_years: str = "calculated"
    #: include in years without an external reference
    include_in_other_years: bool = True
    #: keep this entry even if the 2027 reference CSV omits it (statutory dates)
    statutory: bool = False
    description_native: str | None = None
    description_english: str | None = None
    notes: str | None = None
    #: date under the other observed convention; published as ``altDate`` when a
    #: review-needed row's date differs from it
    alternate: Generator | None = None


@dataclass(frozen=True)
class FestivalInstance:
    day: date
    key: str
    name_native: str
    name_english: str
    category: str
    is_public_holiday: bool
    rule_id: str
    source_id: str
    verification_status: str
    description_native: str | None = None
    description_english: str | None = None
    notes: str | None = None
    alt_date: date | None = None

    @property
    def year(self) -> int:
        return self.day.year


@dataclass(frozen=True)
class Finding:
    code: str
    severity: str  # "error" | "warning" | "info"
    message: str


# --------------------------------------------------------------------------- #
# Search helpers
# --------------------------------------------------------------------------- #


def _first_day_with_sunrise_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    """First day whose sunrise tithi is ``tithi_index``.

    When a tithi is *kshaya* (it touches no sunrise) the strict test finds nothing;
    the traditional calendar then observes it on the day it does touch, so a
    daytime-presence fallback is applied.  The fallback only runs when the strict
    search is empty, which keeps the 2027 calibration intact.
    """
    for day in days:
        if ctx.panchanga.tithi_at_sunrise(day) == tithi_index:
            return day
    for day in days:
        if ctx.panchanga.tithi_present(
            tithi_index, ctx.panchanga.sunrise(day), ctx.panchanga.sunset(day)
        ):
            return day
    return None


def _first_day_with_midday_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    for day in days:
        if ctx.panchanga.tithi_at(ctx.panchanga.midday(day)) == tithi_index:
            return day
    return None


def _first_day_with_aparahna_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    for day in days:
        if ctx.panchanga.tithi_at(ctx.panchanga.aparahna(day)) == tithi_index:
            return day
    return None


def _first_day_with_nishita_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    for day in days:
        if ctx.panchanga.tithi_at(ctx.panchanga.nishita(day)) == tithi_index:
            return day
    return None


def _first_day_with_madhyahna_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    """Day on which ``tithi_index`` holds at midday (Ram Navami, Ganesh Chaturthi).

    Falls back to any part of *madhyahna*, the middle fifth of daylight, and then
    to the sunrise rule.  Sunrise alone is a day late whenever the tithi begins in
    the morning and ends before the next sunrise is past (Ganesh Chaturthi
    2026-09-14, Ram Navami 2026-03-26 and 2028-04-03).
    """
    day = _first_day_with_midday_tithi(ctx, days, tithi_index)
    if day is not None:
        return day
    for day in days:
        if ctx.panchanga.tithi_present(
            tithi_index,
            ctx.panchanga.daylight_fraction_time(day, 0.4),
            ctx.panchanga.daylight_fraction_time(day, 0.6),
        ):
            return day
    return _first_day_with_sunrise_tithi(ctx, days, tithi_index)


def _day_with_amavasya_at_pradosh(ctx: CalendarContext, days: list[date]) -> date | None:
    for day in days:
        start, end = ctx.panchanga.pradosh_window(day)
        if ctx.panchanga.tithi_present(30, start, end):
            return day
    return None


def _day_with_last_sunrise_nakshatra(
    ctx: CalendarContext, days: list[date], nakshatra_index: int
) -> date | None:
    found = None
    for day in days:
        if ctx.panchanga.nakshatra_at_sunrise(day) == nakshatra_index:
            found = day
    return found


def _single_required(value: date | None, what: str, year: int) -> list[date]:
    if value is None:  # pragma: no cover - defensive
        raise RuntimeError(f"could not locate {what} in {year}")
    return [value]


# --------------------------------------------------------------------------- #
# Generators: Malayalam
# --------------------------------------------------------------------------- #


def _ml_month_start_factory(month_index: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        return [ctx.malayalam.month_start(month_index, year).start_day]

    return generate


def _gen_makaravilakku(ctx: CalendarContext, year: int) -> list[date]:
    # The sankranti day, which is not always Makaram 1 (2026: 14 vs 15 January).
    return [_makar_sankranti_day(ctx, year)]


def _gen_vishu(ctx: CalendarContext, year: int) -> list[date]:
    # Vishukkani is seen at the first sunrise after the Mesha sankranti.  That is
    # Medam 2 when the Sun moves after sunrise but before the month-start cutoff
    # (2026-04-15, matching Kerala's 2026 holiday list).
    instant = _ingress_instant(ctx, 0, year)
    day = instant.date()
    if instant >= ctx.panchanga.sunrise(day):
        day += timedelta(days=1)
    return [day]


def _alt_vishu(ctx: CalendarContext, year: int) -> list[date]:
    return [_sankranti_day(ctx, 0, year)]  # sunset cutoff, as the IMD list uses


def _alt_chingam(ctx: CalendarContext, year: int) -> list[date]:
    return [_sankranti_day(ctx, 4, year)]  # sunset cutoff, IMD rule A


def _alt_deepavali_kerala(ctx: CalendarContext, year: int) -> list[date]:
    window = ctx.classical_month_days("Ashwina", year)[-5:]
    day = _day_with_amavasya_at_pradosh(ctx, window)  # Lakshmi Puja day
    return _single_required(day, "Lakshmi Puja", year)


def _gen_onam(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(1, year)  # Chingam
    day = _day_with_last_sunrise_nakshatra(ctx, days, 22)  # Shravana = Thiruvonam
    return _single_required(day, "Thiruvonam", year)


def _gen_first_onam(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(1, year)
    day = _day_with_last_sunrise_nakshatra(ctx, days, 21)  # Uttara Ashadha = Uthradam
    return _single_required(day, "First Onam", year)


def _gen_karkidaka_vavu(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(12, year)  # Karkidakam
    day = _first_day_with_sunrise_tithi(ctx, days, 30)
    return _single_required(day, "Karkidaka Vavu", year)


def _gen_shivaratri(ctx: CalendarContext, year: int) -> list[date]:
    # Maha Shivaratri is the Magha Krishna Chaturdashi; in amanta reckoning it is
    # always inside the Magha month, so no padding is applied (padding would pick
    # up the previous month's masik Shivaratri Chaturdashi).
    days = ctx.classical_month_days("Magha", year)
    day = _first_day_with_nishita_tithi(ctx, days, 29)  # Krishna Chaturdashi
    return _single_required(day, "Maha Shivaratri", year)


def _gen_janmashtami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Shravana", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 23)  # Krishna Ashtami at sunrise
    return _single_required(day, "Krishna Janmashtami", year)


def _gen_vinayaka(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Bhadrapada", year)
    day = _first_day_with_madhyahna_tithi(ctx, days, 4)
    return _single_required(day, "Vinayaka Chaturthi", year)


def _gen_mahanavami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Ashwina", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 9)
    return _single_required(day, "Mahanavami", year)


def _gen_vijayadashami_kerala(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Ashwina", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 10)
    return _single_required(day, "Vijayadashami", year)


def _gen_deepavali_kerala(ctx: CalendarContext, year: int) -> list[date]:
    # Kerala observes Naraka Chaturdashi: the Krishna Chaturdashi at the end of the
    # Ashwina amanta month (the purnimanta "Kartika" Krishna Chaturdashi).
    days = ctx.classical_month_days("Ashwina", year)
    window = days[-5:]
    day = _first_day_with_sunrise_tithi(ctx, window, 29)
    if day is None:  # pragma: no cover - defensive fallback
        day = days[-2]
    return [day]


def _gen_guruvayur_ekadasi(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.malayalam_month_days(4, year)  # Vrischikam
    day = _first_day_with_sunrise_tithi(ctx, days, 11)
    return _single_required(day, "Guruvayur Ekadasi", year)


def _gen_mandala_pooja(ctx: CalendarContext, year: int) -> list[date]:
    start = ctx.malayalam.month_start(4, year).start_day  # Vrischikam 1
    return [start + timedelta(days=40)]


def _fixed_date_factory(month: int, day: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        return [date(year, month, day)]

    return generate


def _gen_good_friday(ctx: CalendarContext, year: int) -> list[date]:
    return [easter_sunday(year) - timedelta(days=2)]


def _gen_easter(ctx: CalendarContext, year: int) -> list[date]:
    return [easter_sunday(year)]


def _islamic_factory(hijri_month: int, hijri_day: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        return [islamic_observance(hijri_month, hijri_day, year)]

    return generate


# --------------------------------------------------------------------------- #
# Generators: Gujarati
# --------------------------------------------------------------------------- #


def _ingress_instant(ctx: CalendarContext, sign_index: int, year: int):
    for ingress in ctx.ingresses.ingresses:
        if ingress.sign_index == sign_index and ingress.instant.year == year:
            return ingress.instant
    raise RuntimeError(f"no ingress into sign {sign_index} in {year}")  # pragma: no cover


def _sankranti_day(ctx: CalendarContext, sign_index: int, year: int) -> date:
    """Ingress day, or the next day when the ingress is after sunset."""
    instant = _ingress_instant(ctx, sign_index, year)
    day = instant.date()
    if instant >= ctx.panchanga.sunset(day):
        return day + timedelta(days=1)
    return day


def _makar_sankranti_day(ctx: CalendarContext, year: int) -> date:
    """Makara sankranti observance: Uttarayan and Makaravilakku."""
    return _sankranti_day(ctx, 9, year)


def _gen_uttarayan(ctx: CalendarContext, year: int) -> list[date]:
    return [_makar_sankranti_day(ctx, year)]


def _gen_vasi_uttarayan(ctx: CalendarContext, year: int) -> list[date]:
    return [_makar_sankranti_day(ctx, year) + timedelta(days=1)]


def _gen_vasant_panchami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Magha", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 5)
    return _single_required(day, "Vasant Panchami", year)


def _gen_holika_dahan(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Phalguna", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 15)  # Purnima
    return _single_required(day, "Holika Dahan", year)


def _gen_holi(ctx: CalendarContext, year: int) -> list[date]:
    return [day + timedelta(days=1) for day in _gen_holika_dahan(ctx, year)]


def _gen_ram_navami(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Chaitra", year)
    day = _first_day_with_madhyahna_tithi(ctx, days, 9)
    return _single_required(day, "Ram Navami", year)


def _gen_chaitra_navratri(ctx: CalendarContext, year: int) -> list[date]:
    # Day 1 of the month, so Navratri can never fall on an Amas-dated day of the
    # previous month (2028: 27 March, not 26).
    return [ctx.classical_month("Chaitra", year).start_day]


def _gen_rakhi(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Shravana", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 15)  # Purnima
    return _single_required(day, "Raksha Bandhan", year)


def _gen_ganesh_chaturthi(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Bhadrapada", year)
    day = _first_day_with_madhyahna_tithi(ctx, days, 4)
    return _single_required(day, "Ganesh Chaturthi", year)


def _gen_navratri(ctx: CalendarContext, year: int) -> list[date]:
    return [ctx.classical_month("Ashwina", year).start_day]


def _gen_durga_ashtami(ctx: CalendarContext, year: int) -> list[date]:
    start = _gen_navratri(ctx, year)[0]
    window = [start + timedelta(days=i) for i in range(5, 10)]
    day = _first_day_with_sunrise_tithi(ctx, window, 8)
    return _single_required(day, "Durga Ashtami", year)


def _gen_dussehra(ctx: CalendarContext, year: int) -> list[date]:
    start = _gen_navratri(ctx, year)[0]
    window = [start + timedelta(days=i) for i in range(8, 12)]
    day = _first_day_with_aparahna_tithi(ctx, window, 10)
    return _single_required(day, "Dussehra", year)


def _alt_dussehra(ctx: CalendarContext, year: int) -> list[date]:
    days = ctx.classical_month_days("Ashwina", year)
    day = _first_day_with_sunrise_tithi(ctx, days, 10)
    return _single_required(day, "sunrise Dashami", year)


def _gen_bestu_varas(ctx: CalendarContext, year: int) -> list[date]:
    return [_kartak_start(ctx, year)]


def _kartak_start(ctx: CalendarContext, year: int) -> date:
    for start in ctx.gujarati.month_starts:
        if start.month_index == 1 and not start.is_adhika and start.start_day.year == year:
            return start.start_day
    raise RuntimeError(f"no Kartak month start in {year}")  # pragma: no cover


def _gen_diwali(ctx: CalendarContext, year: int) -> list[date]:
    """Diwali = the day whose pradosh window contains Kartika Amavasya.

    Not simply "the day before Kartak 1": when the new moon falls during the
    daytime (2026-11-09 12:32 IST, 2028-10-18 08:26 IST) Amavasya is current at
    the previous evening's pradosh and the next sunset is already Shukla
    Pratipada.  Drik, Prokerala and the Gujarat holiday lists put Diwali on that
    pradosh day (2026-11-08, 2028-10-17); 2027 coincides because the new moon is
    after sunset (19:06 IST).
    """
    start = _kartak_start(ctx, year)
    window = [start - timedelta(days=i) for i in range(4, -1, -1)]
    day = _day_with_amavasya_at_pradosh(ctx, window)
    return _single_required(day, "Diwali", year)


def _gen_bhai_beej(ctx: CalendarContext, year: int) -> list[date]:
    return [_kartak_start(ctx, year) + timedelta(days=1)]


def _gen_labh_pancham(ctx: CalendarContext, year: int) -> list[date]:
    start = _kartak_start(ctx, year)
    window = [start + timedelta(days=i) for i in range(0, 8)]
    day = _first_day_with_sunrise_tithi(ctx, window, 5)
    return _single_required(day, "Labh Pancham", year)


def _gen_dev_diwali(ctx: CalendarContext, year: int) -> list[date]:
    start = _kartak_start(ctx, year)
    window = [start + timedelta(days=i) for i in range(8, 20)]
    day = _first_day_with_midday_tithi(ctx, window, 15)
    return _single_required(day, "Dev Diwali", year)


def _first_day_with_pradosh_tithi(
    ctx: CalendarContext, days: list[date], tithi_index: int
) -> date | None:
    """First day on which ``tithi_index`` is current at any time in pradosh."""
    for day in days:
        start, end = ctx.panchanga.pradosh_window(day)
        if ctx.panchanga.tithi_present(tithi_index, start, end):
            return day
    return None


def _gen_pre_diwali_tithi(tithi_index: int):
    def generate(ctx: CalendarContext, year: int) -> list[date]:
        diwali = _gen_diwali(ctx, year)[0]
        window = [diwali - timedelta(days=i) for i in range(5, -1, -1)]
        # Vagh Baras / Dhanteras / Kali Chaudas are observed on the day whose
        # *pradosh* contains Krishna Dwadashi / Trayodashi / Chaturdashi.  Sunrise
        # tithi is one day early whenever the tithi begins during the day (e.g.
        # Dhanteras 2026-11-06, 2028-10-15).
        day = _first_day_with_pradosh_tithi(ctx, window, tithi_index)
        return _single_required(day, f"pre-Diwali tithi {tithi_index}", year)

    return generate


# --------------------------------------------------------------------------- #
# Rule tables
# --------------------------------------------------------------------------- #


def malayalam_rules() -> list[FestivalRule]:
    return [
        FestivalRule(
            key="chingam-1",
            name_native="ചിങ്ങം 1",
            name_english="Chingam 1 (Malayalam New Year)",
            category="cultural",
            is_public_holiday=False,
            rule_id="ML-SANKRANTI-MONTH-START",
            source_id="drik-malayalam-calendar-2027",
            generator=_ml_month_start_factory(1),
            status_other_years="review-needed",
            alternate=_alt_chingam,
            description_english="The first day of the Malayalam New Year, at the start of the month of Chingam.",
            description_native="ചിങ്ങമാസം തുടങ്ങുന്ന ദിവസം; മലയാള പുതുവർഷാരംഭം.",
            notes=(
                "CONFLICT A-01 / A-03: Month-start cutoff convention (rule C at 0.6 of "
                "daylight vs IMD rule A sunset cutoff) can shift Chingam 1 by 1 day; "
                "native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="makaravilakku",
            name_native="മകരവിളക്ക്",
            name_english="Makaravilakku",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-MAKARA-SANKRANTI",
            source_id="imd-rp-1948se-en",
            generator=_gen_makaravilakku,
            description_english="The Makaravilakku festival at Sabarimala, held for Makara Sankranti.",
            description_native="മകരസംക്രാന്തിയോടനുബന്ധിച്ച് ശബരിമലയിൽ നടക്കുന്ന ഉത്സവം.",
        ),
        FestivalRule(
            key="vishu",
            name_native="വിഷു",
            name_english="Vishu",
            category="religious",
            is_public_holiday=True,
            rule_id="ML-VISHU",
            source_id="drik-vishu-2027",
            generator=_gen_vishu,
            status_other_years="review-needed",
            alternate=_alt_vishu,
            description_english="Kerala's traditional new year, when the Sun enters Medam. The day begins with the sight of the Vishukkani.",
            description_native="സൂര്യൻ മേടം രാശിയിൽ കടക്കുന്നതോടെ ആഘോഷിക്കുന്ന കേരളത്തിന്റെ പരമ്പരാഗത പുതുവർഷം. വിഷുക്കണി കണ്ടാണ് ദിവസം തുടങ്ങുന്നത്.",
            notes=(
                "CONFLICT A-02: Transit-day observance (IMD festival list convention) "
                "vs Medam 1 solar month-start convention can differ by 1 day; "
                "native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="first-onam",
            name_native="ഉത്രാടം ഓണം",
            name_english="First Onam (Uthradam)",
            category="cultural",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-09",
            generator=_gen_first_onam,
            description_english="Uthradam, the first day of Onam, when homes get ready for Thiruvonam.",
            description_native="ഉത്രാടം നാൾ; തിരുവോണത്തിനായി വീടുകൾ ഒരുങ്ങുന്ന ഒന്നാം ഓണം.",
        ),
        FestivalRule(
            key="thiruvonam-onam",
            name_native="തിരുവോണം",
            name_english="Thiruvonam (Onam)",
            category="cultural",
            is_public_holiday=True,
            rule_id="ML-ONAM-THIRUVONAM",
            source_id="drik-onam-2027",
            generator=_gen_onam,
            description_english="The main day of Onam, Kerala's harvest festival, with flower carpets and the Onam feast.",
            description_native="കേരളത്തിന്റെ വിളവെടുപ്പ് ഉത്സവമായ ഓണത്തിന്റെ പ്രധാന ദിവസം; പൂക്കളവും ഓണസദ്യയും ഒരുക്കുന്നു.",
        ),
        FestivalRule(
            key="karkidaka-vavu",
            name_native="കർക്കിടക വാവ്",
            name_english="Karkidaka Vavu",
            category="religious",
            is_public_holiday=True,
            rule_id="ML-KARKIDAKA-VAVU",
            source_id="prokerala-ml-2027-08",
            generator=_gen_karkidaka_vavu,
            description_english="The new moon day in Karkidakam, when people make offerings for their ancestors.",
            description_native="പിതൃക്കൾക്കായി ബലിതർപ്പണം നടത്തുന്ന കർക്കിടകത്തിലെ അമാവാസി ദിവസം.",
        ),
        FestivalRule(
            key="ashtami-rohini-kerala-sri-krishna-jayanthi",
            name_native="അഷ്ടമി രോഹിണി",
            name_english="Ashtami Rohini (Kerala Sri Krishna Jayanthi)",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-NAKSHATRA-SUNRISE",
            source_id="drik-malayalam-calendar-2027",
            generator=lambda ctx, year: [],
            include_in_other_years=False,
            description_english="Lord Krishna's birthday as Kerala celebrates it, known as Ashtami Rohini.",
            description_native="കേരളത്തിൽ അഷ്ടമി രോഹിണിയായി ആഘോഷിക്കുന്ന ശ്രീകൃഷ്ണ ജയന്തി.",
        ),
        FestivalRule(
            key="krishna-janmashtami",
            name_native="കൃഷ്ണ ജന്മാഷ്ടമി",
            name_english="Krishna Janmashtami",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-08",
            generator=_gen_janmashtami,
            description_english="Lord Krishna's birthday by the lunar calendar, on the eighth day of the waning moon.",
            description_native="ചാന്ദ്രമാസ കണക്കനുസരിച്ചുള്ള ശ്രീകൃഷ്ണ ജയന്തി; കൃഷ്ണപക്ഷ അഷ്ടമി.",
        ),
        FestivalRule(
            key="kerala-vinayaka-chaturthi",
            name_native="വിനായക ചതുർത്ഥി",
            name_english="Kerala Vinayaka Chaturthi",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-malayalam-calendar-2027",
            generator=_gen_vinayaka,
            description_english="Lord Ganesha's birthday, on the fourth day of the waxing moon.",
            description_native="ഗണപതിയുടെ ജന്മദിനം; ശുക്ലപക്ഷ ചതുർഥി നാളിൽ ആഘോഷിക്കുന്നു.",
        ),
        FestivalRule(
            key="mahanavami",
            name_native="മഹാനവമി",
            name_english="Mahanavami",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-10",
            generator=_gen_mahanavami,
            description_english="The ninth day of Navaratri, when books and tools are placed for worship.",
            description_native="നവരാത്രിയുടെ ഒമ്പതാം നാൾ; പുസ്തകങ്ങളും പണിയായുധങ്ങളും പൂജയ്ക്ക് വെക്കുന്നു.",
        ),
        FestivalRule(
            key="vijayadashami-vidyarambham",
            name_native="വിജയദശമി",
            name_english="Vijayadashami (Vidyarambham)",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-10",
            generator=_gen_vijayadashami_kerala,
            description_english="The day young children are first taught to write letters (Vidyarambham).",
            description_native="കുഞ്ഞുങ്ങളെ എഴുത്തിനിരുത്തുന്ന വിദ്യാരംഭ ദിവസം.",
        ),
        FestivalRule(
            key="deepavali-kerala",
            name_native="ദീപാവലി",
            name_english="Deepavali (Kerala)",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="prokerala-ml-2027-10",
            generator=_gen_deepavali_kerala,
            status_other_years="review-needed",
            alternate=_alt_deepavali_kerala,
            description_english="The festival of lights, remembering Lord Krishna's victory over the demon Narakasura.",
            description_native="നരകാസുരനെതിരെ ശ്രീകൃഷ്ണൻ നേടിയ വിജയം ഓർക്കുന്ന ദീപങ്ങളുടെ ഉത്സവം.",
            notes=(
                "CONFLICT A-04: Kerala Naraka Chaturdashi vs Lakshmi Puja day can "
                "differ by 1 day across calendars; native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="maha-shivaratri",
            name_native="മഹാശിവരാത്രി",
            name_english="Maha Shivaratri",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_shivaratri,
            description_english="A night dedicated to Lord Shiva, marked by fasting and staying awake.",
            description_native="ശിവഭക്തർ വ്രതമെടുത്ത് രാത്രി ഉറക്കമൊഴിയുന്ന ദിവസം.",
        ),
        FestivalRule(
            key="good-friday",
            name_native="ദുഃഖവെള്ളി",
            name_english="Good Friday",
            category="religious",
            is_public_holiday=True,
            rule_id="EASTER-COMPUTATIO",
            source_id="imd-rp-1948se-en",
            generator=_gen_good_friday,
            status_other_years="calculated",
            description_english="Christians remember the crucifixion of Jesus.",
            description_native="യേശുക്രിസ്തുവിന്റെ കുരിശുമരണം അനുസ്മരിക്കുന്ന ദിവസം.",
        ),
        FestivalRule(
            key="easter-sunday",
            name_native="ഈസ്റ്റർ",
            name_english="Easter Sunday",
            category="religious",
            is_public_holiday=True,
            rule_id="EASTER-COMPUTATIO",
            source_id="imd-rp-1948se-en",
            generator=_gen_easter,
            status_other_years="calculated",
            description_english="Christians celebrate the resurrection of Jesus.",
            description_native="യേശുക്രിസ്തുവിന്റെ ഉയിർത്തെഴുന്നേൽപ്പ് ആഘോഷിക്കുന്ന ദിവസം.",
        ),
        FestivalRule(
            key="id-ul-fitr",
            name_native="ഈദുൽ ഫിത്ർ",
            name_english="Id-ul-Fitr",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="imd-rp-1948se-en",
            generator=_islamic_factory(10, 1),
            description_english="The festival marking the end of the Ramadan fast. The date depends on the sighting of the moon.",
            description_native="റമസാൻ വ്രതത്തിന്റെ സമാപനമായി ആഘോഷിക്കുന്ന പെരുന്നാൾ. ചന്ദ്രപ്പിറവി കാണുന്നതനുസരിച്ച് തീയതി മാറാം.",
        ),
        FestivalRule(
            key="bakrid-id-ul-adha",
            name_native="ബക്റീദ്",
            name_english="Bakrid (Id-ul-Adha)",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="prokerala-ml-2027-05",
            generator=_islamic_factory(12, 10),
            description_english="The Festival of Sacrifice. The date depends on the sighting of the moon.",
            description_native="ത്യാഗത്തിന്റെ സ്മരണ പുതുക്കുന്ന ബലിപെരുന്നാൾ. ചന്ദ്രപ്പിറവി കാണുന്നതനുസരിച്ച് തീയതി മാറാം.",
        ),
        FestivalRule(
            key="milad-un-nabi",
            name_native="നബിദിനം",
            name_english="Milad-un-Nabi",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="calendarlabs-kerala-2027",
            generator=_islamic_factory(3, 12),
            description_english="The birthday of Prophet Muhammad. The date depends on the sighting of the moon.",
            description_native="പ്രവാചകൻ മുഹമ്മദ് നബിയുടെ ജന്മദിനം. ചന്ദ്രപ്പിറവി കാണുന്നതനുസരിച്ച് തീയതി മാറാം.",
        ),
        FestivalRule(
            key="guruvayur-ekadasi",
            name_native="ഗുരുവായൂർ ഏകാദശി",
            name_english="Guruvayur Ekadasi",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-EKADASI-SUNRISE",
            source_id="drik-malayalam-calendar-2027",
            generator=_gen_guruvayur_ekadasi,
            description_english="The most important Ekadasi at the Guruvayur temple, in the month of Vrischikam.",
            description_native="ഗുരുവായൂർ ക്ഷേത്രത്തിലെ ഏറ്റവും പ്രധാനപ്പെട്ട ഏകാദശി; വൃശ്ചികമാസത്തിൽ.",
        ),
        FestivalRule(
            key="mandala-pooja",
            name_native="മണ്ഡല പൂജ",
            name_english="Mandala Pooja",
            category="religious",
            is_public_holiday=False,
            rule_id="ML-MANDALA-POOJA",
            source_id="prokerala-ml-2027-12",
            generator=_gen_mandala_pooja,
            description_english="The Sabarimala worship that closes the 41-day Mandalam season.",
            description_native="41 ദിവസത്തെ മണ്ഡലകാലത്തിന്റെ സമാപനമായി ശബരിമലയിൽ നടക്കുന്ന പൂജ.",
        ),
        FestivalRule(
            key="republic-day",
            name_native="റിപ്പബ്ലിക് ദിനം",
            name_english="Republic Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(1, 26),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="independence-day",
            name_native="സ്വാതന്ത്ര്യ ദിനം",
            name_english="Independence Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(8, 15),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="gandhi-jayanti",
            name_native="ഗാന്ധി ജയന്തി",
            name_english="Gandhi Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(10, 2),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="ambedkar-jayanti",
            name_native="അംബേദ്കർ ജയന്തി",
            name_english="Ambedkar Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(4, 14),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="may-day",
            name_native="മേയ് ദിനം",
            name_english="May Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="calendarlabs-kerala-2027",
            generator=_fixed_date_factory(5, 1),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="christmas",
            name_native="ക്രിസ്മസ്",
            name_english="Christmas",
            category="religious",
            is_public_holiday=True,
            rule_id="FIXED-DATE",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(12, 25),
            status_other_years="calculated",
            statutory=True,
        ),
    ]


def gujarati_rules() -> list[FestivalRule]:
    return [
        FestivalRule(
            key="uttarayan-makar-sankranti",
            name_native="ઉત્તરાયણ",
            name_english="Uttarayan (Makar Sankranti)",
            category="cultural",
            is_public_holiday=True,
            rule_id="GUJ-UTTARAYAN",
            source_id="drik-makar-sankranti-2027",
            generator=_gen_uttarayan,
            description_english="Marks the Sun moving into Makar (Capricorn). Gujarat celebrates by flying kites.",
            description_native="સૂર્યના મકર રાશિમાં પ્રવેશનો તહેવાર. ગુજરાતમાં પતંગ ચગાવીને ઊજવાય છે.",
        ),
        FestivalRule(
            key="vasi-uttarayan",
            name_native="વસી ઉત્તરાયણ",
            name_english="Vasi Uttarayan",
            category="cultural",
            is_public_holiday=False,
            rule_id="GUJ-UTTARAYAN",
            source_id="prokerala-gu-2027-01",
            generator=_gen_vasi_uttarayan,
            description_english="The day after Uttarayan, when the kite flying goes on.",
            description_native="ઉત્તરાયણનો બીજો દિવસ. પતંગબાજી આ દિવસે પણ ચાલુ રહે છે.",
        ),
        FestivalRule(
            key="vasant-panchami",
            name_native="વસંત પંચમી",
            name_english="Vasant Panchami",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_vasant_panchami,
            description_english="Welcomes spring. Goddess Saraswati is worshipped.",
            description_native="વસંત ઋતુને આવકારવાનો દિવસ. આ દિવસે સરસ્વતી માતાની પૂજા થાય છે.",
        ),
        FestivalRule(
            key="maha-shivaratri",
            name_native="મહાશિવરાત્રી",
            name_english="Maha Shivaratri",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_shivaratri,
            description_english="A night dedicated to Lord Shiva, marked by fasting and staying awake.",
            description_native="ભગવાન શિવની આરાધનાનો દિવસ. ભક્તો ઉપવાસ અને રાત્રિ જાગરણ કરે છે.",
        ),
        FestivalRule(
            key="ramzan-id-ramazan-idul-fitr",
            name_native="રમઝાન ઈદ",
            name_english="Ramzan Id (Id-ul-Fitr)",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="imd-rp-1948se-en",
            generator=_islamic_factory(10, 1),
            description_english="The festival marking the end of the Ramadan fast. The date depends on the sighting of the moon.",
            description_native="રમઝાનના રોજા પૂરા થતાં ઊજવાતો તહેવાર. તારીખ ચંદ્રદર્શન પર આધાર રાખે છે.",
        ),
        FestivalRule(
            key="holika-dahan",
            name_native="હોળી દહન",
            name_english="Holika Dahan",
            category="religious",
            is_public_holiday=False,
            rule_id="GUJ-HOLI",
            source_id="imd-rp-1948se-en",
            generator=_gen_holika_dahan,
            description_english="The Holi bonfire, lit on the evening of the Fagan full moon.",
            description_native="ફાગણ પૂનમની સાંજે હોળી પ્રગટાવવામાં આવે છે.",
        ),
        FestivalRule(
            key="holi-dhuleti",
            name_native="હોળી ધૂળેટી",
            name_english="Holi / Dhuleti",
            category="cultural",
            is_public_holiday=True,
            rule_id="GUJ-HOLI",
            source_id="imd-rp-1948se-en",
            generator=_gen_holi,
            description_english="The festival of colours, the day after Holika Dahan.",
            description_native="રંગોનો તહેવાર. હોળી દહનના બીજા દિવસે રંગે રમાય છે.",
        ),
        FestivalRule(
            key="good-friday",
            name_native="ગુડ ફ્રાઇડે",
            name_english="Good Friday",
            category="religious",
            is_public_holiday=True,
            rule_id="EASTER-COMPUTATIO",
            source_id="imd-rp-1948se-en",
            generator=_gen_good_friday,
            status_other_years="calculated",
        ),
        FestivalRule(
            key="chaitra-navratri-begins",
            name_native="ચૈત્રી નવરાત્રિ",
            name_english="Chaitra Navratri begins",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_chaitra_navratri,
            description_english="The first day of the month of Chaitra and of the nine nights of Chaitra Navratri.",
            description_native="ચૈત્ર સુદ એકમથી ચૈત્રી નવરાત્રિ શરૂ થાય છે.",
        ),
        FestivalRule(
            key="ram-navami",
            name_native="રામ નવમી",
            name_english="Ram Navami",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="imd-rp-1948se-en",
            generator=_gen_ram_navami,
            description_english="Lord Rama's birthday, on the ninth day of Chaitra.",
            description_native="ભગવાન શ્રીરામનો જન્મોત્સવ. ચૈત્ર સુદ નોમના દિવસે ઊજવાય છે.",
        ),
        FestivalRule(
            key="bakrid-id-ul-adha",
            name_native="બકરીદ",
            name_english="Bakrid (Id-ul-Adha)",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="calendarlabs-gujarat-2027",
            generator=_islamic_factory(12, 10),
            description_english="The Festival of Sacrifice. The date depends on the sighting of the moon.",
            description_native="કુરબાનીનો તહેવાર. તારીખ ચંદ્રદર્શન પર આધાર રાખે છે.",
        ),
        FestivalRule(
            key="raksha-bandhan",
            name_native="રક્ષાબંધન",
            name_english="Raksha Bandhan",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_rakhi,
            description_english="Sisters tie a rakhi on their brothers' wrists, on the full moon of Shravan.",
            description_native="શ્રાવણ પૂનમે બહેન ભાઈના હાથે રાખડી બાંધે છે.",
        ),
        FestivalRule(
            key="janmashtami",
            name_native="જન્માષ્ટમી",
            name_english="Janmashtami",
            category="religious",
            is_public_holiday=True,
            rule_id="GUJ-JANMASHTAMI",
            source_id="drik-janmashtami-2027",
            generator=_gen_janmashtami,
            description_english="Lord Krishna's birth, celebrated at midnight on the eighth day of the waning moon in Shravan.",
            description_native="શ્રીકૃષ્ણનો જન્મોત્સવ. શ્રાવણ વદ આઠમે મધરાતે ઊજવાય છે.",
        ),
        FestivalRule(
            key="milad-un-nabi",
            name_native="નબી દિન",
            name_english="Milad-un-Nabi",
            category="religious",
            is_public_holiday=True,
            rule_id="MOON-SIGHTING",
            source_id="calendarlabs-gujarat-2027",
            generator=_islamic_factory(3, 12),
            description_english="The birthday of Prophet Muhammad. The date depends on the sighting of the moon.",
            description_native="પયગંબર મુહમ્મદ સાહેબનો જન્મદિવસ. તારીખ ચંદ્રદર્શન પર આધાર રાખે છે.",
        ),
        FestivalRule(
            key="ganesh-chaturthi",
            name_native="ગણેશ ચતુર્થી",
            name_english="Ganesh Chaturthi",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_ganesh_chaturthi,
            description_english="Lord Ganesha's birthday, on the fourth day of Bhadarvo.",
            description_native="ગણપતિ બાપ્પાનો જન્મોત્સવ. ભાદરવા સુદ ચોથના દિવસે ઊજવાય છે.",
        ),
        FestivalRule(
            key="shardiya-navratri-begins",
            name_native="નવરાત્રિ આરંભ",
            name_english="Shardiya Navratri begins",
            category="religious",
            is_public_holiday=False,
            rule_id="GUJ-NAVRATRI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_navratri,
            description_english="The nine nights of Navratri begin, with garba in honour of the Goddess.",
            description_native="આસો સુદ એકમથી નવરાત્રિ શરૂ થાય છે. માતાજીની આરાધનામાં ગરબા રમાય છે.",
        ),
        FestivalRule(
            key="durga-ashtami",
            name_native="દુર્ગાષ્ટમી",
            name_english="Durga Ashtami",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_durga_ashtami,
            description_english="The eighth day of Navratri, with special worship of Goddess Durga.",
            description_native="નવરાત્રિની આઠમ. દુર્ગા માતાની વિશેષ પૂજા થાય છે.",
        ),
        FestivalRule(
            key="dussehra-vijayadashami",
            name_native="દશેરા",
            name_english="Dussehra (Vijayadashami)",
            category="religious",
            is_public_holiday=True,
            rule_id="GUJ-DUSSEHRA",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_dussehra,
            status_other_years="review-needed",
            alternate=_alt_dussehra,
            description_english="Celebrates Lord Rama's victory over Ravana.",
            description_native="ભગવાન શ્રીરામના રાવણ પરના વિજયનો તહેવાર.",
            notes=(
                "CONFLICT A-06: Aparahna Dashami (Gujarat convention) vs sunrise "
                "Dashami can differ by 1 day across calendars; native reviewer confirmation required."
            ),
        ),
        FestivalRule(
            key="vagh-baras",
            name_native="વાઘ બારસ",
            name_english="Vagh Baras",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_pre_diwali_tithi(27),
            description_english="Cows and calves are worshipped as the Diwali days begin.",
            description_native="દિવાળીના દિવસોની શરૂઆત. ગાય અને વાછરડાની પૂજા થાય છે.",
        ),
        FestivalRule(
            key="dhanteras",
            name_native="ધનતેરસ",
            name_english="Dhanteras",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_pre_diwali_tithi(28),
            description_english="Lakshmi and Dhanvantari are worshipped. Many people buy gold or new utensils.",
            description_native="લક્ષ્મીજી અને ધન્વંતરિ ભગવાનની પૂજાનો દિવસ. ઘણા લોકો સોનું કે નવાં વાસણ ખરીદે છે.",
        ),
        FestivalRule(
            key="kali-chaudas-roop-chaudas-naraka-chaturdashi",
            name_native="કાળી ચૌદસ",
            name_english="Kali Chaudas (Roop Chaudas / Naraka Chaturdashi)",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_pre_diwali_tithi(29),
            description_english="Goddess Kali and Hanuman are worshipped, just before Diwali.",
            description_native="દિવાળી પહેલાંની ચૌદશ. મહાકાળી માતા અને હનુમાનજીની પૂજા થાય છે.",
        ),
        FestivalRule(
            key="diwali-lakshmi-puja",
            name_native="દિવાળી",
            name_english="Diwali (Lakshmi Puja)",
            category="religious",
            is_public_holiday=True,
            rule_id="GUJ-DIWALI",
            source_id="drik-gujarati-diwali-calendar-2027",
            generator=_gen_diwali,
            description_english="The festival of lights, with Lakshmi Puja on the new moon evening.",
            description_native="દીવાઓનો તહેવાર. અમાસની સાંજે લક્ષ્મી પૂજન થાય છે.",
        ),
        FestivalRule(
            key="bestu-varas-gujarati-new-year",
            name_native="બેસતું વરસ",
            name_english="Bestu Varas (Gujarati New Year)",
            category="cultural",
            is_public_holiday=True,
            rule_id="GUJ-BESTU-VARAS",
            source_id="drik-gujarati-newyear-2027",
            generator=_gen_bestu_varas,
            description_english="The Gujarati New Year, the first day of Kartak.",
            description_native="ગુજરાતી નવું વર્ષ. કારતક સુદ એકમના દિવસે ઊજવાય છે.",
        ),
        FestivalRule(
            key="bhai-beej",
            name_native="ભાઈ બીજ",
            name_english="Bhai Beej",
            category="religious",
            is_public_holiday=True,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_bhai_beej,
            description_english="Brothers visit their sisters for a meal, and sisters pray for their long life.",
            description_native="ભાઈ બહેનના ઘરે જમવા જાય છે અને બહેન તેના દીર્ઘાયુષ્ય માટે પ્રાર્થના કરે છે.",
        ),
        FestivalRule(
            key="labh-pancham",
            name_native="લાભ પાંચમ",
            name_english="Labh Pancham",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_labh_pancham,
            description_english="A lucky day to reopen shops and start business again after Diwali.",
            description_native="દિવાળી પછી વેપાર-ધંધા ફરી શરૂ કરવાનો શુભ દિવસ.",
        ),
        FestivalRule(
            key="dev-diwali",
            name_native="દેવ દિવાળી",
            name_english="Dev Diwali",
            category="religious",
            is_public_holiday=False,
            rule_id="LUNAR-FESTIVAL-TITHI",
            source_id="drik-gujarati-calendar-2027",
            generator=_gen_dev_diwali,
            description_english="A festival of lamps on the full moon of Kartak.",
            description_native="કારતક પૂનમે દીવા પ્રગટાવીને ઊજવાતો તહેવાર.",
        ),
        FestivalRule(
            key="republic-day",
            name_native="પ્રજાસત્તાક દિવસ",
            name_english="Republic Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(1, 26),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="independence-day",
            name_native="સ્વાતંત્ર્ય દિવસ",
            name_english="Independence Day",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(8, 15),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="gandhi-jayanti",
            name_native="ગાંધી જયંતિ",
            name_english="Gandhi Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(10, 2),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="dr-b-r-ambedkar-jayanti",
            name_native="અંબેડકર જયંતિ",
            name_english="Dr. B. R. Ambedkar Jayanti",
            category="national",
            is_public_holiday=True,
            rule_id="FIXED-NATIONAL",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(4, 14),
            status_other_years="calculated",
            statutory=True,
        ),
        FestivalRule(
            key="christmas",
            name_native="નાતાલ",
            name_english="Christmas",
            category="religious",
            is_public_holiday=True,
            rule_id="FIXED-DATE",
            source_id="imd-rp-1948se-en",
            generator=_fixed_date_factory(12, 25),
            status_other_years="calculated",
            statutory=True,
        ),
    ]


def rules_for(region: RegionConfig) -> list[FestivalRule]:
    if region.key == "malayalam":
        return malayalam_rules()
    if region.key == "gujarati":
        return gujarati_rules()
    raise SystemExit(f"no festival rules for region {region.key!r}")  # pragma: no cover


# --------------------------------------------------------------------------- #
# Assembly: rules + reference authority
# --------------------------------------------------------------------------- #


def _reference_instance(
    row: ReferenceFestival,
    source_id: str,
    fallback_rule: FestivalRule | None = None,
) -> FestivalInstance:
    return FestivalInstance(
        day=row.day,
        key=slugify(row.name_english),
        name_native=row.name_native,
        name_english=row.name_english,
        category=row.category,
        is_public_holiday=row.is_public_holiday,
        rule_id=row.rule_id,
        source_id=source_id,
        verification_status=row.verification_status,
        description_native=fallback_rule.description_native if fallback_rule else None,
        description_english=fallback_rule.description_english if fallback_rule else None,
        notes=row.notes or None,
    )


def generate_year(ctx: CalendarContext, year: int) -> list[FestivalInstance]:
    """Rule-engine output for one Gregorian year (no reference override)."""
    out: list[FestivalInstance] = []
    for rule in rules_for(ctx.region):
        if not rule.include_in_other_years:
            continue
        try:
            days = rule.generator(ctx, year)
        except KeyError:
            continue
        for day in days:
            if day.year != year:
                continue
            out.append(
                FestivalInstance(
                    day=day,
                    key=rule.key,
                    name_native=rule.name_native,
                    name_english=rule.name_english,
                    category=rule.category,
                    is_public_holiday=rule.is_public_holiday,
                    rule_id=rule.rule_id,
                    source_id=rule.source_id,
                    verification_status=rule.status_other_years,
                    description_native=rule.description_native,
                    description_english=rule.description_english,
                    notes=rule.notes,
                )
            )
    return out


def build_festivals(
    ctx: CalendarContext, start: date, end: date
) -> tuple[list[FestivalInstance], list[Finding]]:
    """Festival records for the coverage window, with reference authority for 2027."""
    findings: list[Finding] = []
    reference_by_year: dict[int, list[ReferenceFestival]] = {}
    for row in ctx.reference_festivals:
        reference_by_year.setdefault(row.day.year, []).append(row)

    source_ids = {s["id"] for s in ctx.reference_sources}
    url_to_source = _build_url_lookup(ctx.reference_sources)
    fallback_source = "pipeline-native-name-tables"

    instances: list[FestivalInstance] = []
    years = range(start.year, end.year + 1)
    # Rules deliberately not generated for years without an external reference must
    # leave a visible audit trail rather than disappearing silently.
    for rule in rules_for(ctx.region):
        if rule.include_in_other_years:
            continue
        omitted_years = [year for year in years if year not in reference_by_year]
        if omitted_years:
            findings.append(
                Finding(
                    code="RULE_OMITTED_FOR_UNREFERENCED_YEARS",
                    severity="info",
                    message=(
                        f"{rule.name_english} ({rule.key}) omitted for "
                        f"{omitted_years}: the rule cannot be stated precisely from a "
                        f"citable source, so no date is invented"
                    ),
                )
            )
    for year in years:
        generated = generate_year(ctx, year)
        in_coverage = [
            i
            for i in generated
            if start <= i.day <= end
        ]
        if year not in reference_by_year:
            instances.extend(in_coverage)
            continue

        reference = reference_by_year[year]
        rules_by_key = {rule.key: rule for rule in rules_for(ctx.region)}
        rules_by_slug = {slugify(rule.name_english): rule for rule in rules_for(ctx.region)}
        by_name = {slugify(row.name_english): row for row in reference}
        generated_by_name = {slugify(i.name_english): i for i in in_coverage}

        # 1. Reference rows are authoritative for this year.
        for row in reference:
            source_id = _resolve_source_id(row.source_urls, source_ids, url_to_source)
            if source_id is None:
                findings.append(
                    Finding(
                        code="REFERENCE_SOURCE_UNMAPPED",
                        severity="warning",
                        message=(
                            f"no source registry entry for reference row "
                            f"{row.name_english} ({row.day}); referenced URL(s): "
                            f"{'; '.join(row.source_urls)}"
                        ),
                    )
                )
                source_id = fallback_source
            # Also match Ramzan Id key differences (e.g. id-ul-fitr alias).
            row_key = slugify(row.name_english)
            fallback_rule = rules_by_key.get(row_key) or rules_by_slug.get(row_key)
            if fallback_rule is None and "id-ul-fitr" in row_key:
                fallback_rule = rules_by_key.get("ramzan-id-ramazan-idul-fitr")
            instance = _reference_instance(row, source_id, fallback_rule=fallback_rule)
            if start <= row.day <= end:
                instances.append(instance)

            # 2. Compare with the rule engine.
            generated_match = generated_by_name.get(row_key)
            if generated_match is None:
                findings.append(
                    Finding(
                        code="REFERENCE_WITHOUT_RULE",
                        severity="info",
                        message=(
                            f"reference row {row.name_english} ({row.day}) has no "
                            f"matching rule-engine output for {year}"
                        ),
                    )
                )
            elif generated_match.day != row.day:
                findings.append(
                    Finding(
                        code="REFERENCE_RULE_DATE_MISMATCH",
                        severity="warning",
                        message=(
                            f"{row.name_english} {year}: reference {row.day} vs "
                            f"rule engine {generated_match.day} "
                            f"({abs((generated_match.day - row.day).days)} day(s))"
                        ),
                    )
                )

        # 3. Rule-engine entries the reference CSV omits: keep only statutory ones
        #    (fixed national dates), which are definitional rather than observed.
        for instance in in_coverage:
            if slugify(instance.name_english) in by_name:
                continue
            rule = rules_by_key.get(instance.key)
            if rule is not None and rule.statutory:
                instances.append(instance)
                findings.append(
                    Finding(
                        code="STATUTORY_ADDED",
                        severity="info",
                        message=(
                            f"{instance.name_english} ({instance.day}) added for "
                            f"{year} as a fixed statutory holiday not present in the "
                            f"reference CSV"
                        ),
                    )
                )
            else:
                findings.append(
                    Finding(
                        code="RULE_EXTRA_NOT_IN_REFERENCE",
                        severity="info",
                        message=(
                            f"rule-engine entry {instance.name_english} "
                            f"({instance.day}) is not in the 2027 reference CSV; "
                            f"dropped for {year}"
                        ),
                    )
                )

    _apply_official_overrides(ctx, instances, start, end, findings)
    _fill_alternate_dates(ctx, instances)

    # Validate the Kollavarsham month starts against the research CSV.
    findings.extend(validate_month_starts(ctx))
    instances.sort(key=lambda i: (i.day, i.key))
    return instances, findings


def _apply_official_overrides(
    ctx: CalendarContext,
    instances: list[FestivalInstance],
    start: date,
    end: date,
    findings: list[Finding],
) -> None:
    """Apply ``official-holiday-overrides.csv`` in place."""
    index = {(slugify(i.name_english), i.day.year): n for n, i in enumerate(instances)}
    for override in ctx.official_overrides:
        position = index.get((slugify(override.name_english), override.year))
        if position is None:
            # Only an error when the whole year was generated.
            if start <= date(override.year, 1, 1) and date(override.year, 12, 31) <= end:
                findings.append(
                    Finding(
                        code="OFFICIAL_OVERRIDE_UNMATCHED",
                        severity="error",
                        message=f"no festival {override.name_english!r} in {override.year}",
                    )
                )
            continue
        current = instances[position]
        changes = {
            field: value
            for field, value in (
                ("day", override.day),
                ("is_public_holiday", override.is_public_holiday),
                ("verification_status", override.verification_status),
                ("alt_date", override.alt_date),
                ("source_id", override.source_id),
                ("notes", override.notes),
            )
            if value is not None
        }
        instances[position] = replace(current, **changes)
        findings.append(
            Finding(
                code="OFFICIAL_LIST_OVERRIDE",
                severity="info",
                message=(
                    f"{current.name_english} {override.year}: "
                    + ", ".join(
                        f"{field} {getattr(current, field)} -> {value}"
                        for field, value in changes.items()
                        if field != "notes" and getattr(current, field) != value
                    )
                ),
            )
        )


def _fill_alternate_dates(ctx: CalendarContext, instances: list[FestivalInstance]) -> None:
    """Give review-needed rows the date under the other convention, if it differs."""
    rules = {slugify(rule.name_english): rule for rule in rules_for(ctx.region)}
    for position, instance in enumerate(instances):
        if instance.verification_status != "review-needed" or instance.alt_date:
            continue
        rule = rules.get(slugify(instance.name_english))
        if rule is None or rule.alternate is None:
            continue
        other = rule.alternate(ctx, instance.day.year)[0]
        if other != instance.day:
            instances[position] = replace(instance, alt_date=other)


def validate_month_starts(ctx: CalendarContext) -> list[Finding]:
    findings: list[Finding] = []
    for row in ctx.reference_month_starts:
        expected = date.fromisoformat(row["date_iso"])
        month_index = int(row["month_index"])
        try:
            start = ctx.malayalam.month_start(month_index, expected.year)
        except KeyError:
            findings.append(
                Finding(
                    code="MONTH_START_MISSING",
                    severity="error",
                    message=f"reference month start {row['date_iso']} not computed",
                )
            )
            continue
        if start.start_day != expected:
            findings.append(
                Finding(
                    code="MONTH_START_MISMATCH",
                    severity="error",
                    message=(
                        f"Malayalam month {row['month_english']} starts "
                        f"{start.start_day} from astronomy, reference says {expected}"
                    ),
                )
            )
    return findings


def _build_url_lookup(sources: list[dict]) -> dict[str, str]:
    """Map normalised URLs to source ids.

    Two keys per source: the full URL including its query string, and the
    query-stripped URL.  The query matters: Prokerala URLs for different months share
    the same path and differ only in ``?year=../&month=..``.
    """
    lookup: dict[str, str] = {}
    for source in sources:
        url = source.get("url") or ""
        lookup[_normalise_url(url, keep_query=True)] = source["id"]
        lookup.setdefault(_normalise_url(url, keep_query=False), source["id"])
    return lookup


def _normalise_url(url: str, keep_query: bool = False) -> str:
    stripped = url.split("#", 1)[0]
    if not keep_query:
        stripped = stripped.split("?", 1)[0]
    return stripped.rstrip("/").lower()


def _resolve_source_id(
    urls: tuple[str, ...], source_ids: set[str], url_to_source: dict[str, str]
) -> str | None:
    # 1. Exact URL (including query string) - unambiguous.
    for url in urls:
        full = _normalise_url(url, keep_query=True)
        if full in url_to_source:
            return url_to_source[full]
    # 2. Query-stripped URL, but only if it maps to a single source id.
    path_map: dict[str, set[str]] = {}
    for key, source_id in url_to_source.items():
        path_map.setdefault(key.split("?", 1)[0], set()).add(source_id)
    for url in urls:
        path = _normalise_url(url, keep_query=False)
        candidates = path_map.get(path, set())
        if len(candidates) == 1:
            return next(iter(candidates))
    # 3. Unique prefix match (last resort, e.g. a trailing slash difference).
    for url in urls:
        full = _normalise_url(url, keep_query=True)
        matches = {
            source_id
            for key, source_id in url_to_source.items()
            if full.startswith(key) or key.startswith(full)
        }
        if len(matches) == 1:
            return next(iter(matches))
    return None
